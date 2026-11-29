package com.example.chordin.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.SquareTile

@Composable
fun HomeSkeleton() {
    @Composable
    fun Block(modifier: Modifier, radius: Int) {
        Box(modifier.clip(RoundedCornerShape(radius.dp)).background(AppColors.PurpleSoft))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Block(Modifier.size(90.dp, 14.dp), 7)
            Block(Modifier.fillMaxWidth(0.88f).height(30.dp), 10)
            Block(Modifier.fillMaxWidth(0.6f).height(30.dp), 10)
        }
        Block(Modifier.size(52.dp), 18)
    }
    Spacer(Modifier.height(22.dp))
    Block(Modifier.fillMaxWidth().height(96.dp), 24)
    Spacer(Modifier.height(22.dp))
    Block(Modifier.size(140.dp, 22.dp), 8)
    Spacer(Modifier.height(22.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(4) { Block(Modifier.weight(1f).height(104.dp), 20) }
    }
    Spacer(Modifier.height(22.dp))
    Block(Modifier.size(110.dp, 22.dp), 8)
    Spacer(Modifier.height(22.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { Block(Modifier.fillMaxWidth().height(68.dp), 20) }
    }
}

@Composable
fun HomeError(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 66.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(width = 145.dp, height = 120.dp)) {
            Box(Modifier.padding(top = 10.dp).size(109.dp).sticker(CircleShape, AppColors.Pink))
            SquareTile(Modifier.align(Alignment.TopEnd), size = 95.dp, shadow = 5.dp) {
                Icon(AppIcons.Note, null, Modifier.size(46.dp), tint = AppColors.Muted)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Daftar lagu gagal dimuat",
            style = textStyle(26, FontWeight.ExtraBold, lineHeight = 32),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Koneksi ke server terputus. Cek internetmu, lalu muat ulang.",
            style = textStyle(15, color = AppColors.Muted, lineHeight = 22),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        AppButton("Muat ulang", onRetry, Modifier.width(220.dp), icon = AppIcons.Replay)
    }
}
