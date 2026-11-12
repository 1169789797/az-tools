package com.qyan.aznews.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.section.NewsHistoryItem
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsHistoryScreen(items: List<NewsHistoryItem>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var opened by rememberSaveable { mutableStateOf(items.firstOrNull()?.date) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TopAppBar(
            title = { Text("要闻历史", color = Ink, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Ink)
                }
            },
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Paper),
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Text(
                "按日期存在这台手机上，近 90 天。点一天可以展开。",
                color = Mute,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("还没有存过要闻。生成一次图片后会出现在这里。", color = Ink, fontSize = 15.sp)
            }
            items.forEach { day ->
                val expanded = opened == day.date
                Surface(
                    onClick = { opened = if (expanded) null else day.date },
                    color = Card,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(1.dp, Line, RoundedCornerShape(14.dp)),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(day.label, color = Red, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            day.headline.ifBlank { "这一天没有正文" },
                            color = if (expanded) Mute else Ink,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            maxLines = if (expanded) 2 else 2,
                        )
                        if (expanded) {
                            Spacer(Modifier.height(10.dp))
                            day.items.forEachIndexed { index, item ->
                                Text(
                                    "${index + 1}、$item",
                                    color = Ink,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    modifier = Modifier.padding(bottom = 8.dp),
                                )
                            }
                            day.quote?.let { quote ->
                                Text("【今日一句】$quote", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
