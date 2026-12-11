package com.example.chordin.feature.learn.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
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
import com.example.chordin.feature.learn.tracking.ChordEvaluation
import com.example.chordin.feature.learn.tracking.HandPose
import com.example.chordin.feature.learn.tracking.HandTracker
import com.example.chordin.feature.learn.tracking.PracticeTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

enum class DetectPhase { Searching, Adjusting, Matched }

/**
 * Latihan chord dengan pelacakan tangan sungguhan.
 *
 * HandTracker membaca pose 21 landmark, [PracticeTracker] menilai tiap jari (homografi
 * fretboard + penghalusan), dan chord baru dianggap pas setelah beberapa frame berturut-turut
 * cocok (lihat TrackerConfig.HOLD_FRAMES).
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
    var failed by remember { mutableStateOf(false) }
    var tracker by remember { mutableStateOf<HandTracker?>(null) }
    val holder = remember { TrackerHolder() }
    val context = LocalContext.current

    val session = remember(chord, practice.calibration) {
        PracticeTracker(chord, practice.calibration)
    }
    var evaluation by remember { mutableStateOf<ChordEvaluation?>(null) }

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
        session.reset()
        evaluation = null
        phase = DetectPhase.Searching
    }

    LaunchedEffect(pose, session) {
        val output = session.process(pose)
        evaluation = output.evaluation
        phase = when {
            pose == null -> DetectPhase.Searching
            !chord.isBarre && output.perfect -> DetectPhase.Matched
            else -> DetectPhase.Adjusting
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
        // Kamera memenuhi sisa layar; lencana chord dan petunjuk tangan melayang di atasnya.
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CameraPanel(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                analyze = true,
                onFrame = { bitmap, rotation -> tracker?.detect(bitmap, rotation) },
                onError = { failed = true },
            ) {
                FretGridOverlay(practice.calibration, Modifier.matchParentSize())
                HandOverlay(
                    pose = pose,
                    correctFingers = evaluation?.correctFingers.orEmpty(),
                    modifier = Modifier.matchParentSize(),
                )
                TargetBadge(
                    chord.name, next, perfect,
                    Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                )
                if (phase == DetectPhase.Searching) {
                    HandHint(Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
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
                session.reset()
                evaluation = null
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

/** Lencana chord kecil di atas kamera: nama chord target, atau "Perfect!" saat sudah pas. */
@Composable
private fun TargetBadge(name: String, next: String?, perfect: Boolean, modifier: Modifier = Modifier) {
    if (perfect) {
        Box(
            modifier
                .sticker(RoundedCornerShape(20.dp), AppColors.Green, shadow = 3.dp, borderColor = AppColors.Green)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("Perfect!", style = textStyle(28, FontWeight.ExtraBold, AppColors.OnAccent, 32))
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).sticker(
                    RoundedCornerShape(18.dp), AppColors.Yellow, shadow = 3.dp, borderColor = AppColors.Yellow,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    name,
                    style = textStyle(
                        if (name.length >= 5) 22 else chordNameSize(name, 32),
                        FontWeight.ExtraBold, AppColors.OnAccent, 36,
                    ),
                    maxLines = 1,
                )
            }
            if (next != null) {
                Spacer(Modifier.width(8.dp))
                Row(Modifier.glass(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                    Text("Berikutnya ", style = textStyle(12, color = AppColors.White))
                    Text(next, style = textStyle(12, FontWeight.ExtraBold, AppColors.White))
                }
            }
        }
    }
}

/** Petunjuk kecil bergaya kaca (transparan, tepi tipis) saat tangan belum terlihat. */
@Composable
private fun HandHint(modifier: Modifier = Modifier) {
    Row(
        modifier.glass(RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Camera, null, Modifier.size(15.dp), tint = AppColors.White)
        Spacer(Modifier.width(7.dp))
        Text("Arahkan tangan ke kamera", style = textStyle(12, FontWeight.Bold, AppColors.White), maxLines = 1)
    }
}

/** Efek kaca: latar putih tipis dengan tepi putih tipis, supaya kamera di belakangnya tetap terlihat. */
private fun Modifier.glass(shape: Shape): Modifier =
    clip(shape)
        .background(AppColors.White.copy(alpha = 0.16f))
        .border(1.dp, AppColors.White.copy(alpha = 0.30f), shape)
