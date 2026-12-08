package com.qyan.aznews.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.toolbox.Toolbox
import com.qyan.aznews.ui.components.AzType
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.AzThumbShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

@Composable
fun ToolboxScreen(adminMode: Boolean, onOpen: (String) -> Unit) {
    val tools = Toolbox.visibleTools(adminMode)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        Text("阿Z工具", color = Ink, fontSize = AzType.homeBrand, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            if (adminMode) "管理员模式：已显示全部工具。" else "常用的小工具放在一起，后面还可以继续加。",
            color = Mute,
            fontSize = AzType.body,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(20.dp))
        tools.forEach { tool ->
            Surface(
                color = Card,
                shape = AzCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, AzCardShape)
                    .clip(AzCardShape)
                    .clickable { onOpen(tool.id) },
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(tool.iconRes),
                        contentDescription = tool.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(AzThumbShape),
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text(tool.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(tool.summary, color = Mute, fontSize = AzType.caption, lineHeight = 17.sp)
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Mute,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { onOpen("about") },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("关于我们", color = Red, fontSize = AzType.section)
        }
        Spacer(Modifier.height(20.dp))
    }
}
