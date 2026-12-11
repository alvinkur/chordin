package com.example.chordin.feature.learn.tracking

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import androidx.core.graphics.createBitmap
import android.util.Log
import com.example.chordin.feature.learn.tracking.engine.RateCounter
import com.example.chordin.feature.learn.tracking.engine.ResultStallDetector
import com.example.chordin.feature.learn.tracking.engine.TrackerConfig
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.io.Closeable
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Pembungkus MediaPipe HandLandmarker untuk mode video (LIVE_STREAM).
 *
 * Hasil dikirim di main thread supaya aman langsung dipakai state Compose.
 * Model dibaca dari `assets/hand_landmarker.task`.
 *
 * Bawaan CPU. Dengan `useGpu = true`, GPU dicoba lebih dulu dan otomatis pindah ke CPU kalau
 * GPU tidak tersedia atau berhenti menghasilkan hasil tanpa melapor error.
 */
class HandTracker(
    context: Context,
    private val onPose: (HandPose?) -> Unit,
    private val onError: (Throwable) -> Unit,
    /** GPU lebih cepat tapi belum stabil di semua perangkat; CPU jadi bawaan. */
    useGpu: Boolean = false,
) : Closeable {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)
    private val lastTimestamp = AtomicLong(0L)
    private val detectLock = Any()
    private val appContext: Context = context.applicationContext

    // Delegate GPU bisa gagal saat inferensi tanpa memanggil errorListener; hasil berhenti datang.
    private val gpuStall = ResultStallDetector(GPU_STALL_FRAMES)

    @Volatile private var delegate: Delegate = if (useGpu) Delegate.GPU else Delegate.CPU
    @Volatile private var landmarker: HandLandmarker = createInitialLandmarker()

    // Hanya disentuh di thread hasil MediaPipe.
    private val analysisRate = RateCounter(windowMs = 2_000)

    /** Hasil analisis MediaPipe per detik (target PRD minimal 15), null sebelum ada data. */
    @Volatile var analysisFps: Float? = null
        private set

    /** Delegate yang sedang dipakai, untuk diagnosis. */
    val activeDelegate: String get() = delegate.name

    /**
     * Kirim frame kamera. [rotationDegrees] adalah putaran searah jarum jam dari CameraX agar
     * gambar tegak. Rotasi diterapkan ke bitmap di sini, bukan lewat ImageProcessingOptions
     * MediaPipe (arahnya berlawanan jarum jam), supaya landmark berada di ruang gambar tegak
     * yang sama dengan preview.
     */
    fun detect(bitmap: Bitmap, rotationDegrees: Int) {
        // Kunci yang sama dengan close() supaya landmarker tidak ditutup saat dipakai.
        synchronized(detectLock) {
            if (closed.get()) return
            try {
                val upright = bitmap.rotatedClockwise(rotationDegrees)
                landmarker.detectAsync(BitmapImageBuilder(upright).build(), nextTimestamp())
                if (delegate == Delegate.GPU && gpuStall.onSubmitted()) fallBackToCpu()
            } catch (error: Throwable) {
                mainHandler.post { onError(error) }
            }
        }
    }

    override fun close() {
        synchronized(detectLock) {
            if (closed.compareAndSet(false, true)) landmarker.closeQuietly()
        }
    }

    /** Graph yang sudah gagal melempar ulang error-nya saat ditutup; itu tidak boleh mematikan aplikasi. */
    private fun HandLandmarker.closeQuietly() {
        try {
            close()
        } catch (e: RuntimeException) {
            Log.w(TAG, "Ignoring error while closing HandLandmarker: ${e.message}")
        }
    }

    private fun createInitialLandmarker(): HandLandmarker =
        try {
            HandLandmarker.createFromOptions(appContext, options(delegate))
        } catch (e: Exception) {
            Log.w(TAG, "GPU delegate unavailable, falling back to CPU: ${e.message}")
            delegate = Delegate.CPU
            HandLandmarker.createFromOptions(appContext, options(Delegate.CPU))
        }

    /** Dipanggil di bawah [detectLock], jadi tidak berbarengan dengan detectAsync. */
    private fun fallBackToCpu() {
        Log.w(TAG, "No results after $GPU_STALL_FRAMES GPU frames, falling back to CPU")
        landmarker.closeQuietly()
        delegate = Delegate.CPU
        landmarker = HandLandmarker.createFromOptions(appContext, options(Delegate.CPU))
        gpuStall.reset()
    }

    private fun options(delegate: Delegate): HandLandmarker.HandLandmarkerOptions =
        HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath(MODEL_ASSET)
                    .setDelegate(delegate)
                    .build(),
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumHands(1)
            .setMinHandDetectionConfidence(TrackerConfig.MIN_HAND_CONFIDENCE)
            .setMinHandPresenceConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setResultListener { result, _ -> handleResult(result) }
            .setErrorListener { error -> mainHandler.post { onError(error) } }
            .build()

    private fun handleResult(result: HandLandmarkerResult) {
        gpuStall.onResult()
        analysisRate.onEvent(SystemClock.uptimeMillis())
        analysisFps = analysisRate.rate
        if (closed.get()) return
        val points = result.landmarks().firstOrNull()
        val pose = points?.map { HandPoint(it.x(), it.y(), it.z()) }?.let {
            HandPose(it, result.handedness().firstOrNull()?.firstOrNull()?.categoryName())
        }
        mainHandler.post {
            if (!closed.get()) onPose(pose)
        }
    }

    private fun nextTimestamp(): Long = lastTimestamp.updateAndGet { previous ->
        maxOf(SystemClock.uptimeMillis(), previous + 1)
    }

    companion object {
        const val MODEL_ASSET = "hand_landmarker.task"
        private const val TAG = "HandTracker"

        /** Sekitar 1-2 detik frame tanpa hasil; cukup longgar untuk pemanasan GPU. */
        private const val GPU_STALL_FRAMES = 30
    }
}

/**
 * Ambil frame RGBA dari ImageAnalysis (butuh OUTPUT_IMAGE_FORMAT_RGBA_8888).
 * Baris gambar bisa punya padding, jadi bitmap dipotong ke ukuran aslinya.
 */
fun ImageProxy.toRgbaBitmap(): Bitmap? {
    val plane = planes.firstOrNull() ?: return null
    if (plane.pixelStride != 4) return null
    val buffer = plane.buffer
    buffer.rewind()
    val rowPadding = plane.rowStride - plane.pixelStride * width
    val paddedWidth = width + rowPadding / plane.pixelStride
    val bitmap = createBitmap(paddedWidth, height)
    bitmap.copyPixelsFromBuffer(buffer)
    return if (paddedWidth == width) {
        bitmap
    } else {
        Bitmap.createBitmap(bitmap, 0, 0, width, height).also { bitmap.recycle() }
    }
}

/** Salinan bitmap yang diputar searah jarum jam; bitmap yang sama bila [degrees] kelipatan 360. */
internal fun Bitmap.rotatedClockwise(degrees: Int): Bitmap {
    if (degrees % 360 == 0) return this
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, false)
}
