package com.qyan.aznews.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qyan.aznews.ui.theme.AzButtonShape
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

private val ChatAccent = Color(0xFF3964FE)

@Composable
fun ChatMockScreen(onBack: () -> Unit, vm: ChatMockViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }
    val preview = state.bitmap
    BackHandler {
        if (preview != null) vm.closePreview() else onBack()
    }
    Box(Modifier.fillMaxSize().background(Paper)) {
        if (preview != null) {
            ChatMockPreview(vm, state)
        } else {
            ChatMockEditor(vm, state, onBack)
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 16.dp, end = 16.dp),
        )
    }
}

@Composable
private fun ChatMockEditor(vm: ChatMockViewModel, state: ChatMockUiState, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回工具箱",
                    tint = Red,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("返回", color = Red, fontSize = 15.sp)
            }
            Text(
                "聊天模拟",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                "单聊假截图，仅供娱乐演示。导出图与 QQ 官方无关。",
                fontSize = 14.sp,
                color = Mute,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
            )
            OutlinedTextField(
                value = state.editor.peerName,
                onValueChange = vm::setPeerName,
                label = { Text("对方昵称（顶栏标题）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("消息", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 16.sp)
                TextButton(onClick = { vm.addMessage(fromSelf = false) }) {
                    Text("添加一条", color = ChatAccent)
                }
            }
            state.editor.messages.forEachIndexed { index, message ->
                ChatMessageEditor(
                    index = index,
                    total = state.editor.messages.size,
                    message = message,
                    onTextChange = { vm.updateMessageText(message.id, it) },
                    onTimeChange = { vm.updateMessageTimeDivider(message.id, it) },
                    onToggleSide = { vm.toggleMessageSide(message.id) },
                    onRemove = { vm.removeMessage(message.id) },
                    onMoveUp = { vm.moveMessageUp(message.id) },
                    onMoveDown = { vm.moveMessageDown(message.id) },
                )
                Spacer(Modifier.height(12.dp))
            }
            if (state.editor.messages.isEmpty()) {
                Text("还没有消息，点「添加一条」开始。", color = Mute, fontSize = 14.sp)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { vm.resetToDefault() }) {
                Text("恢复示例对话", color = Mute)
            }
            Spacer(Modifier.height(100.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Box(
                Modifier
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth(),
            ) {
                Button(
                    onClick = { vm.generate() },
                    enabled = !state.generating,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AzButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChatAccent,
                        contentColor = Color.White,
                    ),
                ) {
                    if (state.generating) {
                        CircularProgressIndicator(
                            Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("正在生成", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("生成预览图", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageEditor(
    index: Int,
    total: Int,
    message: com.qyan.aznews.chatmock.SingleChatMessage,
    onTextChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onToggleSide: () -> Unit,
    onRemove: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("第 ${index + 1} 条", fontWeight = FontWeight.Medium, color = Ink, fontSize = 14.sp)
                TextButton(onClick = onRemove, contentPadding = PaddingValues(0.dp)) {
                    Text("删除", color = Red, fontSize = 13.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !message.fromSelf,
                    onClick = { if (message.fromSelf) onToggleSide() },
                    label = { Text("对方") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChatAccent.copy(alpha = 0.15f),
                    ),
                )
                FilterChip(
                    selected = message.fromSelf,
                    onClick = { if (!message.fromSelf) onToggleSide() },
                    label = { Text("我") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF95EC69).copy(alpha = 0.35f),
                    ),
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = message.text,
                onValueChange = onTextChange,
                label = { Text("消息内容") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(10.dp),
            )
            OutlinedTextField(
                value = message.timeDivider.orEmpty(),
                onValueChange = onTimeChange,
                label = { Text("上方时间（可选，如 下午 3:21）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(10.dp),
            )
            Row(
                Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("上移", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onMoveDown,
                    enabled = index < total - 1,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("下移", fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatMockPreview(vm: ChatMockViewModel, state: ChatMockUiState) {
    val context = LocalContext.current
    val bitmap = state.bitmap ?: return
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.save() else vm.notify("没有存储权限，没法保存到相册")
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TopAppBar(
            title = { Text("聊天模拟预览", color = Ink, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = { vm.closePreview() }) {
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
            Surface(
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(4.dp),
                color = Line,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "聊天模拟截图",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Row(
                Modifier
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val needsPermission = Build.VERSION.SDK_INT <= 28 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (needsPermission) {
                            permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        } else {
                            vm.save()
                        }
                    },
                    enabled = !state.saving,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (state.saving) {
                        CircularProgressIndicator(Modifier.height(16.dp), strokeWidth = 2.dp, color = ChatAccent)
                    } else {
                        Text("保存到相册")
                    }
                }
                Button(
                    onClick = { vm.share(context) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ChatAccent, contentColor = Color.White),
                ) {
                    Text("分享", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
