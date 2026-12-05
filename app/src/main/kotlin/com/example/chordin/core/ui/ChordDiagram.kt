package com.example.chordin.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.textStyle
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Finger

/** Diagram kecil untuk kartu chord. */
@Composable
fun ChordDiagram(chord: Chord, modifier: Modifier = Modifier, scale: Float = 1f) {
    val ink = AppColors.Ink
    Canvas(
        modifier
            .size(width = 48.dp * scale, height = 55.dp * scale)
            .semantics { contentDescription = "Diagram chord ${chord.name}" },
    ) {
        val unit = 1.dp.toPx() * scale
        val gap = 8 * unit
        val left = (size.width - gap * 5) / 2
        val right = left + gap * 5
        val markerY = 5 * unit
        val nutY = 10.5f * unit
        val fretGap = 10.9f * unit
        val bottom = nutY + fretGap * 4
        val line = 1.2f * unit
        fun x(string: Int) = left + gap * string
        fun y(fret: Int) = nutY + fretGap * (fret - 0.5f)

        for (fret in 1..4) {
            val lineY = nutY + fretGap * fret
            drawLine(AppColors.Fret, Offset(left, lineY), Offset(right, lineY), 0.8f * unit)
        }
        for (string in 0..5) {
            drawLine(ink, Offset(x(string), nutY), Offset(x(string), bottom), line)
        }
        drawLine(ink, Offset(left - line / 2, nutY), Offset(right + line / 2, nutY), 2.5f * unit)

        val r = 2.3f * unit
        chord.muted.forEach {
            drawLine(ink, Offset(x(it) - r, markerY - r), Offset(x(it) + r, markerY + r), line)
            drawLine(ink, Offset(x(it) - r, markerY + r), Offset(x(it) + r, markerY - r), line)
        }
        chord.open.forEach {
            drawCircle(ink, 2.7f * unit, Offset(x(it), markerY), style = Stroke(line))
        }
        chord.barre?.let {
            drawLine(
                Finger.Index.color,
                Offset(x(it.fromString), y(it.fret)),
                Offset(x(it.toString), y(it.fret)),
                strokeWidth = 7 * unit,
                cap = StrokeCap.Round,
            )
        }
        chord.dots.forEach {
            val center = Offset(x(it.string), y(it.fret))
            drawCircle(it.finger.color, 4 * unit, center)
            drawCircle(ink, 4 * unit, center, style = Stroke(unit))
        }
    }
}

/** Diagram besar di halaman detail, lengkap dengan nomor jari. */
@Composable
fun LargeChordDiagram(chord: Chord, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val ink = AppColors.Ink
    val line = AppColors.Line
    val smallLabel = textStyle(12, color = AppColors.Muted)
    val mutedLabel = textStyle(24, FontWeight.Bold, AppColors.Muted)
    val accentLabel = textStyle(17, FontWeight.ExtraBold, AppColors.OnAccent)
    val whiteLabel = textStyle(17, FontWeight.ExtraBold, AppColors.White)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(350.dp)
            .semantics { contentDescription = "Diagram chord ${chord.name}" },
    ) {
        val unit = 1.dp.toPx()
        val gap = minOf(46 * unit, (size.width - 100 * unit) / 5)
        val left = (size.width - gap * 5) / 2
        val right = left + gap * 5
        val markerY = 22 * unit
        val nutY = 47 * unit
        val fretGap = 56 * unit
        val bottom = nutY + fretGap * 5
        val radius = minOf(19 * unit, gap * 0.42f)
        fun x(string: Int) = left + gap * string
        fun y(fret: Int) = nutY + fretGap * (fret - 0.5f)
        fun label(text: String, center: Offset, style: TextStyle) {
            val result = measurer.measure(text, style)
            drawText(
                result,
                topLeft = Offset(center.x - result.size.width / 2f, center.y - result.size.height / 2f),
            )
        }

        for (fret in 1..5) {
            val lineY = nutY + fretGap * fret
            drawLine(line, Offset(left, lineY), Offset(right, lineY), 2 * unit)
            label("$fret", Offset(left - 27 * unit, y(fret)), smallLabel)
        }
        "EADGBe".forEachIndexed { string, name ->
            drawLine(
                ink,
                Offset(x(string), nutY),
                Offset(x(string), bottom),
                (3f - string * 0.25f) * unit,
            )
            label(name.toString(), Offset(x(string), bottom + 14 * unit), smallLabel)
        }
        drawLine(
            ink,
            Offset(left, nutY - 4 * unit),
            Offset(right, nutY - 4 * unit),
            8 * unit,
            cap = StrokeCap.Round,
        )
        chord.muted.forEach {
            label("×", Offset(x(it), markerY), mutedLabel)
        }
        chord.open.forEach {
            drawCircle(ink, 8 * unit, Offset(x(it), markerY), style = Stroke(2.5f * unit))
        }
        chord.barre?.let {
            val start = Offset(x(it.fromString) - radius, y(it.fret) - radius)
            val barSize = Size(x(it.toString) - x(it.fromString) + radius * 2, radius * 2)
            val corner = CornerRadius(radius, radius)
            drawRoundRect(Finger.Index.color, start, barSize, corner)
            drawRoundRect(ink, start, barSize, corner, style = Stroke(2.5f * unit))
            label("1", Offset(x(it.fromString), y(it.fret)), whiteLabel)
        }
        chord.dots.forEach {
            val center = Offset(x(it.string), y(it.fret))
            drawCircle(it.finger.color, radius, center)
            drawCircle(ink, radius, center, style = Stroke(2.5f * unit))
            label(
                "${it.finger.number}",
                center,
                if (it.finger == Finger.Index) whiteLabel else accentLabel,
            )
        }
    }
}
