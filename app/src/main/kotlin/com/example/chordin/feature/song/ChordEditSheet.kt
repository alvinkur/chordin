package com.example.chordin.feature.song

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BottomSheet
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.repository.LocalRepositories

/**
 * Pilih chord untuk satu posisi di lirik. Memilih chord langsung menerapkannya.
 * [current] null berarti posisi itu belum punya chord, jadi tidak ada tombol hapus.
 */
@Composable
fun ChordEditSheet(
    word: String,
    current: String?,
    onPick: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    BottomSheet(onDismiss) {
        Text(
            if (current == null) "Tambah chord" else "Ganti chord $current",
            style = textStyle(24, FontWeight.ExtraBold, lineHeight = 30),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (word.isBlank()) "Di akhir baris" else "Di kata \"${word.trim()}\"",
            style = textStyle(14, color = AppColors.Muted),
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            LocalRepositories.current.chords.chords.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    row.forEach { chord ->
                        val isCurrent = chord.name == current
                        Box(
                            Modifier.weight(1f).height(55.dp).sticker(
                                RoundedCornerShape(18.dp),
                                color = if (isCurrent) AppColors.Purple else AppColors.Surface,
                                shadow = if (isCurrent) 3.dp else 0.dp,
                                onClick = { onPick(chord.name) },
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                chord.name,
                                style = textStyle(
                                    chordNameSize(chord.name, 19), FontWeight.ExtraBold,
                                    if (isCurrent) AppColors.White else AppColors.Ink,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (current != null) {
            Spacer(Modifier.height(20.dp))
            AppButton("Hapus chord", onRemove, kind = ButtonKind.Secondary)
        }
    }
}
