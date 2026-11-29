package com.example.chordin.feature.learn

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.data.Dot

// Posisi relatif terhadap lebar dan tinggi fretboard, diukur dari desain.
private val FRET_X = floatArrayOf(0.008f, 0.256f, 0.485f, 0.696f, 0.891f, 0.997f)
private const val FIRST_STRING_Y = 14f / 170f
private const val STRING_GAP_Y = 28.6f / 170f
const val FRETBOARD_RATIO = 359f / 170f

/** Posisi jari di fretboard. Senar 1 di atas, senar 6 di bawah. */
fun Size.fingerPosition(dot: Dot): Offset = Offset(
    x = width * (FRET_X[dot.fret - 1] + FRET_X[dot.fret]) / 2,
    y = height * (FIRST_STRING_Y + STRING_GAP_Y * (5 - dot.string)),
)

fun DrawScope.drawFretboard() {
    drawRoundRect(AppColors.Wood, size = size, cornerRadius = CornerRadius(6.dp.toPx()))
    FRET_X.forEachIndexed { index, fraction ->
        drawLine(
            if (index == 0) AppColors.Cream else AppColors.Cream.copy(alpha = 0.75f),
            Offset(size.width * fraction, 0f),
            Offset(size.width * fraction, size.height),
            strokeWidth = (if (index == 0) 6 else 3).dp.toPx(),
        )
    }
    repeat(6) { row ->
        val y = size.height * (FIRST_STRING_Y + STRING_GAP_Y * row)
        drawLine(
            AppColors.Cream,
            Offset(0f, y),
            Offset(size.width, y),
            strokeWidth = (1f + row * 0.3f).dp.toPx(),
        )
    }
}
