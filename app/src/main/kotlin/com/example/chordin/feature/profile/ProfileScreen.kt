package com.example.chordin.feature.profile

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.ScreenTitle
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.data.AppState
import com.example.chordin.data.model.ThemeMode
import com.example.chordin.data.model.formatDateId

@Composable
fun ProfileScreen(
    state: AppState,
    onTab: (Tab) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onManageSubscription: () -> Unit,
    onLogout: () -> Unit,
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    var changePassword by rememberSaveable { mutableStateOf(false) }
    var license by rememberSaveable { mutableStateOf(false) }

    TabScaffold(Tab.Profile, onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = BottomBarSpace + navBar),
        ) {
            ScreenTitle("Profile")
            Spacer(Modifier.height(26.dp))
            Row(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 4.dp)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SquareTile(size = 71.dp, color = AppColors.Pink) {
                    Text(
                        state.initials,
                        style = textStyle(26, FontWeight.ExtraBold, AppColors.OnAccent, 32),
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.name, style = textStyle(22, FontWeight.ExtraBold, lineHeight = 28))
                    Spacer(Modifier.height(4.dp))
                    Text(state.email, style = textStyle(14, color = AppColors.Muted))
                    Spacer(Modifier.height(5.dp))
                    if (state.premium) Pill("Akun Premium", color = AppColors.Yellow, icon = AppIcons.Crown)
                    else Pill("Akun Free", color = AppColors.Mint)
                }
            }
            if (!state.premium) {
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth()
                        .sticker(RoundedCornerShape(24.dp), AppColors.Purple, onClick = { onTab(Tab.Plus) })
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(AppIcons.Crown, null, Modifier.size(26.dp), tint = AppColors.Yellow)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Buka chord original", style = textStyle(15, FontWeight.Bold, AppColors.White, 18))
                        Text(
                            "Upgrade ke ChordIn Plus",
                            style = textStyle(13, color = AppColors.White.copy(alpha = 0.8f), lineHeight = 17),
                        )
                    }
                    Icon(AppIcons.Chevron, null, Modifier.size(24.dp), tint = AppColors.White)
                }
            } else {
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.fillMaxWidth()
                        .sticker(RoundedCornerShape(24.dp), AppColors.Yellow, onClick = onManageSubscription)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(AppIcons.Crown, null, Modifier.size(26.dp), tint = AppColors.Orange)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ChordIn Plus", style = textStyle(15, FontWeight.Bold, AppColors.OnAccent, 18))
                        Text(
                            state.subscription?.let { "Berlaku hingga ${formatDateId(it.expiresAt)}" }
                                ?: "Lihat benefit dan perpanjang",
                            style = textStyle(13, color = AppColors.OnAccent.copy(alpha = 0.75f), lineHeight = 17),
                        )
                    }
                    Icon(AppIcons.Chevron, null, Modifier.size(24.dp), tint = AppColors.OnAccent)
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionTitle("Tampilan")
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeMode.entries.forEach { mode ->
                    ThemeCard(
                        mode = mode,
                        selected = state.themeMode == mode,
                        modifier = Modifier.weight(1f),
                        onClick = { onThemeChange(mode) },
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Pilihan tersimpan otomatis.", style = textStyle(13, color = AppColors.Muted))
            Spacer(Modifier.height(16.dp))
            SectionTitle("Akun")
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().height(55.dp)
                    .sticker(
                        RoundedCornerShape(18.dp), AppColors.Surface,
                        onClick = { changePassword = true },
                    )
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Lock, null, Modifier.size(22.dp), tint = AppColors.Purple)
                Spacer(Modifier.width(12.dp))
                Text("Ubah password", style = textStyle(16, FontWeight.Bold))
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(55.dp)
                    .sticker(RoundedCornerShape(18.dp), AppColors.Surface, onClick = { license = true })
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Info, null, Modifier.size(22.dp), tint = AppColors.Purple)
                Spacer(Modifier.width(12.dp))
                Text("Lisensi data chord", style = textStyle(16, FontWeight.Bold))
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(55.dp)
                    .sticker(RoundedCornerShape(18.dp), AppColors.Surface, onClick = { confirm = true })
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Logout, null, Modifier.size(22.dp), tint = AppColors.Red)
                Spacer(Modifier.width(12.dp))
                Text("Keluar", style = textStyle(16, FontWeight.Bold, AppColors.Red))
            }
        }
    }

    if (confirm) {
        LogoutDialog(onCancel = { confirm = false }, onConfirm = onLogout)
    }
    if (changePassword) {
        ChangePasswordDialog(onDismiss = { changePassword = false })
    }
    if (license) {
        LicenseDialog(onDismiss = { license = false })
    }
}

@Composable
private fun ThemeCard(mode: ThemeMode, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    // Kartu ini adalah pratinjau tema, jadi warnanya sengaja tidak ikut tema aktif
    val background = when (mode) {
        ThemeMode.Light -> AppColors.White
        ThemeMode.Dark -> AppColors.Night
        ThemeMode.System -> Color(0xFFD9D5E8)
    }
    val content = if (mode == ThemeMode.Dark) AppColors.White else AppColors.OnAccent
    val icon = when (mode) {
        ThemeMode.Light -> AppIcons.Sun
        ThemeMode.Dark -> AppIcons.Moon
        ThemeMode.System -> AppIcons.Contrast
    }
    val iconTint = when (mode) {
        ThemeMode.Light -> AppColors.Orange
        ThemeMode.Dark -> Color(0xFF9B84FF)
        ThemeMode.System -> AppColors.Purple
    }
    val label = when (mode) {
        ThemeMode.Light -> "Terang"
        ThemeMode.Dark -> "Gelap"
        ThemeMode.System -> "Sistem"
    }
    Column(
        modifier.height(91.dp)
            .sticker(
                RoundedCornerShape(22.dp),
                background,
                shadow = if (selected) 4.dp else 0.dp,
                shadowColor = AppColors.Purple,
                onClick = onClick,
            )
            .padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = iconTint)
        Text(
            label,
            style = textStyle(15, if (selected) FontWeight.Bold else FontWeight.Medium, content),
            maxLines = 1,
        )
    }
}

@Composable
private fun LogoutDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.padding(end = 5.dp, bottom = 5.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 5.dp)
                .padding(22.dp),
        ) {
            Box(
                Modifier.size(55.dp).sticker(RoundedCornerShape(18.dp), AppColors.RedSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Logout, null, Modifier.size(26.dp), tint = AppColors.Red)
            }
            Spacer(Modifier.height(18.dp))
            Text("Keluar dari ChordIn?", style = textStyle(24, FontWeight.ExtraBold, lineHeight = 30))
            Spacer(Modifier.height(8.dp))
            BodyText("Kamu perlu masuk lagi untuk lanjut latihan.")
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AppButton("Batal", onCancel, Modifier.weight(1f), ButtonKind.Secondary, textSize = 16)
                AppButton("Keluar", onConfirm, Modifier.weight(1f), ButtonKind.Danger, textSize = 16)
            }
        }
    }
}
