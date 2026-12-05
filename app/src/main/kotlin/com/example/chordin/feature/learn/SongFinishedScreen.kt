package com.example.chordin.feature.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.data.model.ChordStatus
import com.example.chordin.data.model.Song

@Composable
fun SongFinishedScreen(
    song: Song,
    results: List<ChordStatus>,
    onRepeat: () -> Unit,
    onHome: () -> Unit,
) {
    BackHandler(onBack = onHome)
    val matched = results.count { it == ChordStatus.Matched }

    Page(
        bottom = {
            AppButton("Ulangi lagu", onRepeat, icon = AppIcons.Replay)
            AppButton("Kembali ke Home", onHome, kind = ButtonKind.Secondary)
        },
    ) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            SquareTile(size = 94.dp, color = AppColors.Yellow, shadow = 5.dp) {
                Icon(AppIcons.Star, null, Modifier.size(52.dp), tint = AppColors.OnAccent)
            }
            Box(Modifier.align(Alignment.TopEnd).size(87.dp).sticker(CircleShape, AppColors.Pink))
            Box(
                Modifier.align(Alignment.BottomEnd).size(47.dp)
                    .sticker(RoundedCornerShape(15.dp), AppColors.Blue),
            )
        }
        Text("Lagu selesai!", style = textStyle(38, FontWeight.ExtraBold, lineHeight = 46))
        Spacer(Modifier.height(14.dp))
        BodyText("${song.title}, ${song.artist}")
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            StatCard(matched, "chord pas", AppColors.Mint, Modifier.weight(1f))
            StatCard(results.size - matched, "dilewati", AppColors.Surface, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("Urutan chord")
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            song.chords.zip(results).chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    row.forEach { (name, status) -> ResultTile(name, status, Modifier.weight(1f)) }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: Int, label: String, color: Color, modifier: Modifier) {
    Column(modifier.sticker(RoundedCornerShape(22.dp), color).padding(17.dp)) {
        Text("$value", style = textStyle(38, FontWeight.ExtraBold, lineHeight = 46))
        Spacer(Modifier.height(6.dp))
        Text(label, style = textStyle(14))
    }
}

@Composable
private fun ResultTile(name: String, status: ChordStatus, modifier: Modifier) {
    val matched = status == ChordStatus.Matched
    Column(
        modifier.sticker(
            RoundedCornerShape(18.dp),
            if (matched) AppColors.Surface else AppColors.Background,
            borderColor = if (matched) AppColors.Ink else AppColors.Muted,
        ).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            name,
            style = textStyle(20, FontWeight.ExtraBold, if (matched) AppColors.Ink else AppColors.Muted, 26),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            status.label,
            style = textStyle(11, FontWeight.Bold, if (matched) AppColors.GreenText else AppColors.Muted),
            maxLines = 1,
        )
    }
}
