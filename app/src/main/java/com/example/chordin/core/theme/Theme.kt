package com.example.chordin.core.theme

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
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

/** Warna yang berubah antara tema terang dan gelap. */
@Immutable
data class AppPalette(
    val background: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val purpleSoft: Color,
    val redSoft: Color,
    val mint: Color,
)

val LightPalette = AppPalette(
    background = Color(0xFFF7F6FB),
    surface = Color(0xFFFFFFFF),
    ink = Color(0xFF1A1830),
    muted = Color(0xFF75718A),
    line = Color(0xFFDAD8E5),
    purpleSoft = Color(0xFFEEE9FF),
    redSoft = Color(0xFFFFE3E5),
    mint = Color(0xFFDDF7E7),
)

val DarkPalette = AppPalette(
    background = Color(0xFF131022),
    surface = Color(0xFF211C38),
    ink = Color(0xFFF4F1FF),
    muted = Color(0xFFA9A4C2),
    line = Color(0xFF3B3557),
    purpleSoft = Color(0xFF2C2450),
    redSoft = Color(0xFF3A2028),
    mint = Color(0xFF1C3A2C),
)

val LocalAppPalette = staticCompositionLocalOf { LightPalette }

/**
 * Warna aplikasi. Warna aksen tetap sama di kedua tema; warna permukaan,
 * teks, dan garis mengikuti [LocalAppPalette].
 */
object AppColors {
    val Background: Color
        @Composable get() = LocalAppPalette.current.background
    val Surface: Color
        @Composable get() = LocalAppPalette.current.surface
    val Ink: Color
        @Composable get() = LocalAppPalette.current.ink
    val Muted: Color
        @Composable get() = LocalAppPalette.current.muted
    val Line: Color
        @Composable get() = LocalAppPalette.current.line
    val PurpleSoft: Color
        @Composable get() = LocalAppPalette.current.purpleSoft
    val RedSoft: Color
        @Composable get() = LocalAppPalette.current.redSoft
    val Mint: Color
        @Composable get() = LocalAppPalette.current.mint

    val Purple = Color(0xFF6A47F0)
    val Yellow = Color(0xFFFFD84D)
    val Orange = Color(0xFFF5A623)
    val Pink = Color(0xFFFF6FB5)
    val Blue = Color(0xFF4CB8FF)
    val Green = Color(0xFF3DDC97)
    val GreenText = Color(0xFF16A34A)
    val Red = Color(0xFFEF4444)
    /** Warna tiap jari di diagram chord dan overlay kamera; rona sengaja berjauhan. */
    val FingerIndex = Color(0xFF2F80ED)
    val FingerMiddle = Color(0xFF27AE60)
    val FingerRing = Color(0xFFF2994A)
    val FingerPinky = Color(0xFFEB5757)
    val Fret = Color(0xFFB9B7C6)
    val Wood = Color(0xFF52382E)
    val Cream = Color(0xFFF1E8D4)
    val Night = Color(0xFF17132A)
    /** Teks/ikon di atas warna aksen terang (kuning, pink, mint, krem). */
    val OnAccent = Color(0xFF1A1830)
    /** Bayangan solid kartu; sengaja tetap gelap di kedua tema. */
    val Shadow = Color(0xFF1A1830)
    /** Putih murni untuk teks/ikon di atas ungu, merah, atau kamera. */
    val White = Color(0xFFFFFFFF)
}

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

@Composable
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
    // Inter fitur cv08: "I" kapital berkait, supaya "ChordIn" tidak terbaca "Chordln"
    fontFeatureSettings = "cv08",
)

/** Gaya kartu di desain: bayangan solid (tanpa blur), isi warna, dan garis tepi. */
@Composable
fun Modifier.sticker(
    shape: Shape,
    color: Color,
    shadow: Dp = 0.dp,
    shadowColor: Color = AppColors.Shadow,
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
    .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) {
                darkColorScheme(
                    primary = AppColors.Purple,
                    background = palette.background,
                    surface = palette.surface,
                    onBackground = palette.ink,
                    onSurface = palette.ink,
                )
            } else {
                lightColorScheme(
                    primary = AppColors.Purple,
                    background = palette.background,
                    surface = palette.surface,
                    onBackground = palette.ink,
                    onSurface = palette.ink,
                )
            },
            content = content,
        )
    }
}
