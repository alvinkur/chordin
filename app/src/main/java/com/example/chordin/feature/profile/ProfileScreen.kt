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

@Composable
fun ProfileScreen(state: AppState, onTab: (Tab) -> Unit, onLogout: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }

    TabScaffold(Tab.Profile, state.premium, onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = BottomBarSpace + navBar),
        ) {
            ScreenTitle("Profile")
            Spacer(Modifier.height(26.dp))
            Row(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(28.dp), AppColors.White, shadow = 4.dp)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SquareTile(size = 71.dp, color = AppColors.Pink) {
                    Text(state.initials, style = textStyle(26, FontWeight.ExtraBold, lineHeight = 32))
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
                        Text("Upgrade ke ChordIn Plus", style = textStyle(13, color = AppColors.PurpleSoft, lineHeight = 17))
                    }
                    Icon(AppIcons.Chevron, null, Modifier.size(24.dp), tint = AppColors.White)
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionTitle("Tampilan")
            Spacer(Modifier.height(18.dp))
            // Pilihan tersimpan, tetapi tema gelap belum diterapkan (desainnya belum ada)
            Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                ThemeCard(dark = false, selected = !state.darkSelected, Modifier.weight(1f)) { state.darkSelected = false }
                ThemeCard(dark = true, selected = state.darkSelected, Modifier.weight(1f)) { state.darkSelected = true }
            }
            Spacer(Modifier.height(18.dp))
            Text("Awalnya ikut pengaturan HP-mu.", style = textStyle(13, color = AppColors.Muted))
            Spacer(Modifier.height(16.dp))
            SectionTitle("Akun")
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().height(55.dp)
                    .sticker(RoundedCornerShape(18.dp), AppColors.White, onClick = { confirm = true })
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
}

@Composable
private fun ThemeCard(dark: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val content = if (dark) AppColors.White else AppColors.Ink
    Column(
        modifier.height(91.dp)
            .sticker(
                RoundedCornerShape(22.dp),
                if (dark) AppColors.Ink else AppColors.White,
                shadow = if (selected) 4.dp else 0.dp,
                shadowColor = AppColors.Purple,
                onClick = onClick,
            )
            .padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(
            if (dark) AppIcons.Moon else AppIcons.Sun,
            null,
            Modifier.size(24.dp),
            tint = if (dark) Color(0xFF9B84FF) else AppColors.Orange,
        )
        Text(
            if (dark) "Gelap" else "Terang",
            style = textStyle(15, if (selected) FontWeight.Bold else FontWeight.Medium, content),
        )
    }
}

@Composable
private fun LogoutDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.padding(end = 5.dp, bottom = 5.dp).fillMaxWidth()
                .sticker(RoundedCornerShape(28.dp), AppColors.White, shadow = 5.dp)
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
