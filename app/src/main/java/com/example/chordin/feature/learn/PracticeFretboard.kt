package com.example.chordin.feature.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.data.Chord
import com.example.chordin.data.Finger

/** Jari yang dibuat meleset pada fase Adjusting. */
fun Chord.missedFinger(): Finger? = dots.maxByOrNull { it.finger.number }?.finger

@Composable
fun PracticeFretboard(chord: Chord, phase: DetectPhase) {
    Canvas(
        Modifier.padding(horizontal = 26.dp).fillMaxWidth().aspectRatio(FRETBOARD_RATIO)
            .semantics { contentDescription = "Posisi jari chord ${chord.name}" },
    ) {
        drawFretboard()
        if (phase == DetectPhase.Matched) {
            val inset = 3.dp.toPx()
            drawRoundRect(
                AppColors.Green,
                topLeft = Offset(-inset, -inset),
                size = Size(size.width + inset * 2, size.height + inset * 2),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(4.dp.toPx()),
            )
        } else if (phase == DetectPhase.Adjusting) {
            // Sudut hasil kalibrasi
            val corners = listOf(
                Offset.Zero, Offset(size.width, 0f),
                Offset(0f, size.height), Offset(size.width, size.height),
            )
            corners.forEach {
                drawCircle(AppColors.Yellow, 7.dp.toPx(), it)
                drawCircle(AppColors.Ink, 7.dp.toPx(), it, style = Stroke(1.5f.dp.toPx()))
            }
        }
        val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
        chord.dots.forEach {
            drawCircle(
                AppColors.White,
                15.dp.toPx(),
                size.fingerPosition(it),
                style = Stroke(2.dp.toPx(), pathEffect = dash),
            )
        }
        if (phase == DetectPhase.Searching) return@Canvas

        val missed = if (phase == DetectPhase.Adjusting) chord.missedFinger() else null
        val tips = chord.dots.associate { dot ->
            val shift = if (dot.finger == missed) Offset(34.dp.toPx(), 13.dp.toPx()) else Offset.Zero
            dot.finger to size.fingerPosition(dot) + shift
        }
        chord.dots.forEach { dot ->
            val center = tips.getValue(dot.finger)
            drawCircle(dot.finger.color, 12.dp.toPx(), center)
            drawCircle(AppColors.Ink, 12.dp.toPx(), center, style = Stroke(2.dp.toPx()))
        }
        if (phase == DetectPhase.Matched) drawHand(tips)
        chord.dots.forEach { dot ->
            drawBadge(tips.getValue(dot.finger) + Offset(11.dp.toPx(), 11.dp.toPx()), dot.finger != missed)
        }
    }
}

private fun DrawScope.drawBadge(center: Offset, correct: Boolean) {
    val unit = 1.dp.toPx()
    drawCircle(if (correct) AppColors.Green else AppColors.Red, 8 * unit, center)
    drawCircle(AppColors.Ink, 8 * unit, center, style = Stroke(1.5f * unit))
    val color = if (correct) AppColors.Ink else AppColors.White
    val lines = if (correct) {
        listOf(Offset(-4f, 0f) to Offset(-1f, 3f), Offset(-1f, 3f) to Offset(4f, -3f))
    } else {
        listOf(Offset(-3f, -3f) to Offset(3f, 3f), Offset(-3f, 3f) to Offset(3f, -3f))
    }
    lines.forEach { (from, to) ->
        drawLine(color, center + from * unit, center + to * unit, 2 * unit, cap = StrokeCap.Round)
    }
}

/** Kerangka tangan ilustrasi, bukan hasil deteksi. */
private fun DrawScope.drawHand(tips: Map<Finger, Offset>) {
    fun at(x: Float, y: Float) = Offset(size.width * x / 359f, size.height * y / 170f)
    val wrist = at(172f, 280f)
    val knuckles = mapOf(
        Finger.Index to at(94f, 204f),
        Finger.Middle to at(132f, 200f),
        Finger.Ring to at(168f, 204f),
        Finger.Pinky to at(202f, 214f),
    )
    val bones = mutableListOf<List<Offset>>()
    knuckles.forEach { (finger, knuckle) ->
        val tip = tips[finger] ?: if (finger == Finger.Pinky) at(238f, 174f) else knuckle + at(0f, -50f)
        bones.add(listOf(tip, lerp(tip, knuckle, 0.25f), lerp(tip, knuckle, 0.6f), knuckle, wrist))
    }
    bones.add(listOf(at(52f, 214f), at(72f, 226f), at(98f, 242f), at(130f, 262f), wrist))
    bones.add(knuckles.values.toList())

    val line = AppColors.White.copy(alpha = 0.7f)
    bones.forEach { points ->
        points.zipWithNext().forEach { (from, to) -> drawLine(line, from, to, 2.dp.toPx()) }
    }
    val fingertips = tips.values.toSet()
    bones.flatten().distinct().filterNot { it in fingertips }.forEach {
        drawCircle(AppColors.White, 3.5f.dp.toPx(), it)
        drawCircle(AppColors.Ink, 3.5f.dp.toPx(), it, style = Stroke(1.dp.toPx()))
    }
}
