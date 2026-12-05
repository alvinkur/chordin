package com.example.chordin.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.PickShape
import kotlinx.coroutines.delay

private const val SPLASH_MS = 1200L

@Composable
fun SplashScreen(onReady: () -> Unit) {
    // Sesi Firebase tersimpan di perangkat, jadi Home atau Login diputuskan tanpa jaringan.
    LaunchedEffect(Unit) {
        delay(SPLASH_MS)
        onReady()
    }

    Column(
        Modifier.fillMaxSize().background(AppColors.Purple).statusBarsPadding().navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(110.dp))
            Box(
                Modifier.size(218.dp).sticker(CircleShape, AppColors.Pink),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(width = 102.dp, height = 110.dp)
                        .sticker(PickShape, AppColors.Yellow, shadow = 5.dp, borderWidth = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Note, null, Modifier.size(44.dp), tint = AppColors.OnAccent)
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("ChordIn", style = textStyle(40, FontWeight.ExtraBold, AppColors.White, 46))
        }
    }
}
