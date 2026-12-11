package com.example.chordin.feature.learn.camera

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.data.model.FretboardQuad
import com.example.chordin.feature.learn.tracking.engine.FretboardGrid
import com.example.chordin.feature.learn.tracking.engine.Point2
import com.example.chordin.feature.learn.tracking.engine.toCalibration

/**
 * Kotak kalibrasi di atas preview: garis fret 0-5 dan senar 6-1 sesuai hasil kalibrasi, dengan
 * bingkai kuning di tepinya, supaya terlihat di mana tiap jari harus berada. Koordinat ternormalisasi
 * sama dengan frame analisis. Tidak menggambar apa pun kalau belum ada kalibrasi.
 */
@Composable
fun FretGridOverlay(calibration: FretboardQuad?, modifier: Modifier = Modifier) {
    if (calibration == null) return
    Canvas(modifier) {
        drawFretGrid(calibration)
        drawBoardOutline(calibration)
    }
}

/** Garis fret dan senar dari homografi kalibrasi. Kalibrasi degenerat tidak menggambar apa pun. */
internal fun DrawScope.drawFretGrid(quad: FretboardQuad) {
    val grid = FretboardGrid.of(quad.toCalibration()) ?: return
    fun at(p: Point2) = Offset(p.x * size.width, p.y * size.height)

    val string = AppColors.White.copy(alpha = 0.30f)
    val fret = AppColors.White.copy(alpha = 0.50f)
    val nut = AppColors.Yellow.copy(alpha = 0.90f)

    grid.strings.forEach {
        drawLine(string, at(it.start), at(it.end), 1.dp.toPx(), cap = StrokeCap.Round)
    }
    grid.frets.forEachIndexed { index, line ->
        drawLine(
            if (index == 0) nut else fret,
            at(line.start), at(line.end),
            (if (index == 0) 2.5f else 1.5f).dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Bingkai kuning keliling fretboard. Urutan keliling sudut: 0, 1, 3, 2. */
internal fun DrawScope.drawBoardOutline(quad: FretboardQuad) {
    fun at(index: Int) = Offset(quad.corners[index].x * size.width, quad.corners[index].y * size.height)
    val outline = Path().apply {
        moveTo(at(0).x, at(0).y)
        lineTo(at(1).x, at(1).y)
        lineTo(at(3).x, at(3).y)
        lineTo(at(2).x, at(2).y)
        close()
    }
    drawPath(outline, AppColors.Yellow, style = Stroke(2.5.dp.toPx()))
}
