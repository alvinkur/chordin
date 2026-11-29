package com.example.chordin.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chordin.R

object AppColors {
    val Background = Color(0xFFF7F6FB)
    val Ink = Color(0xFF1A1830)
    val Night = Color(0xFF17132A)
    val Muted = Color(0xFF75718A)
    val Purple = Color(0xFF6A47F0)
    val PurpleSoft = Color(0xFFEEE9FF)
    val Yellow = Color(0xFFFFD84D)
    val Orange = Color(0xFFF5A623)
    val Pink = Color(0xFFFF6FB5)
    val Blue = Color(0xFF4CB8FF)
    val Mint = Color(0xFFDDF7E7)
    val Green = Color(0xFF3DDC97)
    val GreenText = Color(0xFF16A34A)
    val Red = Color(0xFFEF4444)
    val RedSoft = Color(0xFFFFE3E5)
    val Line = Color(0xFFDAD8E5)
    val Fret = Color(0xFFB9B7C6)
    val Wood = Color(0xFF52382E)
    val Cream = Color(0xFFF1E8D4)
    val White = Color(0xFFFFFFFF)
}

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

fun textStyle(
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = AppColors.Ink,
    lineHeight: Int = size + 5,
) = TextStyle(
    fontFamily = Inter,
    fontSize = size.sp,
    fontWeight = weight,
    color = color,
    lineHeight = lineHeight.sp,
)

/** Gaya kartu di desain: bayangan solid (tanpa blur), isi warna, dan garis tepi. */
fun Modifier.sticker(
    shape: Shape,
    color: Color,
    shadow: Dp = 0.dp,
    shadowColor: Color = AppColors.Ink,
    borderColor: Color = AppColors.Ink,
    borderWidth: Dp = 1.5.dp,
    onClick: (() -> Unit)? = null,
): Modifier = this
    .drawBehind {
        if (shadow > 0.dp) {
            val outline = shape.createOutline(size, layoutDirection, this)
            translate(shadow.toPx(), shadow.toPx()) {
                drawOutline(outline, shadowColor)
            }
        }
    }
    .clip(shape)
    .background(color)
    .border(borderWidth, borderColor, shape)
    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AppColors.Purple,
            background = AppColors.Background,
            surface = AppColors.White,
            onBackground = AppColors.Ink,
            onSurface = AppColors.Ink,
        ),
        content = content,
    )
}
