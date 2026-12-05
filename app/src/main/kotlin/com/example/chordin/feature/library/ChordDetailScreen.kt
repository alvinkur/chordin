package com.example.chordin.feature.library

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.FingerLegend
import com.example.chordin.core.ui.InfoGrid
import com.example.chordin.core.ui.InfoItem
import com.example.chordin.core.ui.LargeChordDiagram
import com.example.chordin.core.ui.LevelPill
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.fingerCount
import com.example.chordin.data.model.fretRange
import com.example.chordin.data.model.soundedStrings

@Composable
fun ChordDetailScreen(chord: Chord, onBack: () -> Unit, onPractice: () -> Unit) {
    Page(
        bottom = {
            if (chord.isBarre) {
                Row(
                    Modifier.fillMaxWidth()
                        .sticker(RoundedCornerShape(20.dp), AppColors.PurpleSoft, borderColor = AppColors.Purple)
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(AppIcons.Lock, null, Modifier.size(22.dp), tint = AppColors.Purple)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Latihan kamera belum tersedia untuk chord barre. Pelajari bentuknya dari diagram dulu.",
                        style = textStyle(14, lineHeight = 20),
                    )
                }
            } else {
                AppButton("Latihan dengan kamera", onPractice, icon = AppIcons.Camera)
            }
        },
    ) {
        Spacer(Modifier.height(8.dp))
        SquareButton(AppIcons.Back, "Kembali", onBack)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                chord.name,
                style = textStyle(chordNameSize(chord.name, 64), FontWeight.ExtraBold, lineHeight = 74),
                modifier = Modifier.weight(1f),
            )
            Row(Modifier.padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LevelPill(chord.level)
                if (chord.isBarre) Pill("Barre")
            }
        }
        Spacer(Modifier.height(18.dp))
        Column(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 5.dp)
                .padding(top = 16.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LargeChordDiagram(chord)
            FingerLegend()
        }
        Spacer(Modifier.height(22.dp))
        InfoGrid(
            listOf(
                InfoItem(AppIcons.Dot, "Jari dipakai", "${chord.fingerCount} jari", AppColors.Pink),
                InfoItem(
                    AppIcons.Frets, "Rentang fret",
                    chord.fretRange.let { if (it.first == it.last) "Fret ${it.first}" else "Fret ${it.first}–${it.last}" },
                    AppColors.Yellow,
                ),
                InfoItem(AppIcons.Strings, "Senar berbunyi", "${chord.soundedStrings} dari 6", AppColors.Blue),
                InfoItem(
                    AppIcons.Camera, "Latihan kamera",
                    if (chord.isBarre) "Belum bisa" else "Bisa", AppColors.Green,
                ),
            ),
        )
        Spacer(Modifier.height(22.dp))
        SectionTitle("Cara menjari")
        Spacer(Modifier.height(10.dp))
        BodyText(chord.description, color = AppColors.Ink)
        Spacer(Modifier.height(16.dp))
    }
}
