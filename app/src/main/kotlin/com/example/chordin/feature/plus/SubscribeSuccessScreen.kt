package com.example.chordin.feature.plus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.data.model.Chord

@Composable
fun SubscribeSuccessScreen(continueLabel: String, onContinue: () -> Unit) {
    // Setelah berlangganan, tombol kembali diarahkan sama seperti tombol utama
    BackHandler(onBack = onContinue)

    Page(
        background = AppColors.Yellow,
        bottom = {
            AppButton(continueLabel, onContinue, kind = ButtonKind.Dark)
        },
    ) {
        Spacer(Modifier.height(56.dp))
        Box(Modifier.padding(start = 4.dp).size(88.dp).sticker(CircleShape, AppColors.Pink))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(6.dp))
            SquareTile(size = 140.dp, shadow = 6.dp) {
                Icon(AppIcons.Crown, null, Modifier.size(84.dp), tint = AppColors.Orange)
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "Kamu sekarang anggota Plus",
                style = textStyle(40, FontWeight.ExtraBold, AppColors.OnAccent, 42),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(30.dp))
            Text(
                "Fitur ulik sudah terbuka. Pilih \"Versi saya\" di sebuah lagu, lalu ketuk chord untuk mengubahnya.",
                style = textStyle(16, color = AppColors.OnAccent, lineHeight = 24),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        Spacer(Modifier.height(40.dp))
        Box(
            Modifier.align(Alignment.End).padding(end = 4.dp).size(79.dp)
                .sticker(RoundedCornerShape(24.dp), AppColors.Purple),
        )
    }
}
