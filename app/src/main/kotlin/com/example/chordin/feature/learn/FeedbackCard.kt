package com.example.chordin.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.Finger
import com.example.chordin.feature.learn.camera.DetectPhase
import com.example.chordin.feature.learn.tracking.ChordEvaluation

@Composable
fun FeedbackCard(
    chord: Chord,
    phase: DetectPhase,
    evaluation: ChordEvaluation?,
    songMode: Boolean,
    onRecalibrate: () -> Unit,
    onSkip: () -> Unit,
    onOtherChord: () -> Unit,
    onRepeat: () -> Unit,
    onNext: () -> Unit,
) {
    val dots = chord.dots.sortedBy { it.finger.number }
    val correct = evaluation?.correctFingers.orEmpty()
    val perfect = phase == DetectPhase.Matched
    // Chord tanpa jari (mis. open string) tidak boleh membuat pembagian nol
    val progress = when {
        perfect -> 1f
        dots.isEmpty() -> 0f
        else -> correct.size.toFloat() / dots.size
    }
    val title = when {
        perfect -> "${chord.name} kamu sudah pas"
        chord.isBarre -> "Barre belum bisa dinilai"
        phase == DetectPhase.Searching -> "Tangan belum kelihatan"
        else -> "Hampir pas"
    }

    Column(
        Modifier.padding(horizontal = 14.dp, vertical = 14.dp).fillMaxWidth()
            .sticker(
                RoundedCornerShape(28.dp), AppColors.Surface, shadow = 4.dp,
                shadowColor = if (perfect) AppColors.Green else AppColors.Purple,
            )
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = textStyle(21, FontWeight.ExtraBold, lineHeight = 27),
                modifier = Modifier.weight(1f),
            )
            Text(
                if (phase == DetectPhase.Searching) "0/${dots.size} jari"
                else "${correct.size} dari ${dots.size} jari",
                style = textStyle(13, color = AppColors.Muted),
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().height(14.dp)
                .sticker(CircleShape, AppColors.PurpleSoft, borderWidth = 1.dp),
        ) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(progress)
                    .background(if (perfect) AppColors.Green else AppColors.Purple),
            )
        }
        Spacer(Modifier.height(14.dp))
        if (perfect) {
            Text(
                if (songMode) "Bentuk chord ditahan stabil. Lanjut ke chord berikutnya."
                else "Bentuk chord sudah pas. Lepas, lalu ulangi atau pilih chord lain.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 18),
            )
        } else {
            if (chord.isBarre) {
                Box(
                    Modifier.fillMaxWidth()
                        .sticker(RoundedCornerShape(14.dp), AppColors.RedSoft, borderWidth = 0.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        "Telunjuk yang menekan beberapa senar (barre) belum bisa dinilai otomatis. " +
                            "Saat latihan lagu, chord barre dilewati.",
                        style = textStyle(13, color = AppColors.Ink, lineHeight = 18),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                dots.forEach { dot ->
                    FingerRow(dot, stateOf(dot.finger, phase, evaluation))
                }
            }
            if (phase == DetectPhase.Searching) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Cahaya terang dan jarak 40-60 cm bikin tangan lebih mudah terbaca.",
                    style = textStyle(13, color = AppColors.Muted, lineHeight = 18),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val first = Modifier.weight(1.12f)
            val second = Modifier.weight(1f)
            if (perfect && !songMode) {
                AppButton("Chord lain", onOtherChord, first, ButtonKind.Secondary, textSize = 15)
                AppButton("Ulangi", onRepeat, second, icon = AppIcons.Replay, textSize = 15)
            } else {
                AppButton(
                    "Kalibrasi ulang", onRecalibrate, first, ButtonKind.Secondary,
                    icon = AppIcons.Replay, textSize = 15,
                )
                AppButton(
                    when {
                        perfect -> "Lanjut"
                        songMode -> "Lewati"
                        else -> "Chord lain"
                    },
                    if (perfect) onNext else onSkip,
                    second,
                    trailingIcon = if (songMode) AppIcons.SkipNext else null,
                    textSize = 15,
                )
            }
        }
    }
}

private enum class FingerState { Unknown, Correct, NotPressed, OffTarget }

private fun stateOf(
    finger: Finger,
    phase: DetectPhase,
    evaluation: ChordEvaluation?,
): FingerState {
    if (phase == DetectPhase.Matched) return FingerState.Correct
    val result = evaluation?.fingerResults?.get(finger) ?: return FingerState.Unknown
    return when {
        result.correct -> FingerState.Correct
        !result.pressed -> FingerState.NotPressed
        else -> FingerState.OffTarget
    }
}

@Composable
private fun FingerRow(dot: Dot, state: FingerState) {
    val position = "senar ${dot.stringNumber}, fret ${dot.fret}"
    val unknown = state == FingerState.Unknown
    val wrong = state == FingerState.NotPressed || state == FingerState.OffTarget
    Row(
        Modifier.fillMaxWidth().heightIn(min = 34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (wrong) AppColors.RedSoft else AppColors.Background)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(18.dp).sticker(
                CircleShape,
                dot.finger.color.copy(alpha = if (unknown) 0.45f else 1f),
                borderColor = if (unknown) AppColors.Muted else AppColors.Ink,
                borderWidth = 1.dp,
            ),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            dot.finger.label,
            style = textStyle(14, FontWeight.Bold, if (unknown) AppColors.Muted else AppColors.Ink),
            maxLines = 1,
            modifier = Modifier.width(84.dp),
        )
        Text(
            when (state) {
                FingerState.OffTarget -> "geser ke $position"
                FingerState.NotPressed -> "tekan jari ini"
                else -> position
            },
            style = textStyle(13, color = if (wrong) AppColors.Red else AppColors.Muted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when (state) {
            FingerState.Unknown -> Text(
                "belum terdeteksi",
                style = textStyle(11, FontWeight.Bold, AppColors.Muted),
                maxLines = 1,
            )
            FingerState.Correct -> Icon(
                AppIcons.Check, "Pas", Modifier.size(20.dp), tint = AppColors.GreenText,
            )
            FingerState.NotPressed, FingerState.OffTarget -> Icon(
                AppIcons.Close, "Belum pas", Modifier.size(20.dp), tint = AppColors.Red,
            )
        }
    }
}
