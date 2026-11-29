package com.example.chordin.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.data.ChordStatus
import com.example.chordin.data.Practice
import com.example.chordin.data.SampleData
import kotlinx.coroutines.delay

enum class DetectPhase { Searching, Adjusting, Matched }

/**
 * Simulasi latihan: tangan dicari, satu jari meleset, lalu pas.
 * Ganti LaunchedEffect deteksi dengan hasil pelacak tangan (misalnya MediaPipe).
 */
@Composable
fun CameraScreen(
    practice: Practice,
    onClose: () -> Unit,
    onRecalibrate: (Practice) -> Unit,
    onOtherChord: () -> Unit,
    onSongFinished: (String, List<ChordStatus>) -> Unit,
) {
    val song = practice.songId?.let { SampleData.song(it) }
    val results = remember {
        mutableStateListOf<ChordStatus>().apply {
            if (song != null) {
                addAll(
                    practice.results.ifEmpty {
                        song.chords.take(practice.startIndex).map {
                            if (SampleData.chord(it).isBarre) ChordStatus.Barre else ChordStatus.Matched
                        }
                    },
                )
            }
        }
    }
    val index = results.size
    val finished = song != null && index >= song.chords.size
    val chordName = when {
        song == null -> practice.chordName ?: "Am"
        else -> song.chords[index.coerceAtMost(song.chords.lastIndex)]
    }
    val chord = SampleData.chord(chordName)
    val next = song?.chords?.drop(index + 1)?.firstOrNull { !SampleData.chord(it).isBarre }

    var attempt by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(DetectPhase.Searching) }

    // Menambah hasil hanya kalau index belum berubah, supaya tidak tercatat dua kali
    fun record(at: Int, status: ChordStatus) {
        if (results.size == at) {
            phase = DetectPhase.Searching
            results.add(status)
        }
    }

    LaunchedEffect(index, attempt) {
        phase = DetectPhase.Searching
        if (song != null && finished) {
            onSongFinished(song.id, results.toList())
            return@LaunchedEffect
        }
        if (song != null && chord.isBarre) {
            record(index, ChordStatus.Barre)
            return@LaunchedEffect
        }
        delay(2500)
        phase = DetectPhase.Adjusting
        delay(3000)
        phase = DetectPhase.Matched
        if (song != null) {
            delay(2000)
            record(index, ChordStatus.Matched)
        }
    }
    KeepScreenOn()

    val perfect = phase == DetectPhase.Matched
    CameraBackground(if (perfect) Modifier.border(6.dp, AppColors.Green) else Modifier) {
        CameraTopBar(
            title = if (song != null) {
                "${song.title}, chord ${minOf(index + 1, song.chords.size)} dari ${song.chords.size}"
            } else {
                "Chord ${chord.name}"
            },
            icon = if (song != null) AppIcons.Note else AppIcons.Grid,
            onClose = onClose,
        )
        Column(Modifier.weight(1f).fillMaxWidth()) {
            Spacer(Modifier.weight(0.3f))
            TargetBadge(chord.name, next, perfect)
            Spacer(Modifier.weight(0.7f))
            Box(contentAlignment = Alignment.BottomCenter) {
                PracticeFretboard(chord, phase)
                if (phase == DetectPhase.Searching) HandHint()
            }
            Spacer(Modifier.weight(1f))
        }
        FeedbackCard(
            chord = chord,
            phase = phase,
            songMode = song != null,
            onRecalibrate = {
                onRecalibrate(practice.copy(startIndex = index, results = results.toList()))
            },
            onSkip = {
                if (song != null) record(index, ChordStatus.Skipped) else onOtherChord()
            },
            onOtherChord = onOtherChord,
            onRepeat = { attempt++ },
            onNext = { record(index, ChordStatus.Matched) },
        )
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun ColumnScope.TargetBadge(name: String, next: String?, perfect: Boolean) {
    if (perfect) {
        Box(
            Modifier.align(Alignment.CenterHorizontally)
                .sticker(RoundedCornerShape(28.dp), AppColors.Green, shadow = 5.dp, borderColor = AppColors.Green)
                .padding(horizontal = 30.dp, vertical = 18.dp),
        ) {
            Text("Perfect!", style = textStyle(48, FontWeight.ExtraBold, lineHeight = 54))
        }
    } else {
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.Bottom) {
            Box(
                Modifier.size(108.dp).sticker(
                    RoundedCornerShape(28.dp), AppColors.Yellow, shadow = 5.dp, borderColor = AppColors.Yellow,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(name, style = textStyle(52, FontWeight.ExtraBold, lineHeight = 60))
            }
            if (next != null) {
                Spacer(Modifier.width(14.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(14.dp))
                        .background(AppColors.White.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text("Berikutnya ", style = textStyle(13, color = AppColors.White))
                    Text(next, style = textStyle(13, FontWeight.ExtraBold, AppColors.White))
                }
            }
        }
    }
}

@Composable
private fun HandHint() {
    Row(
        Modifier.padding(horizontal = 40.dp)
            .sticker(RoundedCornerShape(20.dp), AppColors.White, shadow = 3.dp, shadowColor = AppColors.Purple)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareTile(size = 34.dp, color = AppColors.PurpleSoft) {
            Icon(AppIcons.Camera, null, Modifier.size(18.dp), tint = AppColors.Purple)
        }
        Spacer(Modifier.width(10.dp))
        Text("Arahkan tangan kirimu\nke atas fretboard", style = textStyle(13, FontWeight.Bold, lineHeight = 17))
    }
}
