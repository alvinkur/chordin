package com.example.chordin.feature.song

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.InfoGrid
import com.example.chordin.core.ui.InfoItem
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Song
import com.example.chordin.data.repository.LocalRepositories

@Composable
fun SongDetailScreen(
    song: Song,
    onBack: () -> Unit,
    onChord: (String) -> Unit,
    onPractice: () -> Unit,
) {
    val barre = song.chords.filter { LocalRepositories.current.chords.chord(it).isBarre }.distinct()

    Page(bottom = { AppButton("Mulai latihan", onPractice, icon = AppIcons.Play) }) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SquareButton(AppIcons.Back, "Kembali", onBack)
            Spacer(Modifier.weight(1f))
            Pill(
                "Plus",
                color = AppColors.Yellow,
                icon = AppIcons.Crown,
                contentColor = AppColors.OnAccent,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(song.title, style = textStyle(40, FontWeight.ExtraBold, lineHeight = 48))
        Spacer(Modifier.height(8.dp))
        BodyText(song.artist)
        Spacer(Modifier.height(10.dp))
        Pill("Chord original", color = AppColors.PurpleSoft)
        Spacer(Modifier.height(18.dp))
        InfoGrid(
            listOf(
                InfoItem(AppIcons.Note, "Jumlah chord", "${song.chords.distinct().size} chord", AppColors.Pink),
                InfoItem(AppIcons.Frets, "Capo", song.capo?.let { "Fret $it" } ?: "Tanpa capo", AppColors.Yellow),
                InfoItem(
                    AppIcons.Camera, "Latihan kamera",
                    "${song.chords.size - song.chords.count { it in barre }} dari ${song.chords.size}",
                    AppColors.Green,
                ),
                InfoItem(AppIcons.Library, "Tablatur", if (song.tablature != null) "Ada" else "Belum ada", AppColors.Blue),
            ),
        )
        Spacer(Modifier.height(22.dp))
        SectionTitle("Chord di lagu ini")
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
}
