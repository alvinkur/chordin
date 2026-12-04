package com.example.chordin.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton

private const val CHORDS_DB_LICENSE = """MIT License

Copyright (c) 2016 David Rubert

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."""

/** Atribusi sumber data chord. Lisensi MIT mewajibkan teks ini ikut disertakan. */
@Composable
fun LicenseDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth()
                .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 5.dp)
                .padding(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).sticker(RoundedCornerShape(16.dp), AppColors.PurpleSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Info, null, Modifier.size(24.dp), tint = AppColors.Purple)
                }
                Spacer(Modifier.width(14.dp))
                Text("Lisensi data chord", style = textStyle(22, FontWeight.ExtraBold, lineHeight = 28))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Sebagian bentuk chord memakai data dari proyek sumber terbuka chords-db " +
                    "(github.com/tombatossals/chords-db).",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 19),
            )
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    .sticker(RoundedCornerShape(16.dp), AppColors.Background, borderColor = AppColors.Line, borderWidth = 1.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                Text(CHORDS_DB_LICENSE, style = textStyle(12, color = AppColors.Muted, lineHeight = 17))
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppButton("Tutup", onDismiss, Modifier.weight(1f), textSize = 16)
            }
        }
    }
}
