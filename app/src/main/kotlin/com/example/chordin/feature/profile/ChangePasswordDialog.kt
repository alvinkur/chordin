package com.example.chordin.feature.profile

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.ButtonKind
import com.example.chordin.data.repository.AuthRepository

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val canClose = !loading

    fun submit() {
        if (loading) return
        error = when {
            current.isEmpty() -> "Isi password sekarang."
            newPassword.length < 8 -> "Password baru minimal 8 karakter."
            newPassword == current -> "Password baru harus berbeda dari yang sekarang."
            confirmation != newPassword -> "Konfirmasi password belum sama."
            else -> null
        }
        if (error != null) return

        loading = true
        AuthRepository.changePassword(
            currentPassword = current,
            newPassword = newPassword,
            onSuccess = {
                loading = false
                Toast.makeText(context, "Password berhasil diubah.", Toast.LENGTH_SHORT).show()
                onDismiss()
            },
            onError = { message ->
                loading = false
                error = message
            },
        )
    }

    Dialog(onDismissRequest = { if (canClose) onDismiss() }) {
        Column(
            Modifier.fillMaxWidth().imePadding()
                .sticker(RoundedCornerShape(28.dp), AppColors.Surface, shadow = 5.dp)
                .padding(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).sticker(RoundedCornerShape(16.dp), AppColors.PurpleSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.Lock, null, Modifier.size(24.dp), tint = AppColors.Purple)
                }
                Spacer(Modifier.width(14.dp))
                Text("Ubah password", style = textStyle(24, FontWeight.ExtraBold, lineHeight = 30))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Masukkan password sekarang untuk memastikan ini kamu.",
                style = textStyle(14, color = AppColors.Muted, lineHeight = 19),
            )
            Spacer(Modifier.height(18.dp))

            if (error != null) {
                Box(
                    Modifier.fillMaxWidth()
                        .sticker(
                            RoundedCornerShape(14.dp), AppColors.RedSoft,
                            borderColor = AppColors.Red, borderWidth = 1.dp,
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(error!!, style = textStyle(13, color = AppColors.Red, lineHeight = 18))
                }
                Spacer(Modifier.height(12.dp))
            }

            Column(
                Modifier.height(252.dp).verticalScroll(rememberScrollState()),
            ) {
                PasswordField("Password sekarang", current, !loading) { current = it }
                Spacer(Modifier.height(12.dp))
                PasswordField("Password baru", newPassword, !loading) { newPassword = it }
                Spacer(Modifier.height(12.dp))
                PasswordField("Ulangi password baru", confirmation, !loading) { confirmation = it }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppButton(
                    "Batal", onDismiss, Modifier.weight(1f), ButtonKind.Secondary,
                    enabled = canClose, textSize = 16,
                )
                AppButton(
                    if (loading) "Menyimpan" else "Simpan",
                    onClick = { submit() },
                    modifier = Modifier.weight(1f),
                    loading = loading,
                    textSize = 16,
                )
            }
        }
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    Text(label, style = textStyle(12, FontWeight.SemiBold))
    Spacer(Modifier.height(5.dp))
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = textStyle(16),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) VisualTransformation.None
        else PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(52.dp)
                    .sticker(
                        RoundedCornerShape(16.dp), AppColors.Surface,
                        shadow = if (focused) 3.dp else 0.dp,
                        shadowColor = AppColors.Purple,
                        borderColor = if (focused) AppColors.Ink else AppColors.Line,
                    )
                    .padding(start = 17.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text("Ketik di sini", style = textStyle(16, color = AppColors.Muted))
                    inner()
                }
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .clickable(role = Role.Button) { visible = !visible },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        AppIcons.Eye,
                        if (visible) "Sembunyikan password" else "Lihat password",
                        Modifier.size(22.dp),
                        tint = if (visible) AppColors.Purple else AppColors.Muted,
                    )
                }
            }
        },
    )
}
