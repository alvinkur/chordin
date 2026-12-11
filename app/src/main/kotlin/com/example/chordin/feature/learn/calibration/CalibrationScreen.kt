package com.example.chordin.feature.learn.calibration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.data.model.FretboardQuad
import com.example.chordin.data.model.NormPoint
import com.example.chordin.feature.learn.camera.CameraBackground
import com.example.chordin.feature.learn.camera.CameraPanel
import com.example.chordin.feature.learn.camera.drawFretGrid
import com.example.chordin.feature.learn.camera.CameraTopBar

private val CORNER_LABELS = listOf("Nut, senar 6", "Nut, senar 1", "Fret 5, senar 6", "Fret 5, senar 1")

// Posisi awal titik di koordinat preview (0..1), sesuai urutan label di atas
private val DEFAULT_POINTS = listOf(
    Offset(0.22f, 0.78f),
    Offset(0.22f, 0.24f),
    Offset(0.78f, 0.78f),
    Offset(0.78f, 0.24f),
)

// Simpan titik sebagai [x0, y0, x1, y1, ...] supaya kalibrasi tidak hilang saat rotasi.
private val PointsSaver = listSaver<SnapshotStateList<Offset>, Float>(
    save = { points -> points.flatMap { listOf(it.x, it.y) } },
    restore = { values ->
        mutableStateListOf<Offset>().apply {
            values.chunked(2).forEach { pair -> add(Offset(pair[0], pair[1])) }
        }
    },
)

/**
 * Kalibrasi fretboard: pengguna menggeser 4 titik ke sudut fretboard pada preview kamera.
 * Hasilnya dipakai untuk mengubah posisi ujung jari menjadi fret dan senar.
 */
@Composable
fun CalibrationScreen(
    onClose: () -> Unit,
    onCameraError: () -> Unit,
    onStart: (FretboardQuad) -> Unit,
) {
    var placed by rememberSaveable { mutableIntStateOf(0) }
    val points = rememberSaveable(saver = PointsSaver) {
        mutableStateListOf<Offset>().apply { addAll(DEFAULT_POINTS) }
    }

    CameraBackground {
        CameraTopBar(
            title = "Kalibrasi $placed dari 4",
            icon = AppIcons.Grid,
            onClose = onClose,
        )
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 4.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(24.dp), AppColors.Surface, shadow = 4.dp, shadowColor = AppColors.Purple)
                .padding(14.dp),
        ) {
            Text("Geser titik ke sudut fretboard", style = textStyle(17, FontWeight.ExtraBold))
            Spacer(Modifier.height(8.dp))
            CORNER_LABELS.indices.chunked(2).forEach { pair ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    pair.forEach { index ->
                        CornerLabel(index, current = index == placed, done = index < placed, Modifier.weight(1f))
                    }
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            CameraPanel(
                modifier = Modifier.fillMaxSize(),
                onError = { onCameraError() },
            ) {
                CalibrationOverlay(points, placed, Modifier.matchParentSize()) {
                    if (it == placed) placed++
                }
            }
        }

        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 10.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(26.dp), AppColors.Surface)
                .padding(16.dp),
        ) {
            Text(
                "Empat titik menandai ujung fretboard yang terlihat. Tombol Mulai aktif setelah 4 titik dipasang.",
                style = textStyle(13, color = AppColors.Muted, lineHeight = 18),
            )
            Spacer(Modifier.height(12.dp))
            AppButton(
                "Mulai",
                onClick = { onStart(FretboardQuad(points.map { NormPoint(it.x, it.y) })) },
                enabled = placed == 4,
            )
        }
    }
}

@Composable
private fun CalibrationOverlay(
    points: MutableList<Offset>,
    placed: Int,
    modifier: Modifier,
    onPlaceNext: (Int) -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val markerStyle = textStyle(14, FontWeight.ExtraBold, AppColors.OnAccent)
    Canvas(
        modifier
            .pointerInput(placed) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun fraction(position: Offset) = Offset(
                        (position.x / size.width).coerceIn(0f, 1f),
                        (position.y / size.height).coerceIn(0f, 1f),
                    )
                    // Geser titik yang sudah ada kalau disentuh, selain itu titik aktif
                    val touched = (0 until minOf(placed, 4)).firstOrNull { index ->
                        val point = Offset(points[index].x * size.width, points[index].y * size.height)
                        (point - down.position).getDistance() < 40.dp.toPx()
                    }
                    val index = touched ?: placed
                    if (index < 4) {
                        points[index] = fraction(down.position)
                        drag(down.id) { change ->
                            points[index] = fraction(change.position)
                            change.consume()
                        }
                        onPlaceNext(index)
                    }
                }
            }
            .semantics { contentDescription = "Preview kamera untuk kalibrasi fretboard" },
    ) {
        fun at(index: Int) = Offset(points[index].x * size.width, points[index].y * size.height)
        val dash = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))

        if (placed == 4) {
            val quad = Path().apply {
                moveTo(at(0).x, at(0).y)
                lineTo(at(1).x, at(1).y)
                lineTo(at(3).x, at(3).y)
                lineTo(at(2).x, at(2).y)
                close()
            }
            drawPath(quad, AppColors.Purple.copy(alpha = 0.18f))
            // Kotak kalibrasi: grid fret dan senar ikut bergeser saat titik digeser, supaya bisa dicocokkan
            // dengan fret asli di kamera.
            drawFretGrid(FretboardQuad(points.map { NormPoint(it.x, it.y) }))
        }
        // Urutan keliling: 1, 2, 4, 3
        listOf(0 to 1, 1 to 3, 3 to 2, 2 to 0).forEach { (from, to) ->
            if (from < placed && to < placed) {
                drawLine(AppColors.Yellow, at(from), at(to), 2.5.dp.toPx(), pathEffect = if (placed == 4) null else dash)
            }
        }
        for (index in 0..3) {
            val current = index == placed
            val done = index < placed
            val radius = 16.dp.toPx()
            drawCircle(
                when {
                    current -> AppColors.White
                    done -> AppColors.Yellow
                    else -> AppColors.White.copy(alpha = 0.35f)
                },
                radius,
                at(index),
            )
            drawCircle(
                if (current) AppColors.Purple else AppColors.OnAccent,
                radius,
                at(index),
                style = Stroke((if (current) 3f else 1.5f).dp.toPx()),
            )
            val label = measurer.measure("${index + 1}", markerStyle)
            drawText(
                label,
                topLeft = at(index) - Offset(label.size.width / 2f, label.size.height / 2f),
            )
        }
    }
}

@Composable
private fun CornerLabel(index: Int, current: Boolean, done: Boolean, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).sticker(
                CircleShape,
                when {
                    current -> AppColors.Purple
                    done -> AppColors.Yellow
                    else -> AppColors.Background
                },
                borderWidth = 1.dp,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "${index + 1}",
                style = textStyle(11, FontWeight.Bold, if (current) AppColors.White else AppColors.OnAccent, 14),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            CORNER_LABELS[index],
            style = textStyle(
                13,
                if (current) FontWeight.Bold else FontWeight.Normal,
                if (current) AppColors.Ink else AppColors.Muted,
            ),
            maxLines = 1,
        )
    }
}
