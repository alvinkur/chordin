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
        Modifier.padding(horizontal = 8.dp, vertical = 8.dp).fillMaxWidth()
            .sticker(
                RoundedCornerShape(28.dp), AppColors.Surface, shadow = 4.dp,
                shadowColor = if (perfect) AppColors.Green else AppColors.Purple,
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = textStyle(18, FontWeight.ExtraBold, lineHeight = 23),
                modifier = Modifier.weight(1f),
            )
            Text(
                if (phase == DetectPhase.Searching) "0/${dots.size} jari"
                else "${correct.size} dari ${dots.size} jari",
                style = textStyle(13, color = AppColors.Muted),
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth().height(12.dp)
                .sticker(CircleShape, AppColors.PurpleSoft, borderWidth = 1.dp),
        ) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(progress)
                    .background(if (perfect) AppColors.Green else AppColors.Purple),
            )
        }
        Spacer(Modifier.height(10.dp))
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dots.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { dot ->
                            FingerCell(dot, stateOf(dot.finger, phase, evaluation), Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
private fun FingerCell(dot: Dot, state: FingerState, modifier: Modifier = Modifier) {
    val position = "senar ${dot.stringNumber}, fret ${dot.fret}"
    val unknown = state == FingerState.Unknown
    val wrong = state == FingerState.NotPressed || state == FingerState.OffTarget
    Row(
        modifier.heightIn(min = 40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (wrong) AppColors.RedSoft else AppColors.Background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(16.dp).sticker(
                CircleShape,
                dot.finger.color.copy(alpha = if (unknown) 0.45f else 1f),
                borderColor = if (unknown) AppColors.Muted else AppColors.Ink,
                borderWidth = 1.dp,
            ),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                dot.finger.label,
                style = textStyle(13, FontWeight.Bold, if (unknown) AppColors.Muted else AppColors.Ink),
                maxLines = 1,
            )
            Text(
                when (state) {
                    FingerState.OffTarget -> "geser: $position"
                    FingerState.NotPressed -> "tekan jari ini"
                    else -> position
                },
                style = textStyle(11, color = if (wrong) AppColors.Red else AppColors.Muted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when (state) {
            FingerState.Unknown -> Unit
            FingerState.Correct -> Icon(
                AppIcons.Check, "Pas", Modifier.size(18.dp), tint = AppColors.GreenText,
            )
            FingerState.NotPressed, FingerState.OffTarget -> Icon(
                AppIcons.Close, "Belum pas", Modifier.size(18.dp), tint = AppColors.Red,
            )
        }
    }
}
