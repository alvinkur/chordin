package com.example.chordin.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.chordNameSize
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Song
import com.example.chordin.data.model.isLocked
import com.example.chordin.data.repository.LocalRepositories

@Composable
private fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxSheetHeight = maxHeight * 0.92f
        Box(
            Modifier.fillMaxSize().background(AppColors.Night.copy(alpha = 0.6f))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .sticker(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), AppColors.Surface)
                // Ketukan di dalam sheet tidak boleh menutupnya
                .pointerInput(Unit) { detectTapGestures { } }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 13.dp, bottom = 30.dp),
        ) {
            Box(
                Modifier.align(Alignment.CenterHorizontally).size(44.dp, 5.dp)
                    .clip(CircleShape).background(AppColors.Line),
            )
            Spacer(Modifier.height(18.dp))
            content()
        }
    }
}

@Composable
fun ChordPickerSheet(onDismiss: () -> Unit, onStart: (String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf("Am") }

    BottomSheet(onDismiss) {
        Text("Pilih chord", style = textStyle(24, FontWeight.ExtraBold, lineHeight = 30))
        Spacer(Modifier.height(8.dp))
        Text("Chord barre belum bisa dinilai kamera.", style = textStyle(14, color = AppColors.Muted))
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            LocalRepositories.current.chords.chords.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    row.forEach { chord ->
                        val isSelected = chord.name == selected
                        val enabled = !chord.isBarre
                        Box(
                            Modifier.weight(1f).height(55.dp).sticker(
                                RoundedCornerShape(18.dp),
                                color = when {
                                    isSelected -> AppColors.Purple
                                    enabled -> AppColors.Surface
                                    else -> AppColors.Background
                                },
                                shadow = if (isSelected) 3.dp else 0.dp,
                                borderColor = if (enabled) AppColors.Ink else AppColors.Line,
                                onClick = if (enabled) {
                                    { selected = chord.name }
                                } else null,
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                chord.name,
                                style = textStyle(
                                    chordNameSize(chord.name, 19), FontWeight.ExtraBold,
                                    when {
                                        isSelected -> AppColors.White
                                        enabled -> AppColors.Ink
                                        else -> AppColors.Muted
                                    },
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(23.dp))
        AppButton("Latihan $selected", { onStart(selected) }, icon = AppIcons.Camera)
    }
}

@Composable
fun SongPickerSheet(
    premium: Boolean,
    onDismiss: () -> Unit,
    onStart: (String) -> Unit,
    onLocked: (Song) -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf("komang") }

    BottomSheet(onDismiss) {
        Text("Pilih lagu", style = textStyle(24, FontWeight.ExtraBold, lineHeight = 30))
        Spacer(Modifier.height(8.dp))
        Text("Chord-nya muncul berurutan, satu per satu.", style = textStyle(14, color = AppColors.Muted))
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            LocalRepositories.current.songs.songs.forEach { song ->
                val locked = song.isLocked(premium)
                SongOption(song, selected = song.id == selected, locked = locked) {
                    if (locked) onLocked(song) else selected = song.id
                }
            }
        }
        if (!premium) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Lagu dengan gembok membuka halaman ChordIn Plus.",
                style = textStyle(12, color = AppColors.Muted),
            )
        }
        Spacer(Modifier.height(16.dp))
        AppButton(
            "Latihan ${LocalRepositories.current.songs.song(selected).title}",
            { onStart(selected) },
            icon = AppIcons.Camera,
        )
    }
}

@Composable
private fun SongOption(song: Song, selected: Boolean, locked: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .sticker(
                RoundedCornerShape(18.dp),
                if (selected) AppColors.PurpleSoft else AppColors.Surface,
                shadow = if (selected) 3.dp else 0.dp,
                shadowColor = AppColors.Purple,
                borderColor = if (selected) AppColors.Purple else AppColors.Ink,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareTile(size = 40.dp, color = if (song.premium) AppColors.Yellow else AppColors.Surface) {
            Icon(
                if (song.premium) AppIcons.Crown else AppIcons.Note,
                null,
                Modifier.size(20.dp),
                tint = if (song.premium) AppColors.OnAccent else AppColors.Ink,
            )
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                song.title, style = textStyle(15, FontWeight.Bold, lineHeight = 19),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${song.artist}, ${song.chordCount} chord",
                style = textStyle(12, color = AppColors.Muted, lineHeight = 16),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            when {
                locked -> Icon(AppIcons.Lock, "Terkunci", Modifier.size(20.dp), tint = AppColors.Muted)
                selected -> Box(
                    Modifier.fillMaxSize().sticker(CircleShape, AppColors.Purple, borderWidth = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Check, "Dipilih", Modifier.size(16.dp), tint = AppColors.White)
                }
                else -> Box(Modifier.fillMaxSize().border(1.5.dp, AppColors.Line, CircleShape))
            }
        }
    }
}
