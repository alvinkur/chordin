package com.example.chordin.feature.plus

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.data.model.MAX_ARRANGEMENTS_PER_SONG
import com.example.chordin.data.model.PlusPlan
import com.example.chordin.data.model.formatRupiah

@Composable
fun SubscribeScreen(onTab: (Tab) -> Unit, onBack: () -> Unit, onCheckout: (PlusPlan) -> Unit) {
    var plan by rememberSaveable { mutableStateOf(PlusPlan.Monthly) }
    TabScaffold(Tab.Plus, premium = false, onSelect = onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(Modifier.fillMaxSize().padding(bottom = BottomBarSpace + navBar)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().background(AppColors.Yellow).statusBarsPadding()) {
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(top = 52.dp, end = 28.dp).size(104.dp)
                            .sticker(RoundedCornerShape(32.dp), AppColors.Purple),
                    )
                    Box(
                        Modifier.align(Alignment.BottomEnd).padding(bottom = 36.dp, end = 28.dp).size(56.dp)
                            .sticker(CircleShape, AppColors.Pink),
                    )
                    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 40.dp)) {
                        SquareButton(AppIcons.Back, "Kembali", onBack)
                        Spacer(Modifier.height(16.dp))
                        SquareTile(size = 84.dp, shadow = 4.dp) {
                            Icon(AppIcons.Crown, null, Modifier.size(48.dp), tint = AppColors.Orange)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "ChordIn Plus",
                            style = textStyle(40, FontWeight.ExtraBold, AppColors.OnAccent, 46),
                        )
                        Spacer(Modifier.height(18.dp))
                        BodyText(
                            "Ulik lagunya, simpan versimu sendiri.",
                            Modifier.padding(end = 70.dp),
                            AppColors.OnAccent,
                        )
                    }
                }
                Column(
                    Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Benefit(AppIcons.Frets, "Ubah chord di lirik", "Ganti, tambah, atau hapus chord di lagu yang punya lirik. Ketuk, pilih, selesai.")
                    Benefit(AppIcons.Note, "Geser nada dan capo", "Sesuaikan dengan suaramu, lalu catat fret capo-nya.")
                    Benefit(AppIcons.Library, "Tersimpan di akunmu", "Sampai $MAX_ARRANGEMENTS_PER_SONG ulikan per lagu. Lagu aslinya tetap utuh.")
                }
            }
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlusPlan.entries.forEach { option ->
                        PlanCard(option, selected = option == plan, Modifier.weight(1f)) { plan = option }
                    }
                }
                Spacer(Modifier.height(12.dp))
                AppButton(
                    "Berlangganan",
                    onClick = { onCheckout(plan) },
                    trailingIcon = AppIcons.Chevron,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Mode demo: tidak ada pembayaran sungguhan.",
                    style = textStyle(12, color = AppColors.Muted),
                )
            }
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, title: String, text: String) {
    Row {
        Box(
            Modifier.size(43.dp).sticker(RoundedCornerShape(14.dp), AppColors.PurpleSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(22.dp), tint = AppColors.Purple)
        }
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = textStyle(16, FontWeight.Bold))
            Text(text, style = textStyle(14, color = AppColors.Muted, lineHeight = 20))
        }
    }
}

/** Kartu pilihan paket: nama, harga, dan hemat atau harga per bulan. */
@Composable
private fun PlanCard(plan: PlusPlan, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.sticker(
            RoundedCornerShape(20.dp),
            if (selected) AppColors.PurpleSoft else AppColors.Surface,
            shadow = if (selected) 3.dp else 0.dp,
            shadowColor = AppColors.Purple,
            borderColor = if (selected) AppColors.Purple else AppColors.Ink,
            onClick = onClick,
        ).padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(plan.label, style = textStyle(14, FontWeight.Bold, AppColors.Muted), modifier = Modifier.weight(1f))
            if (plan.savingsPercent > 0) {
                Text(
                    "Hemat ${plan.savingsPercent}%",
                    style = textStyle(11, FontWeight.ExtraBold, AppColors.OnAccent),
                    modifier = Modifier.sticker(RoundedCornerShape(50), AppColors.Yellow, borderWidth = 1.dp)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(plan.price, style = textStyle(20, FontWeight.ExtraBold), maxLines = 1)
        Text(
            if (plan.months == 1) "per bulan" else "${formatRupiah(plan.pricePerMonth)} per bulan",
            style = textStyle(12, color = AppColors.Muted),
            maxLines = 1,
        )
    }
}
