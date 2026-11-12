package com.qyan.aznews.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.commune.CommuneChapters
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

@Composable
fun CommuneScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var opened by rememberSaveable { mutableIntStateOf(-1) }
    val lastRead = prefs.getInt(KEY_LAST, -1)
    if (opened < 0) {
        ChapterList(
            lastRead = lastRead,
            onBack = onBack,
            onOpen = { index ->
                prefs.edit().putInt(KEY_LAST, index).apply()
                opened = index
            },
        )
    } else {
        ChapterReader(
            index = opened,
            onBack = { opened = -1 },
            onOpen = { index ->
                prefs.edit().putInt(KEY_LAST, index).apply()
                opened = index
            },
        )
    }
}

@Composable
private fun ChapterList(lastRead: Int, onBack: () -> Unit, onOpen: (Int) -> Unit) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回工具箱", tint = Red, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("工具箱", color = Red, fontSize = 14.sp)
        }
        Text("共产主义, 共同富裕", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "从零开始，按下面的顺序读。先把词讲明白，每一篇末尾留原句。",
            color = Mute,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(18.dp))
        CommuneChapters.all.forEachIndexed { index, chapter ->
            Surface(
                color = Card,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .clickable { onOpen(index) },
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "%02d".format(index + 1),
                        color = Red,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(chapter.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        if (index == lastRead) {
                            Spacer(Modifier.height(2.dp))
                            Text("上次读到这里", color = Mute, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Text(
            "原句按公开出版物的通行译文摘录，方便对照，不是全文。",
            color = Mute,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp),
        )
    }
}

@Composable
private fun ChapterReader(index: Int, onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val chapter = CommuneChapters.all[index]
    val total = CommuneChapters.all.size
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回目录", tint = Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("目录", color = Red, fontSize = 14.sp)
            }
            Text("第 ${index + 1} 篇  ·  共 $total 篇", color = Mute, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text(chapter.title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            chapter.paragraphs.forEach { paragraph ->
                Text(paragraph, color = Ink, fontSize = 16.sp, lineHeight = 26.sp)
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text("原句", color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            chapter.quotes.forEach { quote ->
                QuoteCard(quote.text, quote.source)
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(12.dp))
        }
        ReaderBar(index = index, total = total, onOpen = onOpen)
    }
}

@Composable
private fun QuoteCard(text: String, source: String) {
    Surface(
        color = Card,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Line, RoundedCornerShape(14.dp)),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(Red),
            )
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("「$text」", color = Ink, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text(source, color = Mute, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ReaderBar(index: Int, total: Int, onOpen: (Int) -> Unit) {
    Surface(color = Paper) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { onOpen(index - 1) },
                enabled = index > 0,
                modifier = Modifier.weight(1f),
            ) { Text("上一篇") }
            Button(
                onClick = { onOpen(index + 1) },
                enabled = index < total - 1,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Red),
            ) { Text("下一篇") }
        }
    }
}

private const val KEY_LAST = "commune_last"
