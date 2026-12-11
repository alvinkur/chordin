package com.example.chordin.feature.plus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.Pill
import com.example.chordin.core.ui.SectionTitle
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.data.model.PlusPlan
import kotlinx.coroutines.delay

private enum class PaymentMethod(val title: String, val badge: String, val detail: String) {
    Gopay("GoPay", "GP", "Dompet digital"),
    Ovo("OVO", "OVO", "Dompet digital"),
    Bank("Transfer Bank", "VA", "Virtual account"),
}

/**
 * Checkout demo. Tidak ada transaksi nyata: menekan tombol hanya menunggu
 * sebentar lalu mengaktifkan status Plus lokal.
 */
@Composable
fun SubscribePaymentScreen(plan: PlusPlan, onBack: () -> Unit, onPaid: () -> Unit, renew: Boolean = false) {
    val price = plan.price
    var method by rememberSaveable { mutableStateOf(PaymentMethod.Gopay) }
    var processing by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(processing) {
        if (processing) {
            delay(1500)
            onPaid()
        }
    }
    // Kunci tombol kembali selama "pembayaran" berjalan
    BackHandler(enabled = processing) {}

    Page(
        background = AppColors.Background,
        bottom = {
            AppButton(
                if (processing) "Memproses pembayaran" else "Bayar $price (Demo)",
                onClick = { processing = true },
                loading = processing,
                icon = AppIcons.Card,
            )
            Text(
                if (processing) "Jangan tutup aplikasi dulu."
                else "Tidak ada transaksi nyata. Status Plus hanya tersimpan di perangkat ini.",
                style = textStyle(12, color = AppColors.Muted),
            )
        },
    ) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SquareButton(AppIcons.Back, "Kembali", { if (!processing) onBack() })
            Spacer(Modifier.width(12.dp))
            Text(
                "Pembayaran",
                style = textStyle(28, FontWeight.ExtraBold),
                modifier = Modifier.weight(1f),
            )
            Pill("Demo", color = AppColors.Yellow, icon = AppIcons.Info)
        }
        Spacer(Modifier.height(22.dp))

        Row(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(24.dp), AppColors.Surface, shadow = 4.dp, shadowColor = AppColors.Purple)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SquareTile(size = 52.dp, color = AppColors.PurpleSoft) {
                Icon(AppIcons.Crown, null, Modifier.size(30.dp), tint = AppColors.Orange)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("ChordIn Plus", style = textStyle(17, FontWeight.Bold))
                Text(
                    "${if (renew) "Perpanjang" else "Langganan"} ${plan.label.lowercase()}",
                    style = textStyle(13, color = AppColors.Muted),
                )
            }
            Text(price, style = textStyle(18, FontWeight.ExtraBold))
        }
        Spacer(Modifier.height(14.dp))

        Column(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(24.dp), AppColors.Surface)
                .padding(18.dp),
        ) {
            Row {
                Text("Subtotal", style = textStyle(14, color = AppColors.Muted))
                Spacer(Modifier.weight(1f))
                Text(price, style = textStyle(14))
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(AppColors.Line))
            Spacer(Modifier.height(10.dp))
            Row {
                Text("Total", style = textStyle(16, FontWeight.Bold))
                Spacer(Modifier.weight(1f))
                Text(price, style = textStyle(18, FontWeight.ExtraBold, AppColors.Purple))
            }
        }
        Spacer(Modifier.height(26.dp))

        SectionTitle("Metode pembayaran")
        Spacer(Modifier.height(12.dp))
        PaymentMethod.entries.forEach { option ->
            MethodRow(option, selected = option == method) {
                if (!processing) method = option
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(20.dp), AppColors.Yellow)
                .padding(16.dp),
        ) {
            Icon(AppIcons.Info, null, Modifier.size(22.dp), tint = AppColors.OnAccent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Mode demo", style = textStyle(15, FontWeight.ExtraBold, AppColors.OnAccent))
                Spacer(Modifier.height(2.dp))
                Text(
                    "Metode dan harga di layar ini hanya contoh. Tidak ada uang yang dipotong dan tidak ada data pembayaran yang dikirim.",
                    style = textStyle(13, color = AppColors.OnAccent, lineHeight = 19),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        BodyText(
            "Setelah demo ini, status Plus bisa hilang jika data aplikasi dihapus atau aplikasi dipasang ulang.",
            Modifier.padding(horizontal = 2.dp),
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MethodRow(option: PaymentMethod, selected: Boolean, onClick: () -> Unit) {
    val accent = when (option) {
        PaymentMethod.Gopay -> AppColors.Mint
        PaymentMethod.Ovo -> AppColors.PurpleSoft
        PaymentMethod.Bank -> AppColors.Yellow
    }
    Row(
        Modifier.fillMaxWidth()
            .sticker(
                RoundedCornerShape(18.dp),
                if (selected) AppColors.PurpleSoft else AppColors.Surface,
                borderWidth = if (selected) 2.dp else 1.5.dp,
                borderColor = if (selected) AppColors.Purple else AppColors.Line,
                onClick = onClick,
            )
            .semantics {
                this.selected = selected
                role = Role.RadioButton
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).sticker(RoundedCornerShape(13.dp), accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(option.badge, style = textStyle(12, FontWeight.ExtraBold, AppColors.OnAccent), maxLines = 1)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(option.title, style = textStyle(15, FontWeight.Bold))
            Text(option.detail, style = textStyle(12, color = AppColors.Muted))
        }
        Box(
            Modifier.size(22.dp).sticker(
                CircleShape,
                if (selected) AppColors.Purple else AppColors.Surface,
                borderColor = if (selected) AppColors.Purple else AppColors.Muted,
                borderWidth = 2.dp,
            ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(Modifier.size(8.dp).sticker(CircleShape, AppColors.White, borderWidth = 0.dp))
            }
        }
    }
}
