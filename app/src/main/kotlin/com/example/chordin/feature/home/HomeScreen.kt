package com.example.chordin.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.ChordDiagram
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.AppState
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.PracticeHistory
import com.example.chordin.data.model.PracticeKind
import com.example.chordin.data.model.RecentPractice
import com.example.chordin.data.model.Song
import com.example.chordin.data.model.isLocked
import com.example.chordin.data.repository.CatalogState
import com.example.chordin.data.repository.LocalRepositories
import kotlinx.coroutines.delay

/** Batas menunggu server; setelahnya layar tetap tampil dengan data yang ada. */
private const val LOAD_TIMEOUT_MS = 5_000L

@Composable
fun HomeScreen(
    state: AppState,
    onTab: (Tab) -> Unit,
    onChord: (String) -> Unit,
    onSong: (Song) -> Unit,
    onContinue: (RecentPractice) -> Unit,
) {
    val repositories = LocalRepositories.current
    val catalog = repositories.catalog

    LaunchedEffect(catalog.state) {
        if (state.homeLoaded) return@LaunchedEffect
        // Jangan menahan layar kalau server lambat; katalog bawaan tetap bisa dipakai.
        if (catalog.state == CatalogState.Loading) delay(LOAD_TIMEOUT_MS)
        state.homeLoaded = true
    }
    val loading = !state.homeLoaded && catalog.state == CatalogState.Loading

    TabScaffold(Tab.Home, state.premium, onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = BottomBarSpace + navBar),
        ) {
            when {
                loading -> HomeSkeleton()
                else -> {
                    Header(state, onAvatar = { onTab(Tab.Profile) })
                    if (catalog.state == CatalogState.Failed) {
                        Spacer(Modifier.height(16.dp))
                        OfflineNotice(onRetry = catalog::refresh)
                    }
                    Spacer(Modifier.height(24.dp))
                    val recent = remember(state.recents, repositories) {
                        state.recents.firstOrNull { PracticeHistory.title(it, repositories) != null }
                    }
                    ContinueCard(
                        recent = recent,
                        title = recent?.let { PracticeHistory.title(it, repositories) },
                        onResume = onContinue,
                        onStart = { onTab(Tab.Learn) },
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth()) {
                        SectionTitle("Chord Library", Modifier.weight(1f).alignByBaseline())
                        Text(
                            "Lihat semua",
                            style = textStyle(14, FontWeight.SemiBold, AppColors.Purple),
                            modifier = Modifier.alignByBaseline()
                                .clickable(role = Role.Button) { onTab(Tab.Library) }
                                .minimumInteractiveComponentSize(),
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("C", "G", "Am", "Em").map(repositories.chords::chord).forEach { chord ->
                            Column(
                                Modifier.weight(1f).height(110.dp)
                                    .sticker(
                                        RoundedCornerShape(20.dp),
                                        if (chord.name == "Am") AppColors.PurpleSoft else AppColors.Surface,
                                        onClick = { onChord(chord.name) },
                                    )
                                    .padding(top = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(chord.name, style = textStyle(20, FontWeight.Bold, lineHeight = 26))
                                Spacer(Modifier.height(8.dp))
                                ChordDiagram(chord)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth()) {
                        SectionTitle("Top lagu", Modifier.weight(1f).alignByBaseline())
                        Text(
                            "Paling sering dimainkan",
                            style = textStyle(13, color = AppColors.Muted),
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        repositories.songs.songs.forEachIndexed { index, song ->
                            SongRow(index + 1, song, locked = song.isLocked(state.premium)) { onSong(song) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(state: AppState, onAvatar: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Halo, ${state.firstName}", style = textStyle(14, color = AppColors.Muted, lineHeight = 17))
                if (state.premium) {
                    Spacer(Modifier.width(10.dp))
                    Pill("Plus", color = AppColors.Yellow, icon = AppIcons.Crown)
                }
            }
            Text(
                "Mau genjreng lagu apa hari ini?",
                style = textStyle(30, FontWeight.Bold, lineHeight = 33),
            )
        }
        if (onAvatar != null) {
            Box(
                Modifier.padding(top = 18.dp).size(52.dp)
                    .sticker(RoundedCornerShape(18.dp), AppColors.Pink, shadow = 3.dp, onClick = onAvatar)
                    .semantics { contentDescription = "Buka profil" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    state.initials,
                    style = textStyle(18, FontWeight.Bold, AppColors.OnAccent),
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
    }
}

/** Latihan terakhir, atau ajakan memulai kalau akun ini belum pernah berlatih. */
@Composable
private fun ContinueCard(
    recent: RecentPractice?,
    title: String?,
    onResume: (RecentPractice) -> Unit,
    onStart: () -> Unit,
) {
    val now = remember { System.currentTimeMillis() }
    val onClick = if (recent != null) ({ onResume(recent) }) else onStart
    Row(
        Modifier.fillMaxWidth().heightIn(min = 99.dp)
            .sticker(RoundedCornerShape(24.dp), AppColors.Yellow, shadow = 4.dp, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareTile {
            if (recent?.kind == PracticeKind.Chord) {
                Text(
                    recent.key,
                    style = textStyle(chordNameSize(recent.key, 28), FontWeight.ExtraBold, AppColors.Ink, 34),
                    maxLines = 1,
                )
            } else {
                Icon(AppIcons.Note, null, Modifier.size(28.dp), tint = AppColors.Ink)
            }
        }
        Column(Modifier.weight(1f).padding(start = 14.dp, end = 8.dp)) {
            Text(
                if (recent != null) "Lanjut latihan" else "Belum ada latihan",
                style = textStyle(13, color = AppColors.OnAccent),
            )
            Text(
                title ?: "Mulai sekarang",
                style = textStyle(18, FontWeight.Bold, AppColors.OnAccent, 22),
            )
            Text(
                if (recent != null) PracticeHistory.subtitle(recent, now) else "Pilih satu chord atau lagu.",
                style = textStyle(13, color = AppColors.OnAccent),
            )
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(AppColors.Night),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AppIcons.Play, "Mulai latihan", Modifier.size(28.dp), tint = AppColors.Yellow)
        }
    }
}

@Composable
private fun SongRow(rank: Int, song: Song, locked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .sticker(RoundedCornerShape(20.dp), AppColors.Surface, onClick = onClick)
            .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "$rank",
            style = textStyle(
                26, FontWeight.ExtraBold,
                if (rank <= 3) AppColors.Purple else AppColors.Muted, 32,
            ),
            modifier = Modifier.width(44.dp),
        )
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                song.title, style = textStyle(16, FontWeight.Bold, lineHeight = 20),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                song.artist, style = textStyle(13, color = AppColors.Muted, lineHeight = 18),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        if (song.premium) {
            Pill(
                "Premium",
                color = AppColors.Yellow,
                icon = AppIcons.Crown,
                contentColor = AppColors.OnAccent,
            )
        }
        else Pill("Free", color = AppColors.Mint)
        Spacer(Modifier.width(14.dp))
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            if (locked) Icon(AppIcons.Lock, "Terkunci", Modifier.size(20.dp), tint = AppColors.Muted)
            else Icon(AppIcons.Chevron, null, Modifier.size(24.dp), tint = AppColors.Ink)
        }
    }
}
