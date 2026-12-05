package com.example.chordin.feature.learn.tracking

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import androidx.core.graphics.createBitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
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
 */
class HandTracker(
    context: Context,
    private val onPose: (HandPose?) -> Unit,
    private val onError: (Throwable) -> Unit,
) : Closeable {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)
    private val lastTimestamp = AtomicLong(0L)
    private val detectLock = Any()
    private val landmarker: HandLandmarker

    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath(MODEL_ASSET)
                    // CPU lebih stabil di semua perangkat untuk MVP.
                    .setDelegate(Delegate.CPU)
                    .build(),
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.5f)
            .setMinHandPresenceConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setResultListener { result, _ -> handleResult(result) }
            .setErrorListener { error -> mainHandler.post { onError(error) } }
            .build()
        landmarker = HandLandmarker.createFromOptions(context.applicationContext, options)
    }

    /** Kirim frame kamera yang sudah dirotasi sesuai `rotationDegrees`. */
    fun detect(bitmap: Bitmap, rotationDegrees: Int) {
        val options = ImageProcessingOptions.builder()
            .setRotationDegrees(rotationDegrees)
            .build()
        // Kunci yang sama dengan close() supaya landmarker tidak ditutup saat dipakai.
        synchronized(detectLock) {
            if (closed.get()) return
            try {
                landmarker.detectAsync(
                    BitmapImageBuilder(bitmap).build(),
                    options,
                    nextTimestamp(),
                )
            } catch (error: Throwable) {
                mainHandler.post { onError(error) }
            }
        }
    }

    override fun close() {
        synchronized(detectLock) {
            if (closed.compareAndSet(false, true)) landmarker.close()
        }
    }

    private fun handleResult(result: HandLandmarkerResult) {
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
