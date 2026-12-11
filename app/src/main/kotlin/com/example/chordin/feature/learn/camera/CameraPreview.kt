package com.example.chordin.feature.learn.camera

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.MirrorMode
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.feature.learn.tracking.toRgbaBitmap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Lebar:tinggi panel kamera. Frame analisis 4:3 diputar jadi 3:4 di layar portrait. */
const val CAMERA_RATIO = 3f / 4f

/**
 * Panel kamera depan dengan rasio 3:4. Overlay Compose di dalamnya memakai koordinat
 * ternormalisasi yang sama dengan frame ImageAnalysis, jadi landmark langsung pas.
 */
@Composable
fun CameraPanel(
    modifier: Modifier = Modifier,
    analyze: Boolean = false,
    onFrame: ((Bitmap, Int) -> Unit)? = null,
    onError: (Throwable) -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val width = minOf(maxWidth, maxHeight * CAMERA_RATIO)
        Box(
            Modifier.width(width).height(width / CAMERA_RATIO)
                .clip(RoundedCornerShape(24.dp)),
        ) {
            CameraPreview(Modifier.matchParentSize(), analyze, onFrame, onError)
            overlay()
        }
    }
}

/**
 * Preview kamera depan via CameraX.
 *
 * [onFrame] dipanggil dari thread analisis dengan bitmap RGBA yang sudah disalin
 * (ImageProxy langsung ditutup) dan derajat rotasi untuk MediaPipe.
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    analyze: Boolean = false,
    onFrame: ((Bitmap, Int) -> Unit)? = null,
    onError: (Throwable) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnFrame by rememberUpdatedState(onFrame)
    val currentOnError by rememberUpdatedState(onError)
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)

    DisposableEffect(lifecycleOwner, analyze) {
        val disposed = AtomicBoolean(false)
        val executor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null

        providerFuture.addListener({
            if (disposed.get()) return@addListener
            runCatching {
                val cameraProvider = providerFuture.get()
                provider = cameraProvider
                val useCases = mutableListOf<UseCase>()

                val preview = Preview.Builder()
                    // Kamera depan ditampilkan seperti cermin, dan landmark MediaPipe
                    // di CameraScreen ikut dicerminkan supaya overlay tetap pas.
                    .setMirrorMode(MirrorMode.MIRROR_MODE_ON_FRONT_ONLY)
                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setAspectRatioStrategy(
                                AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY,
                            )
                            .build(),
                    )
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                useCases += preview

                if (analyze) {
                    val analysisSelector = ResolutionSelector.Builder()
                        .setAspectRatioStrategy(
                            AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY,
                        )
                        .setResolutionStrategy(
                            ResolutionStrategy(
                                Size(ANALYSIS_WIDTH, ANALYSIS_HEIGHT),
                                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                            ),
                        )
                        .build()
                    val analysis = ImageAnalysis.Builder()
                        .setResolutionSelector(analysisSelector)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()
                    var lastSent = 0L
                    analysis.setAnalyzer(executor) { proxy ->
                        try {
                            val now = SystemClock.elapsedRealtime()
                            if (now - lastSent < FRAME_INTERVAL_MS) return@setAnalyzer
                            lastSent = now
                            val bitmap = proxy.toRgbaBitmap() ?: return@setAnalyzer
                            currentOnFrame?.invoke(bitmap, proxy.imageInfo.rotationDegrees)
                        } finally {
                            proxy.close()
                        }
                    }
                    useCases += analysis
                }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    *useCases.toTypedArray(),
                )
                // Sudut pandang terlebar: kalau kamera depan punya zoom di bawah 1x (lensa lebar), pakai itu.
                // Preview dan analisis memakai zoom yang sama, jadi koordinat landmark tetap pas.
                val minZoom = camera.cameraInfo.zoomState.value?.minZoomRatio
                if (minZoom != null && minZoom < 1f) camera.cameraControl.setZoomRatio(minZoom)
            }.onFailure { if (!disposed.get()) currentOnError(it) }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed.set(true)
            provider?.unbindAll()
            executor.shutdown()
        }
    }
}

private const val ANALYSIS_WIDTH = 640
private const val ANALYSIS_HEIGHT = 480

/** Batasi deteksi ke ~12 fps supaya CPU dan alokasi bitmap tetap wajar. */
private const val FRAME_INTERVAL_MS = 80L

/** Latar placeholder saat kamera belum siap atau gagal. */
@Composable
fun CameraPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier.sticker(RoundedCornerShape(24.dp), AppColors.Night, borderWidth = 0.dp))
}
