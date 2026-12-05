package com.example.chordin.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.AppIcons
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle
import com.example.chordin.core.ui.AppButton
import com.example.chordin.core.ui.PickLogo
import com.example.chordin.core.ui.SquareTile
import com.example.chordin.data.repository.Account
import com.example.chordin.data.repository.AuthRepository

@Composable
fun AuthScreen(onSuccess: (Account) -> Unit) {
    var register by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    // Password sengaja tidak ikut disimpan di saved instance state
    var password by remember { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun switchMode(toRegister: Boolean) {
        if (loading) return
        register = toRegister
        error = null
    }

    fun submit() {
        val mail = email.trim()
        val fullName = name.trim()
        error = when {
            register && fullName.isEmpty() -> "Isi nama dulu."
            !mail.contains('@') -> "Isi email yang benar."
            register && password.length < 8 -> "Password minimal 8 karakter."
            password.isEmpty() -> "Isi password dulu."
            else -> null
        }
        if (error != null) return

        loading = true
        val onError: (String) -> Unit = {
            loading = false
            error = it
        }
        if (register) AuthRepository.register(fullName, mail, password, onSuccess, onError)
        else AuthRepository.login(mail, password, onSuccess, onError)
    }

    Column(
        Modifier.fillMaxSize().background(AppColors.Background)
            .statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 24.dp),
    ) {
        Hero(register = register, compact = register || error != null)
        Column(Modifier.padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(28.dp))
            ModeSwitch(register, ::switchMode)
            Spacer(Modifier.height(20.dp))
            error?.let {
                ErrorBox(it)
                Spacer(Modifier.height(20.dp))
            }
            if (register) {
                AppTextField("Nama", name, { name = it }, "Nama lengkap")
                Spacer(Modifier.height(12.dp))
            }
            AppTextField("Email", email, { email = it }, "nama@contoh.id", KeyboardType.Email)
            Spacer(Modifier.height(12.dp))
            AppTextField(
                "Password", password, { password = it }, "Minimal 8 karakter",
                KeyboardType.Password, isPassword = true,
            )
            if (register) {
                Spacer(Modifier.height(6.dp))
                Text("Minimal 8 karakter.", style = textStyle(12, color = AppColors.Muted))
            }
            Spacer(Modifier.height(20.dp))
            AppButton(
                when {
                    loading -> "Memproses"
                    register -> "Buat akun"
                    else -> "Masuk"
                },
                onClick = { submit() },
                loading = loading,
            )
            Spacer(Modifier.height(22.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (register) "Sudah punya akun? " else "Belum punya akun? ",
                    style = textStyle(14, color = AppColors.Muted),
                )
                Text(
                    if (register) "Masuk" else "Daftar dulu",
                    style = textStyle(14, FontWeight.Bold, AppColors.Purple),
                    modifier = Modifier
                        .clickable(role = Role.Button) { switchMode(!register) }
                        .minimumInteractiveComponentSize(),
                )
            }
        }
    }
}

@Composable
private fun Hero(register: Boolean, compact: Boolean) {
    val textColor = if (register) AppColors.OnAccent else AppColors.White
    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth()
            .height(if (compact) 187.dp else 298.dp)
            .sticker(
                RoundedCornerShape(32.dp),
                if (register) AppColors.Pink else AppColors.Purple,
                shadow = 5.dp,
            ),
    ) {
        if (!compact) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 21.dp, end = 21.dp)
                    .size(127.dp).sticker(CircleShape, AppColors.Pink),
            )
        }
        SquareTile(
            Modifier.align(Alignment.TopEnd)
                .padding(top = if (compact) 23.dp else 105.dp, end = if (compact) 22.dp else 44.dp),
            size = if (compact) 71.dp else 85.dp,
            color = AppColors.Yellow,
            shadow = 4.dp,
        ) {
            Text(
                if (register) "G" else "Am",
                style = textStyle(
                    if (compact) 30 else 40, FontWeight.ExtraBold,
                    AppColors.OnAccent, 46,
                ),
            )
        }
        Row(Modifier.padding(start = 26.dp, top = 26.dp), verticalAlignment = Alignment.CenterVertically) {
            PickLogo()
            Spacer(Modifier.width(12.dp))
            Text("ChordIn", style = textStyle(24, FontWeight.ExtraBold, textColor, 30))
        }
        Text(
            if (register) "Bikin akun,\nlangsung genjreng." else "Kamera HP-mu,\nguru gitarmu.",
            style = textStyle(
                if (compact) 30 else 38,
                FontWeight.ExtraBold,
                textColor,
                if (compact) 33 else 41,
            ),
            modifier = Modifier.align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 28.dp, end = 12.dp),
        )
    }
}

@Composable
private fun ModeSwitch(register: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp)
            .sticker(RoundedCornerShape(16.dp), AppColors.Surface)
            .padding(5.dp),
    ) {
        listOf(false to "Masuk", true to "Daftar").forEach { (value, label) ->
            val selected = register == value
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) AppColors.Night else AppColors.Surface)
                    .selectable(selected = selected, role = Role.Tab) { onChange(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = textStyle(
                        14,
                        if (selected) FontWeight.Bold else FontWeight.Medium,
                        if (selected) AppColors.White else AppColors.Muted,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ErrorBox(message: String) {
    Row(
        Modifier.fillMaxWidth()
            .sticker(RoundedCornerShape(16.dp), AppColors.RedSoft, borderColor = AppColors.Red)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Close, null, Modifier.size(20.dp), tint = AppColors.Red)
        Spacer(Modifier.width(12.dp))
        Text(message, style = textStyle(14, FontWeight.Medium, lineHeight = 18))
    }
}

@Composable
private fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboard: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    Text(label, style = textStyle(12, FontWeight.SemiBold))
    Spacer(Modifier.height(5.dp))
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle(16),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation()
        else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(52.dp)
                    .sticker(
                        RoundedCornerShape(16.dp),
                        AppColors.Surface,
                        shadow = if (focused) 3.dp else 0.dp,
                        shadowColor = AppColors.Purple,
                        borderColor = if (focused) AppColors.Ink else AppColors.Line,
                    )
                    .padding(start = 17.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, style = textStyle(16, color = AppColors.Muted))
                    inner()
                }
                if (isPassword) {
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
            }
        },
    )
}
