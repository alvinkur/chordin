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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BottomBarSpace
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.core.ui.Tab
import com.example.chordin.core.ui.TabScaffold
import com.example.chordin.data.model.PlusPlan
import com.example.chordin.data.model.PremiumSubscription
import com.example.chordin.data.model.PremiumSubscription.Status
import com.example.chordin.data.model.formatDateId

/**
 * Halaman akun premium: status langganan, tanggal dibeli dan berakhir, benefit, dan pilihan
 * perpanjangan. [subscription] null untuk akun premium lama yang tanggalnya belum tercatat.
 */
@Composable
fun PremiumStatusScreen(
    subscription: PremiumSubscription?,
    onTab: (Tab) -> Unit,
    onBack: () -> Unit,
    onRenew: (PlusPlan) -> Unit,
    now: Long = remember { System.currentTimeMillis() },
) {
    var plan by rememberSaveable { mutableStateOf(subscription?.plan ?: PlusPlan.Monthly) }
    val status = subscription?.status(now) ?: Status.Active
    val expired = status == Status.Expired
    // Tanggal berakhir yang akan didapat kalau paket yang dipilih dibayar sekarang
    val newExpiry = (subscription?.renewed(plan, now) ?: PremiumSubscription.start(plan, now)).expiresAt

    TabScaffold(Tab.Plus, onSelect = onTab) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(bottom = BottomBarSpace + navBar),
        ) {
            Box(Modifier.fillMaxWidth().background(AppColors.Yellow).statusBarsPadding()) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(top = 52.dp, end = 28.dp).size(88.dp)
                        .sticker(RoundedCornerShape(28.dp), AppColors.Purple),
                )
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(bottom = 30.dp, end = 28.dp).size(48.dp)
                        .sticker(CircleShape, AppColors.Pink),
                )
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp)) {
                    SquareButton(AppIcons.Back, "Kembali", onBack)
                    Spacer(Modifier.height(16.dp))
                    SquareTile(size = 72.dp, shadow = 4.dp) {
                        Icon(AppIcons.Crown, null, Modifier.size(40.dp), tint = AppColors.Orange)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("ChordIn Plus", style = textStyle(34, FontWeight.ExtraBold, AppColors.OnAccent, 40))
                    Spacer(Modifier.height(10.dp))
                    when (status) {
                        Status.Active -> Pill("Aktif", color = AppColors.Mint, icon = AppIcons.Check)
                        Status.ExpiringSoon -> Pill("Segera berakhir", color = AppColors.White, icon = AppIcons.Info)
                        Status.Expired -> Pill("Sudah berakhir", color = AppColors.RedSoft, icon = AppIcons.Info)
                    }
                }
            }

            Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                SubscriptionCard(subscription, status, now)
                Spacer(Modifier.height(24.dp))

                SectionTitle("Benefit kamu")
                Spacer(Modifier.height(14.dp))
                PlusBenefits()
                Spacer(Modifier.height(28.dp))

                SectionTitle(if (expired) "Aktifkan lagi" else "Perpanjang langganan")
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlusPlan.entries.forEach { option ->
                        PlanCard(option, selected = option == plan, Modifier.weight(1f)) { plan = option }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Masa aktif jadi sampai ${formatDateId(newExpiry)}.",
                    style = textStyle(13, color = AppColors.Muted),
                )
                Spacer(Modifier.height(14.dp))
                AppButton(
                    if (expired) "Aktifkan lagi" else "Perpanjang",
                    onClick = { onRenew(plan) },
                    trailingIcon = AppIcons.Chevron,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Mode demo: tidak ada pembayaran sungguhan.",
                    style = textStyle(12, color = AppColors.Muted),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun SubscriptionCard(subscription: PremiumSubscription?, status: Status, now: Long) {
    Column(
        Modifier.fillMaxWidth()
            .sticker(RoundedCornerShape(24.dp), AppColors.Surface, shadow = 4.dp, shadowColor = AppColors.Purple)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        if (subscription == null) {
            Text(
                "Akun ini premium, tapi tanggal pembeliannya belum tercatat. " +
                    "Perpanjang untuk mulai mencatat masa aktif langgananmu.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 20),
                modifier = Modifier.padding(vertical = 10.dp),
            )
            return
        }
        DetailRow("Paket", "${subscription.plan.label} · ${subscription.plan.price}")
        Divider()
        DetailRow("Dibeli pada", formatDateId(subscription.purchasedAt))
        Divider()
        DetailRow("Berlaku hingga", formatDateId(subscription.expiresAt))
        Divider()
        val days = subscription.daysLeft(now)
        DetailRow(
            "Sisa waktu",
            if (status == Status.Expired) "Sudah berakhir" else "$days hari lagi",
            emphasis = status != Status.Active,
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, emphasis: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = textStyle(14, color = AppColors.Muted), modifier = Modifier.weight(1f))
        Text(
            value,
            style = textStyle(15, FontWeight.Bold, if (emphasis) AppColors.Red else AppColors.Ink),
        )
    }
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(AppColors.Line))
}
