package com.qyan.aznews.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.OutlinedButton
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
import com.qyan.aznews.poster.Today
import com.qyan.aznews.theater.TheaterCatalog
import com.qyan.aznews.ui.theme.AzButtonShape
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.AzCardShapeLarge
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red

private val Stage = Color(0xFF5B3F9A)
private val StageSoft = Color(0xFFF0EBFA)
private val StageCard = Color(0xFFF7F4FC)
private val StageLine = Color(0xFFD8CCEF)
private val TipPaper = Color(0xFFFFF6E8)
private val TipInk = Color(0xFF8A5A20)

@Composable
fun TheaterScreen(onBack: () -> Unit, vm: TheaterViewModel = viewModel()) {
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
            TheaterPreview(vm, state)
        } else {
            TheaterEditor(vm, state, onBack)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TheaterEditor(vm: TheaterViewModel, state: TheaterUiState, onBack: () -> Unit) {
    val today = Today.snapshot()
    val pack = TheaterCatalog.resolve(today.date)
    val ym = pack.yearMonth
    val grouped = TheaterCatalog.picksFor(pack, state.selectedCategoryIds)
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
                Text("工具箱", color = Red, fontSize = 14.sp)
            }
            Text("热门剧场", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "${ym.year}年${ym.monthValue}月片单：电视剧、番剧、短视频、沙雕动画、电影与综艺，每类 3～5 条，可勾选后生图。",
                color = Mute,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TheaterCatalog.categories.forEach { cat ->
                    val selected = cat.id in state.selectedCategoryIds
                    FilterChip(
                        selected = selected,
                        onClick = { vm.toggleCategory(cat.id) },
                        label = { Text("${cat.emoji} ${cat.label}", fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StageSoft,
                            selectedLabelColor = Stage,
                        ),
                    )
                }
            }
            TextButton(onClick = { vm.selectAllCategories() }) {
                Text("全部分类", color = Stage, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Surface(color = TipPaper, shape = AzCardShape, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "💡 ${pack.blurb}",
                    color = TipInk,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            grouped.forEach { (cat, items) ->
                Surface(
                    color = StageCard,
                    shape = AzCardShapeLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(1.dp, StageLine, AzCardShapeLarge),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "${cat.emoji} ${cat.label}",
                            color = Stage,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(10.dp))
                        items.forEachIndexed { index, title ->
                            Text(
                                "${index + 1}. $title",
                                color = Ink,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                            )
                            if (index < items.lastIndex) Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
            Text(
                "片单在 TheaterCatalog.kt 按月份维护；没有当月数据时会用最近一期。",
                color = Mute,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(18.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                Button(
                    onClick = { vm.generate() },
                    enabled = !state.generating && grouped.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AzButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Stage, contentColor = Color.White),
                ) {
                    if (state.generating) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(18.dp).width(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("正在生成", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("生成分享图", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TheaterPreview(vm: TheaterViewModel, state: TheaterUiState) {
    val context = LocalContext.current
    val bitmap = state.bitmap ?: return
    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.save() else vm.share(context)
    }
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        TopAppBar(
            title = { Text("热门剧场", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                TextButton(onClick = { vm.closePreview() }) {
                    Text("返回", color = Red)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Paper),
        )
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "热门剧场分享图",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentScale = ContentScale.Fit,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = {
                    val ok = ContextCompat.checkSelfPermission(context, permission) ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (ok) vm.save() else launcher.launch(permission)
                },
                enabled = !state.saving,
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text(if (state.saving) "保存中…" else "保存相册")
            }
            Button(
                onClick = { vm.share(context) },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = AzButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = Stage),
            ) {
                Text("分享", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}