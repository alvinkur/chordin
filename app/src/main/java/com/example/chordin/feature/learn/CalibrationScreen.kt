package com.example.chordin.feature.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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

private val CORNER_LABELS = listOf("Nut, senar 6", "Nut, senar 1", "Fret 5, senar 6", "Fret 5, senar 1")

// Sudut fretboard (x, y relatif) sesuai urutan label di atas
private val CORNERS = listOf(Offset(0f, 1f), Offset(0f, 0f), Offset(1f, 1f), Offset(1f, 0f))

@Composable
fun CalibrationScreen(onClose: () -> Unit, onStart: () -> Unit) {
    var placed by remember { mutableIntStateOf(0) }
    // Titik yang belum dipasang muncul agak ke dalam dari sudutnya
    val points = remember {
        mutableStateListOf<Offset>().apply {
            addAll(CORNERS.map { Offset(0.14f + it.x * 0.72f, 0.26f + it.y * 0.48f) })
        }
    }

    CameraBackground {
        CameraTopBar(
            title = "Kalibrasi $placed dari 4",
            icon = AppIcons.Grid,
            onClose = onClose,
        )
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(24.dp), AppColors.White, shadow = 4.dp, shadowColor = AppColors.Purple)
                .padding(16.dp),
        ) {
            Text("Geser titik ke sudut fretboard", style = textStyle(18, FontWeight.ExtraBold))
            Spacer(Modifier.height(10.dp))
            CORNER_LABELS.indices.chunked(2).forEach { pair ->
                Row(Modifier.padding(vertical = 4.dp)) {
                    pair.forEach { index ->
                        CornerLabel(index, current = index == placed, done = index < placed, Modifier.weight(1f))
                    }
                }
            }
        }

        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center) {
            Box(Modifier.fillMaxWidth().height(36.dp).padding(horizontal = 26.dp)) {
                if (placed < 4) {
                    val right = CORNERS[placed].x > 0.5f
                    Box(
                        Modifier.align(if (right) Alignment.CenterEnd else Alignment.CenterStart)
                            .sticker(RoundedCornerShape(12.dp), AppColors.Purple)
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "Geser ke ${CORNER_LABELS[placed].lowercase()}",
                            style = textStyle(12, FontWeight.Bold, AppColors.White),
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            val measurer = rememberTextMeasurer()
            Canvas(
                Modifier.padding(horizontal = 26.dp).fillMaxWidth().aspectRatio(FRETBOARD_RATIO)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            fun fraction(position: Offset) = Offset(
                                (position.x / size.width).coerceIn(0f, 1f),
                                (position.y / size.height).coerceIn(0f, 1f),
                            )
                            // Geser titik yang sudah ada kalau disentuh, selain itu titik aktif
                            val touched = (0 until placed).firstOrNull { index ->
                                val point = Offset(points[index].x * size.width, points[index].y * size.height)
                                (point - down.position).getDistance() < 32.dp.toPx()
                            }
                            val index = touched ?: placed
                            if (index < 4) {
                                points[index] = fraction(down.position)
                                drag(down.id) { change ->
                                    points[index] = fraction(change.position)
                                    change.consume()
                                }
                                if (index == placed) placed++
                            }
                        }
                    }
                    .semantics { contentDescription = "Fretboard untuk kalibrasi" },
            ) {
                drawFretboard()
                fun at(index: Int) = Offset(points[index].x * size.width, points[index].y * size.height)
                val dash = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))
                // Urutan keliling: 1, 2, 4, 3
                listOf(0 to 1, 1 to 3, 3 to 2, 2 to 0).forEach { (from, to) ->
                    if (from <= placed && to <= placed) {
                        drawLine(AppColors.Yellow, at(from), at(to), 2.dp.toPx(), pathEffect = dash)
                    }
                }
                for (index in 0..minOf(placed, 3)) {
                    val current = index == placed
                    val radius = 16.dp.toPx()
                    drawCircle(if (current) AppColors.White else AppColors.Yellow, radius, at(index))
                    drawCircle(
                        if (current) AppColors.Purple else AppColors.Ink,
                        radius,
                        at(index),
                        style = Stroke((if (current) 3f else 1.5f).dp.toPx()),
                    )
                    val label = measurer.measure("${index + 1}", textStyle(14, FontWeight.ExtraBold))
                    drawText(
                        label,
                        topLeft = at(index) - Offset(label.size.width / 2f, label.size.height / 2f),
                    )
                }
            }
        }

        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 18.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(26.dp), AppColors.White)
                .padding(18.dp),
        ) {
            Text(
                "Garis fretboard menyesuaikan saat titik digeser. Tombol Mulai aktif setelah 4 titik terpasang.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 20),
            )
            Spacer(Modifier.height(14.dp))
            AppButton("Mulai", onStart, enabled = placed == 4)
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
                style = textStyle(11, FontWeight.Bold, if (current) AppColors.White else AppColors.Ink, 14),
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
