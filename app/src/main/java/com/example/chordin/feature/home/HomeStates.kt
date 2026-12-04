package com.example.chordin.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle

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

/** Pemberitahuan saat katalog tidak bisa diambil dari server; data bawaan tetap tampil. */
@Composable
fun OfflineNotice(onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .sticker(RoundedCornerShape(16.dp), AppColors.RedSoft, borderColor = AppColors.Red, borderWidth = 1.dp)
            .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Tidak bisa terhubung ke server. Menampilkan katalog bawaan.",
            style = textStyle(13, FontWeight.Medium, lineHeight = 18),
            modifier = Modifier.weight(1f),
        )
        Text(
            "Muat ulang",
            style = textStyle(13, FontWeight.Bold, AppColors.Purple),
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onRetry)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 8.dp),
        )
    }
}
