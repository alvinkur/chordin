package com.example.chordin.feature.learn

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.data.model.Chord

@Composable
fun TrackerErrorScreen(onBack: () -> Unit, onLibrary: () -> Unit, onHome: () -> Unit) {
    Page(
        bottom = {
            AppButton("Buka Chord Library", onLibrary)
            AppButton("Kembali ke Home", onHome, kind = ButtonKind.Secondary)
        },
    ) {
        Spacer(Modifier.height(8.dp))
        SquareButton(AppIcons.Back, "Kembali", onBack)
        Spacer(Modifier.height(26.dp))
        Illustration(
            icon = AppIcons.Grid,
            card = AppColors.Surface,
            badge = AppIcons.Close,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            circleColor = AppColors.RedSoft,
            circleBorder = AppColors.Red,
            badgeColor = AppColors.Red,
            badgeTint = AppColors.White,
            iconTint = AppColors.Muted,
        )
        Spacer(Modifier.height(30.dp))
        Text("Pelacak tangan\ngagal dimuat", style = textStyle(31, FontWeight.ExtraBold, lineHeight = 35))
        Spacer(Modifier.height(20.dp))
        BodyText(
            "File pelacak tangan tidak ditemukan di aplikasi ini. Perbarui atau pasang ulang ChordIn, lalu buka lagi.",
        )
        Spacer(Modifier.height(18.dp))
        Column(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(20.dp), AppColors.Surface)
                .padding(17.dp),
        ) {
            Text("Masih bisa dipakai", style = textStyle(14, FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Text(
                "Chord Library dan diagram chord tetap terbuka tanpa kamera.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 20),
            )
        }
    }
}
