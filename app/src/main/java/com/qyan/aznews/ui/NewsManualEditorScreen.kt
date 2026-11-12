package com.qyan.aznews.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

data class ManualNewsEditorUi(
    val date: String,
    val quote: String,
    val body: String,
    val hasManual: Boolean,
    val saving: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsManualEditorScreen(vm: HomeViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val editor = state.manualNewsEditor ?: return
    BackHandler { vm.closeManualNews() }
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        TopAppBar(
            title = { Text("手动要闻", color = Ink, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = { vm.closeManualNews() }) {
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
                "日期 ${editor.date}。每行一条，行首序号会自动去掉。保存后当天生成优先用手动内容。",
                color = Mute,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = editor.quote,
                onValueChange = vm::setManualNewsQuote,
                label = { Text("今日一句（可选）") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = false,
                minLines = 1,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = editor.body,
                onValueChange = vm::setManualNewsBody,
                label = { Text("要闻正文") },
                placeholder = { Text("示例：\n第一条要闻\n第二条要闻") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 12,
            )
            TextButton(onClick = { vm.reloadManualDraftFromCache() }) {
                Text("从今日接口缓存填入", color = Mute)
            }
            if (editor.hasManual) {
                TextButton(onClick = { vm.clearManualNews() }) {
                    Text("清除今天的手动要闻", color = Red)
                }
            }
            Spacer(Modifier.height(80.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Column(
                Modifier
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth(),
            ) {
                Button(
                    onClick = { vm.saveManualNews() },
                    enabled = !editor.saving,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(if (editor.saving) "正在保存…" else "保存手动要闻", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { vm.closeManualNews() },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("取消")
                }
            }
        }
    }
}
