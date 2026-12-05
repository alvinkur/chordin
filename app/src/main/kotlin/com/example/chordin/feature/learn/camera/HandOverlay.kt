package com.example.chordin.feature.learn.camera

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.data.model.Finger
import com.example.chordin.feature.learn.tracking.HandPoint
import com.example.chordin.feature.learn.tracking.HandPose

/** Garis penghubung 21 landmark MediaPipe. */
private val HAND_CONNECTIONS = listOf(
    0 to 1, 1 to 2, 2 to 3, 3 to 4,
    0 to 5, 5 to 6, 6 to 7, 7 to 8,
    5 to 9, 9 to 10, 10 to 11, 11 to 12,
    9 to 13, 13 to 14, 14 to 15, 15 to 16,
    13 to 17, 0 to 17, 17 to 18, 18 to 19, 19 to 20,
)

/** Indeks ujung jari dan jari chord yang diwakilinya. */
private val FINGERTIPS = mapOf(
    8 to Finger.Index,
    12 to Finger.Middle,
    16 to Finger.Ring,
    20 to Finger.Pinky,
)

/**
 * Gambar kerangka tangan di atas preview kamera.
 *
 * [pose] sudah dicerminkan supaya sama dengan preview kamera depan.
 * Ujung jari yang nilainya benar diberi cincin putih (hijau dipakai jari tengah).
 */
@Composable
fun HandOverlay(
    pose: HandPose?,
    correctFingers: Set<Finger>,
    modifier: Modifier = Modifier,
) {
    if (pose == null) return
    Canvas(modifier) {
        fun at(point: HandPoint) = Offset(point.x * size.width, point.y * size.height)

        val bone = AppColors.White.copy(alpha = 0.75f)
        HAND_CONNECTIONS.forEach { (from, to) ->
            drawLine(bone, at(pose[from]), at(pose[to]), 2.dp.toPx(), cap = StrokeCap.Round)
        }

        for (index in 0 until HandPose.LANDMARK_COUNT) {
            if (index in FINGERTIPS || index == 0) continue
            val center = at(pose[index])
            drawCircle(AppColors.White, 3.dp.toPx(), center)
            drawCircle(AppColors.OnAccent, 3.dp.toPx(), center, style = Stroke(1.dp.toPx()))
        }

        FINGERTIPS.forEach { (index, finger) ->
            val center = at(pose[index])
            drawCircle(finger.color, 8.dp.toPx(), center)
            drawCircle(AppColors.OnAccent, 8.dp.toPx(), center, style = Stroke(2.dp.toPx()))
            if (finger in correctFingers) {
                drawCircle(AppColors.OnAccent, 14.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
                drawCircle(AppColors.White, 12.dp.toPx(), center, style = Stroke(3.dp.toPx()))
            }
        }
    }
}
