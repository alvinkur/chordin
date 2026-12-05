package com.example.chordin.feature.learn.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.ChordStatus
import com.example.chordin.data.model.Practice
import com.example.chordin.data.model.PracticeKind
import com.example.chordin.data.model.RecentPractice
import com.example.chordin.data.model.Song
import com.example.chordin.data.repository.LocalRepositories
import com.example.chordin.data.repository.Repositories
import com.example.chordin.feature.learn.FeedbackCard
import com.example.chordin.feature.learn.tracking.ChordEvaluator
import com.example.chordin.feature.learn.tracking.HandPose
import com.example.chordin.feature.learn.tracking.HandTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

enum class DetectPhase { Searching, Adjusting, Matched }

/** Jumlah frame berturut-turut yang harus cocok sebelum dianggap Perfect. */
private const val STABLE_FRAMES = 10

/**
 * Latihan chord dengan pelacakan tangan sungguhan.
 *
 * HandTracker membaca pose 21 landmark, [ChordEvaluator] menilai tiap jari, dan chord
 * baru dianggap pas setelah [STABLE_FRAMES] frame berturut-turut cocok.
 */
@Composable
fun CameraScreen(
    practice: Practice,
    onClose: () -> Unit,
    onRecalibrate: (Practice) -> Unit,
    onOtherChord: () -> Unit,
    onSongFinished: (String, List<ChordStatus>) -> Unit,
    onTrackerError: () -> Unit,
    onProgress: (RecentPractice) -> Unit = {},
) {
    val repositories = LocalRepositories.current
    val song = practice.songId?.let { repositories.songs.song(it) }
    val results = rememberSaveable(saver = ResultsSaver) {
        initialResults(practice, song, repositories)
    }
    val index = results.size
    val finished = song != null && index >= song.chords.size
    val chordName = when {
        song == null -> practice.chordName ?: "Am"
        else -> song.chords[index.coerceAtMost(song.chords.lastIndex)]
    }
    val chord = repositories.chords.chord(chordName)
    val next = song?.chords?.drop(index + 1)
        ?.firstOrNull { !repositories.chords.chord(it).isBarre }

    var pose by remember { mutableStateOf<HandPose?>(null) }
    var phase by remember { mutableStateOf(DetectPhase.Searching) }
    var streak by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var tracker by remember { mutableStateOf<HandTracker?>(null) }
    val holder = remember { TrackerHolder() }
    val context = LocalContext.current

    val evaluation = remember(pose, chord, practice.calibration) {
        ChordEvaluator.evaluate(pose, chord, practice.calibration)
    }

    LaunchedEffect(Unit) {
        val created = withContext(NonCancellable + Dispatchers.IO) {
            runCatching {
                HandTracker(
                    context = context.applicationContext,
                    // Preview kamera depan dicerminkan, jadi landmark ikut dicerminkan.
                    onPose = { detected -> pose = detected?.mirrored() },
                    onError = { failed = true },
                )
            }
        }
        created.onSuccess { handle ->
            holder.set(handle)
            if (isActive) tracker = handle
        }
        created.onFailure { failed = true }
    }
    DisposableEffect(holder) {
        onDispose { holder.close() }
    }
    LaunchedEffect(failed) {
        if (failed) onTrackerError()
    }

    // Menambah hasil hanya kalau index belum berubah, supaya tidak tercatat dua kali
    fun record(at: Int, status: ChordStatus) {
        if (results.size == at) results.add(status)
    }

    LaunchedEffect(index) {
        streak = 0
        phase = DetectPhase.Searching
    }

    LaunchedEffect(pose) {
        if (pose == null) {
            streak = 0
            phase = DetectPhase.Searching
        } else if (!chord.isBarre && evaluation?.matched == true) {
            streak += 1
            phase = if (streak >= STABLE_FRAMES) DetectPhase.Matched else DetectPhase.Adjusting
        } else {
            streak = 0
            phase = DetectPhase.Adjusting
        }
    }

    // Lagu: barre otomatis dilewati, lagu selesai saat semua chord tercatat
    LaunchedEffect(index, finished, chord.isBarre) {
        if (song == null) return@LaunchedEffect
        if (finished) {
            onSongFinished(song.id, results.toList())
        } else if (chord.isBarre) {
            record(index, ChordStatus.Barre)
        }
    }

    // Lagu: chord yang sudah pas langsung dicatat lalu lanjut otomatis.
    // Chord tunggal: tiap kali pas dicatat sebagai latihan terakhir.
    LaunchedEffect(phase) {
        if (phase != DetectPhase.Matched) return@LaunchedEffect
        if (song != null) {
            record(index, ChordStatus.Matched)
        } else {
            onProgress(RecentPractice(PracticeKind.Chord, chord.name, timestamp = System.currentTimeMillis()))
        }
    }

    // Lagu: simpan kemajuan tiap ada chord yang selesai, bukan saat layar baru dibuka.
    val startedAt = remember { results.size }
    LaunchedEffect(results.size) {
        if (song != null && results.size > startedAt) {
            onProgress(
                RecentPractice(
                    PracticeKind.Song, song.id, results.size, song.chords.size, System.currentTimeMillis(),
                ),
            )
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
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TargetBadge(chord.name, next, perfect)
            Spacer(Modifier.height(14.dp))
            CameraPanel(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                analyze = true,
                onFrame = { bitmap, rotation -> tracker?.detect(bitmap, rotation) },
                onError = { failed = true },
            ) {
                CameraPlaceholder(Modifier.matchParentSize())
                HandOverlay(
                    pose = pose,
                    correctFingers = evaluation?.correctFingers.orEmpty(),
                    modifier = Modifier.matchParentSize(),
                )
                if (phase == DetectPhase.Searching) {
                    HandHint(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        FeedbackCard(
            chord = chord,
            phase = phase,
            evaluation = evaluation,
            songMode = song != null,
            onRecalibrate = {
                onRecalibrate(practice.copy(startIndex = index, results = results.toList()))
            },
            onSkip = {
                if (song != null) record(index, ChordStatus.Skipped) else onOtherChord()
            },
            onOtherChord = onOtherChord,
            onRepeat = {
                streak = 0
                phase = DetectPhase.Searching
                pose = null
            },
            onNext = { record(index, ChordStatus.Matched) },
        )
    }
}

private val ResultsSaver = listSaver<SnapshotStateList<ChordStatus>, String>(
    save = { statuses -> statuses.map { it.name } },
    restore = { names ->
        names.mapTo(mutableStateListOf<ChordStatus>()) { ChordStatus.valueOf(it) }
    },
)

private fun initialResults(
    practice: Practice,
    song: Song?,
    repositories: Repositories,
): SnapshotStateList<ChordStatus> {
    val results = mutableStateListOf<ChordStatus>()
    if (song != null) {
        results.addAll(
            practice.results.ifEmpty {
                song.chords.take(practice.startIndex).map { name ->
                    if (repositories.chords.chord(name).isBarre) ChordStatus.Barre
                    else ChordStatus.Matched
                }
            },
        )
    }
    return results
}

/** Menutup tracker walau pembuatannya selesai setelah layar ditinggalkan. */
private class TrackerHolder {
    private var tracker: HandTracker? = null
    private var closed = false

    @Synchronized
    fun set(value: HandTracker) {
        if (closed) value.close() else tracker = value
    }

    @Synchronized
    fun close() {
        closed = true
        tracker?.close()
        tracker = null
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
            Text("Perfect!", style = textStyle(48, FontWeight.ExtraBold, AppColors.OnAccent, 54))
        }
    } else {
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.Bottom) {
            Box(
                Modifier.size(108.dp).sticker(
                    RoundedCornerShape(28.dp), AppColors.Yellow, shadow = 5.dp, borderColor = AppColors.Yellow,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    name,
                    style = textStyle(
                        if (name.length >= 5) 34 else chordNameSize(name, 52),
                        FontWeight.ExtraBold, AppColors.OnAccent, 60,
                    ),
                    maxLines = 1,
                )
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
private fun HandHint(modifier: Modifier = Modifier) {
    Row(
        modifier.padding(horizontal = 40.dp)
            .sticker(RoundedCornerShape(20.dp), AppColors.Surface, shadow = 3.dp, shadowColor = AppColors.Purple)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareTile(size = 34.dp, color = AppColors.PurpleSoft) {
            Icon(AppIcons.Camera, null, Modifier.size(18.dp), tint = AppColors.Purple)
        }
        Spacer(Modifier.width(10.dp))
        Text("Arahkan tangan kirimu\nke kamera", style = textStyle(13, FontWeight.Bold, lineHeight = 17))
    }
}
