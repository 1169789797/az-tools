package com.qyan.aznews.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

/** 小巧精致字号：顶栏标题 / 正文 / 辅助 / 标注 */
object AzType {
    val topTitle = 17.sp
    val section = 14.sp
    val body = 13.sp
    val caption = 12.sp
    val micro = 11.sp
    val homeBrand = 22.sp
}

/**
 * 统一顶栏：← + 当前页名称（不再写「工具箱」）。
 */
@Composable
fun AzTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Red,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(onClick = onBack)
                .padding(vertical = 8.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                title,
                color = Ink,
                fontSize = AzType.topTitle,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun AzPageHint(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        color = Mute,
        fontSize = AzType.caption,
        lineHeight = 17.sp,
        modifier = modifier.padding(bottom = 10.dp),
    )
}

/** 更小一号的 Switch，适合设置行。 */
@Composable
fun AzSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color = Red,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = Modifier.scale(0.78f),
        colors = SwitchDefaults.colors(
            checkedTrackColor = accent,
            checkedThumbColor = Color.White,
            checkedBorderColor = accent,
        ),
    )
}

@Composable
fun AzSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        color = Ink,
        fontSize = AzType.section,
        fontWeight = FontWeight.Medium,
        modifier = modifier,
    )
}
