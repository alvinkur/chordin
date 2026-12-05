package com.example.chordin.feature.learn.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.BodyText
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.core.ui.NumberedStep
import com.example.chordin.core.ui.Page
import com.example.chordin.core.ui.SquareButton
import com.example.chordin.feature.learn.Illustration

fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

@Composable
fun CameraPermissionScreen(onBack: () -> Unit, onGranted: () -> Unit) {
    val context = LocalContext.current
    var denied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) onGranted() else denied = true
    }
    // Cek lagi saat user kembali dari Pengaturan
    val focused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) {
        if (focused && denied && context.hasCameraPermission()) onGranted()
    }

    Page(
        bottom = {
            if (denied) {
                AppButton("Buka pengaturan", onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                })
                AppButton(
                    "Coba lagi",
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    kind = ButtonKind.Secondary,
                )
            } else {
                AppButton(
                    "Izinkan kamera",
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    icon = AppIcons.Camera,
                )
                Text(
                    "Nanti dulu",
                    style = textStyle(15, FontWeight.Bold, AppColors.Muted),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBack)
                        .padding(vertical = 14.dp),
                )
            }
        },
    ) {
        Spacer(Modifier.height(8.dp))
        SquareButton(AppIcons.Back, "Kembali", onBack)
        Spacer(Modifier.height(26.dp))
        Illustration(
            icon = AppIcons.Camera,
            card = if (denied) AppColors.Surface else AppColors.Yellow,
            badge = if (denied) AppIcons.Close else AppIcons.Check,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            iconTint = if (denied) AppColors.Ink else AppColors.OnAccent,
        )
        Spacer(Modifier.height(30.dp))
        Text(
            if (denied) "Kamera masih terkunci" else "Izinkan kamera dulu",
            style = textStyle(31, FontWeight.ExtraBold, lineHeight = 37),
        )
        Spacer(Modifier.height(20.dp))
        BodyText(
            if (denied) {
                "Tanpa kamera, ChordIn tidak bisa menilai posisi jarimu. Aktifkan lewat pengaturan aplikasi."
            } else {
                "ChordIn melihat posisi jarimu lewat kamera depan, langsung di HP."
            },
        )
        Spacer(Modifier.height(20.dp))
        if (denied) {
            Column(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(20.dp), AppColors.Surface)
                    .padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NumberedStep(1, "Buka Pengaturan")
                NumberedStep(2, "Pilih Izin")
                NumberedStep(3, "Ubah Kamera jadi Izinkan")
            }
        } else {
            Row(
                Modifier.fillMaxWidth()
                    .sticker(RoundedCornerShape(20.dp), AppColors.Mint)
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Lock, null, Modifier.size(22.dp), tint = AppColors.GreenText)
                Spacer(Modifier.width(14.dp))
                Text(
                    "Gambar kamera tidak disimpan dan tidak dikirim ke mana pun.",
                    style = textStyle(14, lineHeight = 20),
                )
            }
        }
    }
}
