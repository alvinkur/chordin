package com.example.chordin.feature.song

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.InfoGrid
import com.example.chordin.core.ui.InfoItem
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Arrangement as SongArrangement
import com.example.chordin.data.model.Song
import com.example.chordin.data.model.canEditArrangements
import com.example.chordin.data.model.chordsMissingFrom
import com.example.chordin.data.model.transposed
import com.example.chordin.data.model.withCapo
import com.example.chordin.data.model.Transpose
import com.example.chordin.data.model.forSong
import com.example.chordin.data.model.netShift
import com.example.chordin.data.model.updateLine
import com.example.chordin.data.model.withChordAt
import com.example.chordin.data.model.withoutChordAt
import com.example.chordin.data.repository.LocalRepositories

@Composable
fun SongDetailScreen(
    song: Song,
    onBack: () -> Unit,
    onChord: (String) -> Unit,
    onPractice: () -> Unit,
    premium: Boolean = false,
    arrangements: List<SongArrangement> = emptyList(),
    onCreateArrangement: () -> Unit = {},
    onDeleteArrangement: (SongArrangement) -> Unit = {},
    onChangeArrangement: (SongArrangement) -> Unit = {},
) {
    val mine = arrangements.forSong(song.id)
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var knownCount by remember { mutableStateOf(mine.size) }
    // Ulikan baru langsung dipilih; kalau yang dipilih dihapus, kembali ke versi asli.
    LaunchedEffect(mine.size) {
        if (mine.size > knownCount) selectedId = mine.first().id
        knownCount = mine.size
    }
    val selected = mine.firstOrNull { it.id == selectedId }
    // Pergeseran nada dihitung dari perbandingan dengan lagu asli, tidak disimpan
    val shift = selected?.let { netShift(song.sections, it.sections) }
    val shownKey = song.key?.let { key -> if (shift != null && shift != 0) Transpose.chord(key, shift) else key }
    var editing by remember { mutableStateOf<EditTarget?>(null) }
    // Ganti versi atau hapus ulikan: sheet edit yang terbuka tidak berlaku lagi
    LaunchedEffect(selected?.id) { editing = null }
    val barre = song.chords.filter { LocalRepositories.current.chords.chord(it).isBarre }.distinct()

    Box {
    Page(bottom = { AppButton("Mulai latihan", onPractice, icon = AppIcons.Play) }) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SquareButton(AppIcons.Back, "Kembali", onBack)
            Spacer(Modifier.weight(1f))
            if (song.premium) {
                Pill(
                    "Plus",
                    color = AppColors.Yellow,
                    icon = AppIcons.Crown,
                    contentColor = AppColors.OnAccent,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(song.title, style = textStyle(40, FontWeight.ExtraBold, lineHeight = 48))
        Spacer(Modifier.height(8.dp))
        BodyText(song.artist)
        Spacer(Modifier.height(10.dp))
        Pill(
            if (song.hasSheet) listOfNotNull(shownKey?.let { "Kunci $it" }, song.tempo?.let { "$it BPM" })
                .joinToString(" · ").ifEmpty { "Lirik & chord" }
            else "Chord original",
            color = AppColors.PurpleSoft,
        )
        Spacer(Modifier.height(18.dp))
        InfoGrid(
            listOf(
                InfoItem(AppIcons.Note, "Jumlah chord", "${song.chords.distinct().size} chord", AppColors.Pink),
                InfoItem(
                    AppIcons.Frets, "Capo",
                    (if (selected != null) selected.capo else song.capo)?.let { "Fret $it" } ?: "Tanpa capo",
                    AppColors.Yellow,
                ),
                InfoItem(
                    AppIcons.Camera, "Latihan kamera",
                    "${song.chords.size - song.chords.count { it in barre }} dari ${song.chords.size}",
                    AppColors.Green,
                ),
                InfoItem(AppIcons.Library, "Tablatur", if (song.tablature != null) "Ada" else "Belum ada", AppColors.Blue),
            ),
        )
        if (song.hasSheet) {
            Spacer(Modifier.height(22.dp))
            SectionTitle("Lirik & chord")
            if (mine.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VersionChip("Asli", selected == null) { selectedId = null }
                    mine.forEach { VersionChip(it.name, it.id == selected?.id) { selectedId = it.id } }
                }
            }
            Spacer(Modifier.height(14.dp))
            if (selected != null) {
                Text(
                    "Ketuk kata untuk menambah chord, atau ketuk chord untuk menggantinya.",
                    style = textStyle(13, FontWeight.Bold, AppColors.Purple, lineHeight = 18),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StepperCard(
                        "Geser nada",
                        when {
                            shift == null -> "Diubah"
                            shift == 0 -> "Nada asli"
                            shift > 0 -> "+$shift semiton"
                            else -> "\u2212${-shift} semiton"
                        },
                        onMinus = { onChangeArrangement(selected.transposed(-1)) },
                        onPlus = { onChangeArrangement(selected.transposed(1)) },
                        modifier = Modifier.weight(1f),
                    )
                    val capo = selected.capo ?: 0
                    StepperCard(
                        "Capo", if (capo == 0) "Tanpa" else "Fret $capo",
                        onMinus = { onChangeArrangement(selected.withCapo(capo - 1)) },
                        onPlus = { onChangeArrangement(selected.withCapo(capo + 1)) },
                        minusEnabled = capo > 0, plusEnabled = capo < 12,
                        modifier = Modifier.weight(1f),
                    )
                }
                val known = LocalRepositories.current.chords.chords.map { it.name }.toSet()
                val missing = selected.sections.chordsMissingFrom(known)
                if (missing.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Belum ada diagram jari di katalog untuk ${missing.joinToString()}.",
                        style = textStyle(12, color = AppColors.Muted, lineHeight = 18),
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
            ChordSheet(
                sections = selected?.sections ?: song.sections,
                onChord = onChord,
                onEdit = selected?.let {
                    { section, line, cell ->
                        val word = it.sections.getOrNull(section)?.lines?.getOrNull(line)
                            ?.lyrics?.drop(cell.offset)?.takeWhile { c -> !c.isWhitespace() }.orEmpty()
                        editing = EditTarget(section, line, cell.offset, cell.chord, word)
                    }
                },
            )
            Spacer(Modifier.height(14.dp))
            Text(
                if (selected != null) "Ulikanmu, tersimpan di akunmu. Lagu aslinya tidak berubah."
                else song.credit.orEmpty(),
                style = textStyle(12, color = AppColors.Muted, lineHeight = 18),
            )
            Spacer(Modifier.height(16.dp))
            if (selected == null) {
                AppButton(
                    "Ulik versi saya",
                    onCreateArrangement,
                    kind = ButtonKind.Secondary,
                    icon = if (canEditArrangements(premium)) AppIcons.Note else AppIcons.Crown,
                )
                if (!canEditArrangements(premium)) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Menyimpan ulikanmu sendiri tersedia di ChordIn Plus.",
                        style = textStyle(12, color = AppColors.Muted),
                    )
                }
            } else {
                var confirm by remember(selected.id) { mutableStateOf(false) }
                if (!confirm) {
                    AppButton("Hapus ulikan ini", { confirm = true }, kind = ButtonKind.Secondary)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppButton("Batal", { confirm = false }, Modifier.weight(1f), kind = ButtonKind.Secondary)
                        AppButton("Ya, hapus", { onDeleteArrangement(selected) }, Modifier.weight(1f), kind = ButtonKind.Danger)
                    }
                }
            }
        }
        if (!song.hasSheet) {
            Spacer(Modifier.height(22.dp))
            SectionTitle("Lirik & chord")
            Spacer(Modifier.height(10.dp))
            Text(
                "Lirik lagu ini belum tersedia di ChordIn karena masih dilindungi hak cipta. " +
                    "Urutan chord-nya ada di bawah dan bisa langsung dilatih dengan kamera.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 20),
            )
        }
        Spacer(Modifier.height(22.dp))
        SectionTitle(if (song.hasSheet) "Urutan chord latihan" else "Chord di lagu ini")
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            song.chords.chunked(6).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    row.forEach { name ->
                        val isBarre = name in barre
                        Box(
                            Modifier.weight(1f).height(58.dp)
                                .sticker(
                                    RoundedCornerShape(16.dp),
                                    if (isBarre) AppColors.Background else AppColors.Surface,
                                    borderColor = if (isBarre) AppColors.Muted else AppColors.Ink,
                                    onClick = { onChord(name) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                name,
                                style = textStyle(
                                    20, FontWeight.ExtraBold,
                                    if (isBarre) AppColors.Muted else AppColors.Ink,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (barre.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                "${barre.joinToString()} pakai barre, jadi dilewati saat latihan kamera.",
                style = textStyle(13, color = AppColors.Muted),
            )
        }
        song.tablature?.let { tab ->
            Spacer(Modifier.height(14.dp))
            SectionTitle("Tablatur intro")
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(20.dp), AppColors.Night, shadow = 4.dp, shadowColor = AppColors.Purple)
                    .horizontalScroll(rememberScrollState())
                    .padding(17.dp),
            ) {
                Text(
                    tab,
                    style = textStyle(12, color = AppColors.White, lineHeight = 20)
                        .copy(fontFamily = FontFamily.Monospace),
                    softWrap = false,
                )
            }
        }
    }
    editing?.let { target ->
        if (selected != null) {
            ChordEditSheet(
                word = target.word,
                current = target.chord,
                onPick = { chord ->
                    onChangeArrangement(
                        selected.copy(
                            sections = selected.sections.updateLine(target.section, target.line) {
                                it.withChordAt(target.offset, chord)
                            },
                        ),
                    )
                    editing = null
                },
                onRemove = {
                    onChangeArrangement(
                        selected.copy(
                            sections = selected.sections.updateLine(target.section, target.line) {
                                it.withoutChordAt(target.offset)
                            },
                        ),
                    )
                    editing = null
                },
                onDismiss = { editing = null },
            )
        }
    }
    }
}


@Composable
private fun VersionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.sticker(
            RoundedCornerShape(50),
            if (selected) AppColors.PurpleSoft else AppColors.Surface,
            borderColor = if (selected) AppColors.Purple else AppColors.Ink,
            onClick = onClick,
        ).padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(label, style = textStyle(14, FontWeight.Bold), maxLines = 1)
    }
}

/** Posisi di lirik yang sedang diedit. */
private data class EditTarget(val section: Int, val line: Int, val offset: Int, val chord: String?, val word: String)

/** Kartu dengan label, nilai, dan tombol kurang/tambah. */
@Composable
private fun StepperCard(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true,
) {
    Row(
        modifier.sticker(RoundedCornerShape(18.dp), AppColors.Surface).padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = textStyle(12, color = AppColors.Muted), maxLines = 1)
            Text(value, style = textStyle(15, FontWeight.ExtraBold), maxLines = 1)
        }
        StepButton("\u2212", minusEnabled, onMinus)
        Spacer(Modifier.size(6.dp))
        StepButton("+", plusEnabled, onPlus)
    }
}

@Composable
private fun StepButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).sticker(
            RoundedCornerShape(12.dp),
            if (enabled) AppColors.PurpleSoft else AppColors.Background,
            borderColor = if (enabled) AppColors.Ink else AppColors.Line,
            onClick = if (enabled) onClick else null,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = textStyle(20, FontWeight.ExtraBold, if (enabled) AppColors.Ink else AppColors.Muted))
    }
}
