package com.example.chordin.core.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.Level

/** Halaman penuh: konten bisa di-scroll, tombol tetap di bawah. */
@Composable
fun Page(
    background: Color = AppColors.Background,
    bottom: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(background).statusBarsPadding().navigationBarsPadding(),
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            content = content,
        )
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = bottom,
        )
    }
}

/** Warna ikon status bar: true untuk latar gelap. */
@Composable
fun StatusBarIcons(light: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !light
            controller.isAppearanceLightNavigationBars = !light
        }
    }
}

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AppColors.Surface,
    icon: ImageVector? = null,
    contentColor: Color = AppColors.Ink,
) {
    Row(
        modifier
            .heightIn(min = 26.dp)
            .sticker(CircleShape, color, borderWidth = 1.dp)
            .padding(horizontal = 11.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(13.dp), tint = contentColor)
        Text(
            text,
            style = textStyle(12, FontWeight.Bold, contentColor, 16),
            maxLines = 1,
        )
    }
}

@Composable
fun LevelPill(level: Level, modifier: Modifier = Modifier) {
    Pill(level.label, modifier, if (level == Level.Basic) AppColors.Mint else AppColors.PurpleSoft)
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = textStyle(34, FontWeight.ExtraBold, lineHeight = 38), modifier = modifier)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = textStyle(20, FontWeight.Bold, lineHeight = 26), modifier = modifier)
}

@Composable
fun BodyText(text: String, modifier: Modifier = Modifier, color: Color = AppColors.Muted) {
    Text(text, style = textStyle(16, color = color, lineHeight = 24), modifier = modifier)
}

/** Satu informasi ringkas: ikon berwarna, label kecil, dan nilai besar. */
data class InfoItem(val icon: ImageVector, val label: String, val value: String, val color: Color)

/** Kisi informasi dua kolom, untuk halaman detail. */
@Composable
fun InfoGrid(items: List<InfoItem>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { InfoTile(it, Modifier.weight(1f)) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfoTile(item: InfoItem, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).sticker(RoundedCornerShape(16.dp), item.color, borderWidth = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, null, Modifier.size(24.dp), tint = AppColors.OnAccent)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.label, style = textStyle(12, color = AppColors.Muted, lineHeight = 16), maxLines = 1)
            Text(item.value, style = textStyle(17, FontWeight.Bold, lineHeight = 22), maxLines = 1)
        }
    }
}

/** Nama chord panjang (Cmaj7, Asus4) diperkecil supaya tidak menabrak elemen di sebelahnya. */
fun chordNameSize(name: String, normal: Int): Int = when {
    name.length <= 3 -> normal
    name.length == 4 -> normal * 9 / 10
    else -> normal * 7 / 10
}

@Composable
fun FingerLegend(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Finger.entries.forEach { finger ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).sticker(CircleShape, finger.color, borderWidth = 1.dp))
                Spacer(Modifier.width(5.dp))
                Text(finger.label, style = textStyle(12, color = AppColors.Muted), maxLines = 1)
            }
        }
    }
}

@Composable
fun NumberedStep(number: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(AppColors.Purple),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = textStyle(12, FontWeight.Bold, AppColors.White, 16))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = textStyle(14))
    }
}

@Composable
fun SquareTile(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = AppColors.Surface,
    shadow: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier.size(size).sticker(RoundedCornerShape(size * 0.28f), color, shadow = shadow),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Logo pick gitar. */
@Composable
fun PickLogo(modifier: Modifier = Modifier, color: Color = AppColors.White) {
    Box(modifier.size(width = 30.dp, height = 32.dp).sticker(PickShape, color))
}
