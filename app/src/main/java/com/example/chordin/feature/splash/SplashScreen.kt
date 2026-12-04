package com.example.chordin.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.PickShape
import com.example.chordin.data.DemoConfig
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onReady: () -> Unit) {
    var failed by rememberSaveable { mutableStateOf(false) }
    var attempt by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        delay(1200)
        // TODO: cek server sungguhan. Di mode demo, "Coba lagi" selalu berhasil.
        if (DemoConfig.SERVER_REACHABLE || attempt > 0) onReady() else failed = true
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
        if (failed) {
            Column(
                Modifier.padding(16.dp).fillMaxWidth()
                    .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 5.dp)
                    .padding(20.dp),
            ) {
                Text("Server belum kejangkau", style = textStyle(22, FontWeight.ExtraBold))
                Spacer(Modifier.height(8.dp))
                BodyText("Cek WiFi atau data seluler, lalu coba lagi. Kamu tetap masuk, tidak perlu login ulang.")
                Spacer(Modifier.height(16.dp))
                AppButton("Coba lagi", icon = AppIcons.Replay, onClick = {
                    failed = false
                    attempt++
                })
            }
        }
    }
}
