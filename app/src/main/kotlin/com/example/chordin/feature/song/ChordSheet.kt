package com.example.chordin.feature.song

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.textStyle
import com.example.chordin.data.model.SongLine
import com.example.chordin.data.model.SongSection

/**
 * Satu kotak lirik beserta chord di atasnya. [offset] adalah posisi awal [text] pada lirik baris,
 * dipakai untuk memasang atau mengganti chord di tempat itu.
 */
data class LyricCell(val offset: Int, val chord: String?, val text: String)

/**
 * Pecah baris di setiap awal kata dan di setiap chord. Chord yang jatuh di tengah kata
 * membelah kata itu; [words] menyatukannya lagi saat digambar.
 */
fun SongLine.cells(): List<LyricCell> {
    val wordStarts = lyrics.indices.filter { i ->
        i == 0 || (lyrics[i - 1].isWhitespace() && !lyrics[i].isWhitespace())
    }
    val marksByOffset = marks.groupBy { it.offset.coerceIn(0, lyrics.length) }
    val boundaries = (listOf(0) + wordStarts + marksByOffset.keys).distinct().sorted()
    return boundaries.mapIndexed { i, from ->
        val to = boundaries.getOrNull(i + 1) ?: lyrics.length
        LyricCell(from, marksByOffset[from]?.first()?.chord, lyrics.substring(from, to))
    }
}

/**
 * Kelompokkan kotak menjadi kata utuh: kotak yang tidak berakhir spasi menyatu dengan kotak
 * berikutnya, supaya kata yang dipotong chord tidak terpecah antar baris layar.
 */
fun List<LyricCell>.words(): List<List<LyricCell>> {
    val result = mutableListOf<MutableList<LyricCell>>()
    var open = false
    forEach { cell ->
        if (open) result.last() += cell else result += mutableListOf(cell)
        open = cell.text.isNotEmpty() && !cell.text.last().isWhitespace()
    }
    return result
}

/**
 * Lirik dengan chord di atasnya.
 *
 * Mode lihat ([onEdit] null): ketuk chord untuk membuka diagram jarinya.
 * Mode edit: ketuk kata untuk menambah chord, atau ketuk chord untuk menggantinya.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChordSheet(
    sections: List<SongSection>,
    onChord: (String) -> Unit,
    modifier: Modifier = Modifier,
    onEdit: ((section: Int, line: Int, cell: LyricCell) -> Unit)? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        sections.forEachIndexed { sectionIndex, section ->
            Column {
                Text(
                    section.name.uppercase(),
                    style = textStyle(12, FontWeight.ExtraBold, AppColors.Muted),
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    section.lines.forEachIndexed { lineIndex, line ->
                        FlowRow(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            line.cells().words().forEach { word ->
                                Row {
                                    word.forEach { cell ->
                                        val tap: (() -> Unit)? = when {
                                            onEdit != null -> ({ onEdit(sectionIndex, lineIndex, cell) })
                                            cell.chord != null -> ({ onChord(cell.chord) })
                                            else -> null
                                        }
                                        Column(if (tap != null) Modifier.clickable(onClick = tap) else Modifier) {
                                            Text(
                                                cell.chord ?: " ",
                                                style = textStyle(15, FontWeight.ExtraBold, AppColors.Purple),
                                                maxLines = 1,
                                                modifier = Modifier.padding(end = 4.dp),
                                            )
                                            Text(
                                                cell.text.ifEmpty { " " },
                                                style = textStyle(16, color = AppColors.Ink),
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
