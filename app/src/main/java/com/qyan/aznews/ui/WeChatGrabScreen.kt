package com.qyan.aznews.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.qyan.aznews.ui.components.AzPageHint
import com.qyan.aznews.ui.components.AzTopBar
import com.qyan.aznews.ui.components.AzType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red
import com.qyan.aznews.wechat.WeChatImageGrabber
import java.io.File

@Composable
fun WeChatGrabScreen(onBack: () -> Unit) {
    val vm: WeChatGrabViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var urlText by rememberSaveable { mutableStateOf("") }
    var logsExpanded by rememberSaveable { mutableStateOf(false) }
    val busy = state.running || state.saving
    val selectedCount = state.previewItems.count { it.selected }
    val totalCount = state.previewItems.size
    val hasPreview = totalCount > 0
    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            AzTopBar(title = "公众号拉图", onBack = onBack)
            AzPageHint("粘贴链接 → 获取预览 → 点图勾选 → 保存到相册")

            OutlinedTextField(
                value = urlText,
                onValueChange = { urlText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp, max = 108.dp),
                enabled = !busy,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = AzType.body, color = Ink),
                placeholder = {
                    Text(
                        "粘贴公众号链接或微信分享全文",
                        color = Mute,
                        fontSize = AzType.body,
                    )
                },
                trailingIcon = {
                    if (urlText.isNotEmpty()) {
                        IconButton(
                            onClick = { urlText = "" },
                            enabled = !busy,
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "清空",
                                tint = Mute,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Red,
                    unfocusedBorderColor = Line,
                    focusedContainerColor = Card,
                    unfocusedContainerColor = Card,
                ),
                shape = AzCardShape,
            )
            Spacer(Modifier.height(8.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                        if (clip.isNotBlank()) urlText = clip
                    },
                    enabled = !busy,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text("粘贴", fontSize = AzType.body)
                }
                Button(
                    onClick = { vm.fetchPreview(urlText) },
                    enabled = !busy && urlText.trim().isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    if (state.running) {
                        CircularProgressIndicator(
                            Modifier.size(16.dp),
                            color = Paper,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("获取中…", fontSize = AzType.body)
                    } else {
                        Text(if (hasPreview) "重新获取" else "获取预览", fontSize = AzType.body)
                    }
                }
                if (busy) {
                    OutlinedButton(
                        onClick = { vm.cancel() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text("取消", fontSize = AzType.body)
                    }
                }
            }

            if (state.status.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    state.status,
                    color = if (state.lastSummary != null) Red else Mute,
                    fontSize = AzType.caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        // 中部：可滚动区域（空态说明 / 预览网格）
        if (!hasPreview && !state.running) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                EmptyHint(
                    albumPath = state.saveAlbumPath ?: WeChatImageGrabber.albumSubPathForToday(),
                )
                if (state.logs.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LogsSection(
                        logs = state.logs,
                        expanded = logsExpanded,
                        onToggle = { logsExpanded = !logsExpanded },
                        onClear = { vm.clearLogs() },
                        busy = busy,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (hasPreview) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        PreviewToolbar(
                            selectedCount = selectedCount,
                            totalCount = totalCount,
                            busy = busy,
                            onSelectAll = { vm.setAllSelected(true) },
                            onSelectNone = { vm.setAllSelected(false) },
                            onClear = { vm.clearPreview() },
                        )
                    }
                }
                items(state.previewItems, key = { it.item.id }) { row ->
                    PreviewTile(
                        row = row,
                        enabled = !busy,
                        onToggle = { vm.toggleSelect(row.item.id) },
                    )
                }
                if (state.running && !hasPreview) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(Modifier.size(28.dp), color = Red, strokeWidth = 3.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("正在下载图片…", color = Mute, fontSize = AzType.body)
                        }
                    }
                }
                if (state.logs.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LogsSection(
                            logs = state.logs,
                            expanded = logsExpanded,
                            onToggle = { logsExpanded = !logsExpanded },
                            onClear = { vm.clearLogs() },
                            busy = busy,
                        )
                    }
                }
            }
        }

        // 底部：保存栏（有预览时固定贴底）
        if (hasPreview) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Paper)
                    .border(width = 1.dp, color = Line)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    "相册：Pictures/${state.saveAlbumPath ?: WeChatImageGrabber.albumSubPathForToday()}",
                    color = Mute,
                    fontSize = AzType.micro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { vm.saveSelected() },
                    enabled = !busy && selectedCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                    contentPadding = PaddingValues(vertical = 10.dp),
                ) {
                    if (state.saving) {
                        CircularProgressIndicator(
                            Modifier.size(16.dp),
                            color = Paper,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("保存中…", fontSize = AzType.body)
                    } else {
                        Text("保存已选（$selectedCount / $totalCount）", fontSize = AzType.section)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(albumPath: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape)
            .background(Card, AzCardShape)
            .padding(16.dp),
    ) {
        Text("怎么用", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = AzType.section)
        Spacer(Modifier.height(6.dp))
        Text("1. 粘贴公众号文章链接（或点「粘贴」）", color = Mute, fontSize = AzType.caption, lineHeight = 18.sp)
        Text("2. 点「获取预览」，图会一张张出现", color = Mute, fontSize = AzType.caption, lineHeight = 18.sp)
        Text("3. 点图片可勾选 / 取消，再保存到相册", color = Mute, fontSize = AzType.caption, lineHeight = 18.sp)
        Spacer(Modifier.height(6.dp))
        Text("保存位置：Pictures/$albumPath", color = Mute, fontSize = AzType.micro)
    }
}

@Composable
private fun PreviewToolbar(
    selectedCount: Int,
    totalCount: Int,
    busy: Boolean,
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "已选 $selectedCount / $totalCount",
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            fontSize = AzType.section,
        )
        Row {
            TextButton(onClick = onSelectAll, enabled = !busy) {
                Text("全选", color = Red, fontSize = AzType.caption)
            }
            TextButton(onClick = onSelectNone, enabled = !busy) {
                Text("全不选", color = Mute, fontSize = AzType.caption)
            }
            TextButton(onClick = onClear, enabled = !busy) {
                Text("清空", color = Mute, fontSize = AzType.caption)
            }
        }
    }
}

@Composable
private fun PreviewTile(
    row: WeChatPreviewUiItem,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    // 整卡单一点击：避免 Checkbox 与卡片双重 toggle 抵消
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(AzCardShape)
            .border(2.dp, if (row.selected) Red else Line, AzCardShape)
            .clickable(enabled = enabled, onClick = onToggle),
    ) {
        WeChatThumb(
            cacheFile = row.item.localCacheFile,
            mimeType = row.item.mimeType,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .background(
                    if (row.selected) Red else Color(0x99000000),
                    CircleShape,
                )
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (row.selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "已选",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun WeChatThumb(
    cacheFile: File,
    mimeType: String,
    modifier: Modifier = Modifier,
) {
    val animated = remember(cacheFile.absolutePath, mimeType) {
        isAnimatedPreview(cacheFile, mimeType)
    }
    if (animated) {
        AnimatedFileThumb(cacheFile = cacheFile, modifier = modifier.background(Line))
    } else {
        StaticFileThumb(cacheFile = cacheFile, modifier = modifier)
    }
}

/** GIF / 动图用系统 AnimatedImageDrawable 播放；滑出列表时停止，避免后台烧 CPU。 */
@Composable
private fun AnimatedFileThumb(cacheFile: File, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                adjustViewBounds = false
            }
        },
        update = { imageView ->
            if (imageView.tag == cacheFile.absolutePath &&
                imageView.drawable is AnimatedImageDrawable
            ) {
                (imageView.drawable as AnimatedImageDrawable).start()
                return@AndroidView
            }
            imageView.tag = cacheFile.absolutePath
            val drawable = runCatching { decodeAnimatedDrawable(cacheFile) }.getOrNull()
            if (drawable != null) {
                imageView.setImageDrawable(drawable)
                if (drawable is AnimatedImageDrawable) {
                    drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                    drawable.start()
                }
            } else {
                // 解码失败时退回静态首帧
                val bmp = decodeStaticThumb(cacheFile)
                if (bmp != null) imageView.setImageBitmap(bmp)
                else imageView.setImageDrawable(null)
            }
        },
        onRelease = { imageView ->
            (imageView.drawable as? AnimatedImageDrawable)?.stop()
            imageView.setImageDrawable(null)
            imageView.tag = null
        },
    )
}

@Composable
private fun StaticFileThumb(cacheFile: File, modifier: Modifier = Modifier) {
    val bitmap = remember(cacheFile.absolutePath, cacheFile.lastModified()) {
        decodeStaticThumb(cacheFile)
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(Line),
        )
    } else {
        Box(
            modifier.background(Line),
            contentAlignment = Alignment.Center,
        ) {
            Text("图", color = Mute, fontSize = 12.sp)
        }
    }
}

private fun isAnimatedPreview(file: File, mimeType: String): Boolean {
    if (mimeType.contains("gif", ignoreCase = true)) return true
    if (file.extension.equals("gif", ignoreCase = true)) return true
    return runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(6)
            if (input.read(header) < 6) return@use false
            val sig = String(header, Charsets.US_ASCII)
            sig == "GIF87a" || sig == "GIF89a"
        }
    }.getOrDefault(false)
}

private fun decodeAnimatedDrawable(file: File): android.graphics.drawable.Drawable? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        // API 26–27：ImageDecoder 不可用，退回首帧
        return null
    }
    val source = ImageDecoder.createSource(file)
    return ImageDecoder.decodeDrawable(source) { decoder, info, _ ->
        val maxSide = maxOf(info.size.width, info.size.height).coerceAtLeast(1)
        // 缩略图不必原分辨率，减轻列表里多 GIF 同时播的压力
        val sample = when {
            maxSide >= 1600 -> 4
            maxSide >= 800 -> 2
            else -> 1
        }
        if (sample > 1) decoder.setTargetSampleSize(sample)
        decoder.isMutableRequired = false
    }
}

private fun decodeStaticThumb(file: File): android.graphics.Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val sample = when {
            bounds.outWidth >= 1600 || bounds.outHeight >= 1600 -> 8
            bounds.outWidth >= 800 || bounds.outHeight >= 800 -> 4
            else -> 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    }.getOrNull()
}

@Composable
private fun LogsSection(
    logs: List<String>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onClear: () -> Unit,
    busy: Boolean,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape)
            .background(Card, AzCardShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onToggle, contentPadding = PaddingValues(0.dp)) {
                Text(
                    if (expanded) "收起详情 ▴" else "过程详情 ▾（${logs.size}）",
                    color = Mute,
                    fontSize = 13.sp,
                )
            }
            if (expanded) {
                TextButton(onClick = onClear, enabled = !busy, contentPadding = PaddingValues(0.dp)) {
                    Text("清空", color = Mute, fontSize = 12.sp)
                }
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 6.dp),
            ) {
                logs.takeLast(40).forEach { line ->
                    Text(line, color = Ink, fontSize = 11.sp, lineHeight = 15.sp)
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}