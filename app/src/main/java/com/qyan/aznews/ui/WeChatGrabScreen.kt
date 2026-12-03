package com.qyan.aznews.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.AzThumbShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red
import com.qyan.aznews.wechat.WeChatImageGrabber

@Composable
fun WeChatGrabScreen(onBack: () -> Unit) {
    val vm: WeChatGrabViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    var urlText by rememberSaveable { mutableStateOf("") }
    val busy = state.running || state.saving
    val selectedCount = state.previewItems.count { it.selected }
    val hasPreview = state.previewItems.isNotEmpty()
    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            Modifier
                .then(if (hasPreview) Modifier else Modifier.verticalScroll(rememberScrollState())),
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回工具箱", tint = Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("工具箱", color = Red, fontSize = 14.sp)
            }
            Text("公众号拉图", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                buildString {
                    append("粘贴文章链接 → 抓取预览 → 勾选后保存。相册路径：Pictures/")
                    append(state.saveAlbumPath ?: WeChatImageGrabber.albumSubPathForToday())
                    append("（按当天日期分文件夹）。")
                },
                color = Mute,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = urlText,
                onValueChange = { urlText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (hasPreview) 88.dp else 120.dp),
                enabled = !busy,
                placeholder = { Text("每行一个链接\nhttps://mp.weixin.qq.com/s/…", color = Mute, fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Red,
                    unfocusedBorderColor = Line,
                    focusedContainerColor = Card,
                    unfocusedContainerColor = Card,
                ),
                shape = AzCardShape,
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { vm.fetchPreview(urlText) },
                    enabled = !busy && urlText.trim().isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                ) {
                    if (state.running) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = Paper, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("抓取中…")
                    } else {
                        Text(if (hasPreview) "重新抓取" else "抓取预览")
                    }
                }
                OutlinedButton(
                    onClick = { vm.cancel() },
                    enabled = busy,
                    modifier = Modifier.weight(0.6f),
                ) {
                    Text("取消")
                }
            }
            if (!hasPreview && state.logs.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                LogBlock(state.logs, busy) { vm.clearLogs() }
            }
            if (!hasPreview) Spacer(Modifier.height(20.dp))
        }

        if (hasPreview) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "预览（已选 $selectedCount / ${state.previewItems.size}）",
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Row {
                    TextButton(onClick = { vm.setAllSelected(true) }, enabled = !busy) {
                        Text("全选", color = Red, fontSize = 13.sp)
                    }
                    TextButton(onClick = { vm.setAllSelected(false) }, enabled = !busy) {
                        Text("全不选", color = Mute, fontSize = 13.sp)
                    }
                    TextButton(onClick = { vm.clearPreview() }, enabled = !busy) {
                        Text("清空", color = Mute, fontSize = 13.sp)
                    }
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.previewItems, key = { it.item.id }) { row ->
                    PreviewGridItem(
                        row = row,
                        enabled = !busy,
                        onToggle = { vm.toggleSelect(row.item.id) },
                    )
                }
            }
            Button(
                onClick = { vm.saveSelected() },
                enabled = !busy && selectedCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Red),
            ) {
                if (state.saving) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Paper, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (state.saving) "保存中…" else "保存选中（$selectedCount）",
                    fontSize = 16.sp,
                )
            }
            if (state.logs.isNotEmpty()) {
                LogBlock(state.logs.takeLast(12), busy) { vm.clearLogs() }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PreviewGridItem(
    row: WeChatPreviewUiItem,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (row.selected) Red else Line, AzCardShape)
            .clip(AzCardShape)
            .clickable(enabled = enabled) { onToggle() },
    ) {
        Column(Modifier.padding(6.dp)) {
            BoxWithCheckbox(row.selected, enabled, onToggle)
            WeChatThumb(
                bytes = row.item.bytes,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(AzThumbShape),
            )
            Text(
                row.item.fileName,
                color = Mute,
                fontSize = 9.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun BoxWithCheckbox(
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            enabled = enabled,
            modifier = Modifier.size(32.dp),
            colors = CheckboxDefaults.colors(checkedColor = Red),
        )
    }
}

@Composable
private fun WeChatThumb(bytes: ByteArray, modifier: Modifier = Modifier) {
    val bitmap = remember(bytes) {
        runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(Line),
        )
    } else {
        Column(
            modifier
                .background(Line),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("GIF", color = Mute, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LogBlock(logs: List<String>, busy: Boolean, onClear: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("日志", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        TextButton(onClick = onClear, enabled = !busy) {
            Text("清空", color = Mute, fontSize = 13.sp)
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape)
            .background(Card, AzCardShape)
            .padding(10.dp),
    ) {
        logs.forEach { line ->
            Text(line, color = Ink, fontSize = 11.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(3.dp))
        }
    }
}