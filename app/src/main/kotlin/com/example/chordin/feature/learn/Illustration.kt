package com.example.chordin.feature.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker

/** Ilustrasi lingkaran + kartu + lencana untuk halaman izin dan error. */
@Composable
fun Illustration(
    icon: ImageVector,
    card: Color,
    badge: ImageVector,
    modifier: Modifier = Modifier,
    circleColor: Color = AppColors.PurpleSoft,
    circleBorder: Color = AppColors.Purple,
    badgeColor: Color = AppColors.Pink,
    badgeTint: Color = AppColors.OnAccent,
    iconTint: Color = AppColors.OnAccent,
) {
    Box(modifier.size(width = 190.dp, height = 170.dp)) {
        Box(
            Modifier.offset(x = 10.dp).size(170.dp)
                .sticker(CircleShape, circleColor, borderColor = circleBorder),
        )
        Box(
            Modifier.offset(x = 46.dp, y = 20.dp).size(width = 109.dp, height = 140.dp)
                .sticker(RoundedCornerShape(30.dp), card, shadow = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(56.dp), tint = iconTint)
        }
        Box(
            Modifier.offset(x = 136.dp, y = 108.dp).size(51.dp).sticker(CircleShape, badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(badge, null, Modifier.size(26.dp), tint = badgeTint)
        }
    }
}
