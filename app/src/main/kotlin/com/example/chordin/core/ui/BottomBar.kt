package com.example.chordin.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle

enum class Tab(val label: String) {
    Home("Home"),
    Library("Library"),
    Learn("Belajar"),
    Plus("Plus"),
    Profile("Profile"),
}

private val Tab.icon: ImageVector
    get() = when (this) {
        Tab.Home -> AppIcons.Home
        Tab.Library -> AppIcons.Library
        Tab.Learn -> AppIcons.Note
        Tab.Plus -> AppIcons.Crown
        Tab.Profile -> AppIcons.Person
    }

/** Bentuk pick gitar. */
val PickShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, h * 0.01f)
    cubicTo(w * 0.82f, h * 0.01f, w * 0.99f, h * 0.14f, w * 0.99f, h * 0.34f)
    cubicTo(w * 0.99f, h * 0.58f, w * 0.72f, h * 0.85f, w * 0.5f, h * 0.99f)
    cubicTo(w * 0.28f, h * 0.85f, w * 0.01f, h * 0.58f, w * 0.01f, h * 0.34f)
    cubicTo(w * 0.01f, h * 0.14f, w * 0.18f, h * 0.01f, w * 0.5f, h * 0.01f)
    close()
}

/** Ruang kosong di bawah konten supaya tidak tertutup bottom bar. */
val BottomBarSpace = 120.dp

/** Halaman tab: konten, bottom bar, lalu overlay (misalnya bottom sheet). */
@Composable
fun TabScaffold(
    selected: Tab,
    premium: Boolean,
    onSelect: (Tab) -> Unit,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(AppColors.Background)) {
        content()
        BottomBar(selected, premium, onSelect, Modifier.align(Alignment.BottomCenter))
        overlay()
    }
}

@Composable
fun BottomBar(
    selected: Tab,
    premium: Boolean,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    // User Premium tidak melihat tab Plus
    val tabs = Tab.entries.filter { !(premium && it == Tab.Plus) }
    Box(
        modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth()
            .height(99.dp),
    ) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(67.dp)
                .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 4.dp),
        )
        Row(Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                // Saat Premium, Profile mengisi dua slot agar Belajar tetap di tengah
                val slots = if (premium && tab == Tab.Profile) 2f else 1f
                BottomItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(slots).fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun BottomItem(tab: Tab, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Box(modifier.selectable(selected = selected, onClick = onClick, role = Role.Tab)) {
        if (tab == Tab.Learn) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .size(width = 56.dp, height = 62.dp)
                    .sticker(PickShape, if (selected) AppColors.Yellow else AppColors.Purple, shadow = 4.dp),
            ) {
                Icon(
                    tab.icon,
                    contentDescription = null,
                    tint = if (selected) AppColors.OnAccent else AppColors.White,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp).size(26.dp),
                )
            }
        } else if (selected) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .size(48.dp)
                    .sticker(RoundedCornerShape(16.dp), AppColors.Purple, shadow = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(tab.icon, null, Modifier.size(26.dp), tint = AppColors.White)
            }
        } else {
            Icon(
                tab.icon,
                contentDescription = null,
                tint = AppColors.Muted,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 47.dp).size(24.dp),
            )
        }
        Text(
            tab.label,
            style = textStyle(
                size = 11,
                weight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) AppColors.Ink else AppColors.Muted,
                lineHeight = 14,
            ),
            maxLines = 1,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
        )
    }
}
