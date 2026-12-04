package com.example.chordin.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chordin.core.theme.AppColors
import com.example.chordin.core.theme.sticker
import com.example.chordin.core.theme.textStyle

enum class ButtonKind { Primary, Secondary, Dark, Danger }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    textSize: Int = 18,
) {
    val fill = when {
        !enabled -> AppColors.PurpleSoft
        loading -> Color(0xFF7F62F2)
        kind == ButtonKind.Primary -> AppColors.Purple
        kind == ButtonKind.Dark -> AppColors.Night
        kind == ButtonKind.Danger -> AppColors.Red
        else -> AppColors.Surface
    }
    val content = when {
        !enabled -> AppColors.Muted
        kind == ButtonKind.Secondary -> AppColors.Ink
        else -> AppColors.White
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .sticker(
                RoundedCornerShape(20.dp),
                fill,
                shadow = if (enabled) 4.dp else 0.dp,
                shadowColor = if (kind == ButtonKind.Dark) AppColors.Purple else AppColors.Shadow,
                borderColor = if (enabled) AppColors.Ink else AppColors.Line,
                onClick = if (enabled && !loading) onClick else null,
            )
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = AppColors.White, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
        }
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp), tint = content)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = textStyle(textSize, FontWeight.Bold, content), maxLines = 1)
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailingIcon, null, Modifier.size(20.dp), tint = content)
        }
    }
}

@Composable
fun SquareButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.size(44.dp).sticker(RoundedCornerShape(14.dp), AppColors.Surface, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, Modifier.size(22.dp), tint = AppColors.Ink)
    }
}
