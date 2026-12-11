package com.example.chordin.feature.plus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.data.model.MAX_ARRANGEMENTS_PER_SONG
import com.example.chordin.data.model.PlusPlan
import com.example.chordin.data.model.formatRupiah

/** Tiga benefit ChordIn Plus; dipakai halaman berlangganan dan halaman status Plus. */
@Composable
internal fun PlusBenefits(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Benefit(AppIcons.Frets, "Ubah chord di lirik", "Ganti, tambah, atau hapus chord di lagu yang punya lirik. Ketuk, pilih, selesai.")
        Benefit(AppIcons.Note, "Geser nada dan capo", "Sesuaikan dengan suaramu, lalu catat fret capo-nya.")
        Benefit(AppIcons.Library, "Tersimpan di akunmu", "Sampai $MAX_ARRANGEMENTS_PER_SONG ulikan per lagu. Lagu aslinya tetap utuh.")
    }
}

@Composable
internal fun Benefit(icon: ImageVector, title: String, text: String) {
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
internal fun PlanCard(plan: PlusPlan, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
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
