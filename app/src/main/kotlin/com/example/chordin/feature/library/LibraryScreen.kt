package com.example.chordin.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.ChordDiagram
import com.example.chordin.core.ui.FingerLegend
import com.example.chordin.core.ui.LevelPill
import com.example.chordin.core.ui.ScreenTitle
import com.example.chordin.core.ui.SearchField
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.matches
import com.example.chordin.data.repository.LocalRepositories

@Composable
fun LibraryScreen(premium: Boolean, onTab: (Tab) -> Unit, onChord: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf<Level?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val chords = LocalRepositories.current.chords.chords
        .filter { (filter == null || it.level == filter) && it.matches(query) }

    TabScaffold(Tab.Library, premium, onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = BottomBarSpace + navBar),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    ScreenTitle("Chord Library")
                    Spacer(Modifier.height(14.dp))
                    BodyText("Ketuk chord untuk melihat bentuk jarinya.")
                    Spacer(Modifier.height(16.dp))
                    SearchField(query, { query = it }, "Cari chord, mis. Am atau maj7")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(null, Level.Basic, Level.Intermediate).forEach { level ->
                            FilterChipItem(level?.label ?: "Semua", filter == level) { filter = level }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    FingerLegend()
                }
            }
            if (chords.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (query.isBlank()) "Belum ada chord di tingkat ini."
                            else "Tidak ada chord \"${query.trim()}\".",
                            style = textStyle(16, FontWeight.Bold, lineHeight = 22),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("Coba kata kunci lain atau ganti filter.", style = textStyle(14, color = AppColors.Muted))
                        if (query.isNotBlank() || filter != null) {
                            Text(
                                "Hapus pencarian dan filter",
                                style = textStyle(14, FontWeight.Bold, AppColors.Purple),
                                modifier = Modifier
                                    .clickable(role = Role.Button) { query = ""; filter = null }
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 8.dp),
                            )
                        }
                    }
                }
            }
            items(chords.chunked(2)) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    pair.forEach { chord ->
                        ChordTile(chord, Modifier.weight(1f)) { onChord(chord.name) }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.height(36.dp)
                .sticker(CircleShape, if (selected) AppColors.Night else AppColors.Surface)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = textStyle(14, FontWeight.Bold, if (selected) AppColors.White else AppColors.Ink))
        }
    }
}

@Composable
private fun ChordTile(chord: Chord, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(132.dp)
            .sticker(RoundedCornerShape(24.dp), AppColors.Surface, shadow = 4.dp, onClick = onClick),
    ) {
        Text(
            chord.name,
            style = textStyle(chordNameSize(chord.name, 38), FontWeight.ExtraBold, lineHeight = 44),
            modifier = Modifier.padding(start = 15.dp, top = 5.dp),
        )
        ChordDiagram(
            chord,
            Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 12.dp),
            scale = 1.13f,
        )
        LevelPill(chord.level, Modifier.align(Alignment.BottomStart).padding(start = 15.dp, bottom = 13.dp))
    }
}
