package com.example.chordin.feature.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.NumberedStep
import com.example.chordin.core.ui.ScreenTitle
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Practice
import com.example.chordin.data.model.PracticeHistory
import com.example.chordin.data.model.PracticeKind
import com.example.chordin.data.model.RecentPractice
import com.example.chordin.data.model.Song
import com.example.chordin.data.repository.LocalRepositories
import com.example.chordin.navigation.PickSheet

@Composable
fun LearnScreen(
    premium: Boolean,
    recents: List<RecentPractice>,
    initialSheet: PickSheet?,
    onTab: (Tab) -> Unit,
    onPractice: (Practice) -> Unit,
    onResume: (RecentPractice) -> Unit,
    onPremiumSong: (Song) -> Unit,
) {
    var sheet by rememberSaveable { mutableStateOf(initialSheet) }
    BackHandler(enabled = sheet != null) { sheet = null }

    fun start(practice: Practice) {
        sheet = null
        onPractice(practice)
    }

    TabScaffold(
        selected = Tab.Learn,
        premium = premium,
        onSelect = onTab,
        overlay = {
            when (sheet) {
                PickSheet.Chord -> ChordPickerSheet(
                    onDismiss = { sheet = null },
                    onStart = { start(Practice(chordName = it)) },
                )
                PickSheet.Song -> SongPickerSheet(
                    premium = premium,
                    onDismiss = { sheet = null },
                    onStart = { start(Practice(songId = it)) },
                    onLocked = {
                        sheet = null
                        onPremiumSong(it)
                    },
                )
                null -> Unit
            }
        },
    ) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = BottomBarSpace + navBar),
        ) {
            ScreenTitle("Latihan apa\nsekarang?")
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                ModeCard(
                    title = "Satu chord",
                    subtitle = "Ulang sampai jarimu hafal.",
                    color = AppColors.Yellow,
                    modifier = Modifier.weight(1f),
                    onClick = { sheet = PickSheet.Chord },
                ) { Text("Am", style = textStyle(26, FontWeight.ExtraBold, lineHeight = 32)) }
                ModeCard(
                    title = "Satu lagu",
                    subtitle = "Chord berurutan, satu per satu.",
                    color = AppColors.Pink,
                    modifier = Modifier.weight(1f),
                    onClick = { sheet = PickSheet.Song },
                ) { Icon(AppIcons.Note, null, Modifier.size(30.dp), tint = AppColors.Ink) }
            }
            Spacer(Modifier.height(20.dp))
            val repositories = LocalRepositories.current
            val now = remember { System.currentTimeMillis() }
            val visible = remember(recents, repositories) {
                recents.mapNotNull { entry ->
                    PracticeHistory.title(entry, repositories)?.let { entry to it }
                }.take(3)
            }
            if (visible.isNotEmpty()) {
                SectionTitle("Terakhir dilatih")
                Spacer(Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    visible.forEach { (entry, title) ->
                        RecentRow(title, PracticeHistory.subtitle(entry, now), onClick = { onResume(entry) }) {
                            if (entry.kind == PracticeKind.Chord) {
                                Text(
                                    entry.key,
                                    style = textStyle(chordNameSize(entry.key, 18), FontWeight.ExtraBold),
                                    maxLines = 1,
                                )
                            } else {
                                Icon(AppIcons.Note, null, Modifier.size(22.dp), tint = AppColors.Ink)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(23.dp))
            }
            Column(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(22.dp), AppColors.PurpleSoft, borderColor = AppColors.Purple)
                    .padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Sebelum kamera nyala", style = textStyle(14, FontWeight.Bold))
                NumberedStep(1, "Taruh HP di stand, 40-60 cm darimu.")
                NumberedStep(2, "Pakai kamera depan, posisi portrait.")
                NumberedStep(3, "Ketuk 4 sudut fretboard untuk kalibrasi.")
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
    icon: @Composable BoxScope.() -> Unit,
) {
    Column(
        modifier.heightIn(min = 195.dp)
            .sticker(RoundedCornerShape(28.dp), color, shadow = 4.dp, onClick = onClick)
            .padding(17.dp),
    ) {
        SquareTile(size = 60.dp, content = icon)
        Spacer(Modifier.height(38.dp))
        Text(title, style = textStyle(20, FontWeight.ExtraBold, AppColors.OnAccent, 26))
        Spacer(Modifier.height(8.dp))
        Text(subtitle, style = textStyle(13, color = AppColors.OnAccent, lineHeight = 16))
    }
}

@Composable
private fun RecentRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: @Composable BoxScope.() -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .sticker(RoundedCornerShape(24.dp), AppColors.Surface, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareTile(size = 44.dp, color = AppColors.PurpleSoft, content = icon)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, style = textStyle(16, FontWeight.Bold, lineHeight = 20))
            Text(subtitle, style = textStyle(13, color = AppColors.Muted, lineHeight = 18))
        }
        Icon(AppIcons.Play, "Latih lagi", Modifier.size(24.dp), tint = AppColors.Purple)
    }
}
