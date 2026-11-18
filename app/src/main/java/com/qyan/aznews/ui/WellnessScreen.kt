package com.qyan.aznews.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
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
import com.qyan.aznews.ui.theme.AzButtonShape
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.AzCardShapeLarge
import com.qyan.aznews.ui.theme.AzCardShapeMedium
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper
import com.qyan.aznews.ui.theme.Red
import com.qyan.aznews.wellness.GuangdongBreakfast
import com.qyan.aznews.wellness.SeasonalProduce
import com.qyan.aznews.wellness.WellnessPoster

private val Leaf = Color(0xFF246B3A)
private val LeafSoft = Color(0xFFE7F3E4)
private val LeafCard = Color(0xFFF4F8F3)
private val LeafLine = Color(0xFFD3E6D2)
private val TipPaper = Color(0xFFFFF6E8)
private val TipInk = Color(0xFF8A5A20)

@Composable
fun WellnessScreen(onBack: () -> Unit, vm: WellnessViewModel = viewModel()) {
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
            WellnessPreview(vm, state)
        } else {
            WellnessEditor(vm, state, onBack)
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
private fun WellnessEditor(vm: WellnessViewModel, state: WellnessUiState, onBack: () -> Unit) {
    val today = Today.snapshot()
    val season = SeasonalProduce.of(today.date.monthValue)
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
            Text("每日养生", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "按广东、广西的时令，生成一张可以保存和分享的养生图。",
                color = Mute,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(16.dp))
            Surface(
                color = Color(0xFFF3F8F2),
                shape = AzCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LeafLine, AzCardShape),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp),
                ) {
                    Text(
                        WellnessPoster.BANNER,
                        color = Leaf,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WellnessFadeRule(fadeInAtEnd = true)
                            Text(
                                today.weekdayEn,
                                color = Leaf,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                            WellnessFadeRule(fadeInAtEnd = false)
                        }
                        Text(today.weekdayZh, color = Leaf, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End) {
                        Text(
                            "${today.date.year}年${today.date.monthValue}月${today.date.dayOfMonth}日",
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text("农历${today.lunar.monthDayText}", color = Mute, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(color = LeafSoft, shape = AzCardShapeMedium, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(Leaf, RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(SeasonalProduce.REGION, color = Leaf, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                color = LeafCard,
                shape = AzCardShapeLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LeafLine, AzCardShapeLarge),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🥬 应季鲜享（${today.date.monthValue}月·${season.season}）",
                        color = Leaf,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("蔬菜：${season.vegetableText}", color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("水果：${season.fruitText}", color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
                    Spacer(Modifier.height(14.dp))
                    Surface(color = TipPaper, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "💡 ${season.tip}",
                            color = TipInk,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                color = LeafCard,
                shape = AzCardShapeLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LeafLine, AzCardShapeLarge),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🥣 广东人的早餐",
                        color = Leaf,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "今日可点：${GuangdongBreakfast.picksOfDay(today.date.dayOfYear).joinToString("、")}",
                        color = Ink,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(12.dp))
                    GuangdongBreakfast.groups.forEach { group ->
                        Text(
                            "${group.label}：${group.text}",
                            color = Ink,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(color = TipPaper, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "💡 ${GuangdongBreakfast.tip}",
                            color = TipInk,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "应季食材按当前月份切换；早餐清单在广东常见早点里轮换「今日可点」。其他地区暂时没有。",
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
                    enabled = !state.generating,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AzButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Leaf, contentColor = Color.White),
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
private fun WellnessPreview(vm: WellnessViewModel, state: WellnessUiState) {
    val context = LocalContext.current
    val bitmap = state.bitmap ?: return
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.save() else vm.notify("没有存储权限，没法保存到相册")
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TopAppBar(
            title = { Text("每日养生", color = Ink, fontWeight = FontWeight.SemiBold) },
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
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "每日养生图片",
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
                        CircularProgressIndicator(Modifier.height(16.dp), strokeWidth = 2.dp, color = Leaf)
                    } else {
                        Text("保存到相册")
                    }
                }
                Button(
                    onClick = { vm.share(context) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Leaf, contentColor = Color.White),
                ) {
                    Text("分享", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun WellnessFadeRule(fadeInAtEnd: Boolean) {
    val colors = if (fadeInAtEnd) listOf(Color.Transparent, LeafLine) else listOf(LeafLine, Color.Transparent)
    Box(
        Modifier
            .width(10.dp)
            .height(1.dp)
            .background(Brush.horizontalGradient(colors)),
    )
}
