package com.qyan.aznews.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.R
import com.qyan.aznews.section.SectionOption
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qyan.aznews.poster.PosterDefaults
import com.qyan.aznews.poster.PosterDisclaimerVariant
import com.qyan.aznews.poster.PosterFontScale
import com.qyan.aznews.poster.PosterHeaderStyle
import com.qyan.aznews.poster.PosterPalettes
import com.qyan.aznews.poster.Today
import com.qyan.aznews.section.InfoSection
import com.qyan.aznews.ui.theme.AzButtonShape
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Paper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: HomeViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val state by vm.state.collectAsStateWithLifecycle()
    val today = Today.snapshot()
    val palette = remember { PosterPalettes.forToday() }
    val accent = palette.accentCompose
    val chipOn = palette.chipOnCompose
    val headerBanner = PosterDefaults.resolveBanner(state.selection.posterBanner)
    BackHandler(onBack = onBack)
    Column(modifier.fillMaxSize().statusBarsPadding()) {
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
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("工具箱", color = accent, fontSize = 14.sp)
            }
            Text("每日要闻", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "勾选想看的板块，生成一张可以保存和分享的资讯图。",
                color = Mute,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(14.dp))
            Text("顶区版式", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PosterHeaderStyle.entries.forEach { style ->
                    val on = state.selection.posterHeaderStyle == style
                    CompactFilterChip(
                        selected = on,
                        onClick = { vm.setPosterHeaderStyle(style) },
                        label = style.label,
                        accent = accent,
                        chipOn = chipOn,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.selection.posterBanner,
                onValueChange = vm::setPosterBanner,
                label = { Text("顶区标题") },
                placeholder = { Text("不填则用「${PosterDefaults.BANNER}」") },
                supportingText = {
                    Text("最多 ${PosterDefaults.MAX_BANNER_LENGTH} 字，生成图顶区居中并带左右渐变线。", color = Mute)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = AzCardShape,
                singleLine = true,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                color = palette.previewSurfaceCompose,
                shape = AzCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.previewBorderCompose, AzCardShape),
            ) {
                PosterHeaderPreview(
                    style = state.selection.posterHeaderStyle,
                    banner = headerBanner,
                    today = today,
                    accent = accent,
                    lineColor = palette.lineCompose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
            Spacer(Modifier.height(30.dp))
            Text("板块", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            vm.sections.forEach { section ->
                SectionCard(
                    section = section,
                    enabled = section.id in state.selection.enabled,
                    selected = state.selection.optionsOf(section),
                    newsSummary = if (section.id == "news") state.newsInfo.summary else null,
                    availableNews = if (section.id == "news") {
                        state.newsInfo.todayCount.takeIf { it > 0 }
                            ?: state.newsInfo.history.firstOrNull()?.items?.size
                    } else {
                        null
                    },
                    refreshingNews = state.refreshingNews,
                    accent = accent,
                    chipOn = chipOn,
                    onToggle = { vm.toggleSection(section.id) },
                    onToggleOption = { vm.toggleOption(section.id, it) },
                    onSetOptions = { vm.setOptions(section.id, it) },
                    onOpenHistory = { vm.openHistory() },
                    onOpenManualNews = { vm.openManualNews() },
                    onRefreshNews = { vm.refreshNews() },
                )
                Spacer(Modifier.height(12.dp))
            }
            Text(
                "勾选会记在这台手机上。要闻按天保存，油价 12 小时、天气 1 小时、行情 3 分钟内不再重复请求。",
                color = Mute,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(18.dp))
            Text("生成设置", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Surface(
                color = Card,
                shape = AzCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Line, AzCardShape),
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("正文字号", color = Mute, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PosterFontScale.entries.forEach { scale ->
                            val on = state.selection.posterFontScale == scale
                            CompactFilterChip(
                                selected = on,
                                onClick = { vm.setPosterFontScale(scale) },
                                label = scale.label,
                                accent = accent,
                                chipOn = chipOn,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "默认「小」；「中」「大」在现有字号上各加 2 点，图会更长一些。",
                        color = Mute,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("底部声明", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(2.dp))
                            Text("生成图最下方附加免责与说明，默认关闭。", color = Mute, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        CompactSwitch(
                            checked = state.selection.posterDisclaimerEnabled,
                            onCheckedChange = { vm.setPosterDisclaimerEnabled(it) },
                            accent = accent,
                        )
                    }
                    if (state.selection.posterDisclaimerEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Text("声明文案", color = Mute, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PosterDisclaimerVariant.entries.forEach { variant ->
                                val on = state.selection.posterDisclaimerVariant == variant
                                CompactFilterChip(
                                    selected = on,
                                    onClick = { vm.setPosterDisclaimerVariant(variant) },
                                    label = "版本 ${variant.label}",
                                    accent = accent,
                                    chipOn = chipOn,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { vm.openPalettePreview() }) {
                        Text("预览一周配色", color = accent, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Surface(color = Paper, shadowElevation = 8.dp) {
            Column(Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Button(
                    onClick = { vm.generate() },
                    enabled = !state.generating && !state.refreshingNews,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = AzButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                ) {
                    if (state.generating) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(16.dp).width(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("正在获取资讯", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("生成今日图片", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectionCard(
    section: InfoSection,
    enabled: Boolean,
    selected: Set<String>,
    newsSummary: String?,
    availableNews: Int?,
    refreshingNews: Boolean,
    accent: Color,
    chipOn: Color,
    onToggle: () -> Unit,
    onToggleOption: (String) -> Unit,
    onSetOptions: (Set<String>) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenManualNews: () -> Unit,
    onRefreshNews: () -> Unit,
) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(section.title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    val extra = if (section.options.isNotEmpty() && enabled && !section.singleChoice) {
                        "已选 ${selected.size} 项"
                    } else {
                        ""
                    }
                    Text(
                        listOf(section.description, extra).filter { it.isNotBlank() }.joinToString("  "),
                        color = Mute,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
                CompactSwitch(
                    checked = enabled,
                    onCheckedChange = { onToggle() },
                    accent = accent,
                )
            }
            if (newsSummary != null) {
                Spacer(Modifier.height(4.dp))
                Text(newsSummary, color = Mute, fontSize = 12.sp, lineHeight = 18.sp)
                Row {
                    TextButton(onClick = onOpenHistory) { Text("查看历史", color = accent) }
                    TextButton(onClick = onOpenManualNews) { Text("手动编辑", color = accent) }
                    TextButton(onClick = onRefreshNews, enabled = !refreshingNews) {
                        Text(if (refreshingNews) "正在获取" else "重新获取", color = accent)
                    }
                }
            }
            if (enabled && section.options.isNotEmpty()) {
                val extras = section.options.filter { !it.pinned }
                val extraSelected = extras.count { it.id in selected }
                var showExtras by remember(section.id) { mutableStateOf(false) }
                val headline = section.options.filter { option ->
                    option.pinned || (!showExtras && option.id in selected)
                }
                Spacer(Modifier.height(8.dp))
                if (section.singleChoice) {
                    Text("条数", color = Mute, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OptionChips(
                        options = headline,
                        selected = selected,
                        onToggleOption = onToggleOption,
                        accent = accent,
                        chipOn = chipOn,
                        modifier = Modifier.weight(1f),
                    )
                    if (extras.isNotEmpty()) {
                        IconButton(onClick = { showExtras = !showExtras }, modifier = Modifier.size(40.dp)) {
                            BadgedBox(
                                badge = {
                                    if (extraSelected > 0) {
                                        Badge(containerColor = accent) { Text(extraSelected.toString()) }
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_filter),
                                    contentDescription = if (showExtras) "收起其他选项" else "筛选其他选项",
                                    tint = if (showExtras || extraSelected > 0) accent else Mute,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                if (showExtras) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { onSetOptions(section.options.map { it.id }.toSet()) }) {
                            Text("全选", color = accent)
                        }
                        TextButton(onClick = { onSetOptions(section.options.filter { it.pinned }.map { it.id }.toSet()) }) {
                            Text("只留常用", color = Mute)
                        }
                    }
                    extras.groupBy { it.group }.forEach { (group, options) ->
                        if (group.isNotEmpty()) {
                            Text(
                                group,
                                color = Mute,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                            )
                        }
                        OptionChips(
                            options,
                            selected,
                            onToggleOption,
                            accent,
                            chipOn,
                            Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
                val chosenCount = selected.firstOrNull()?.toIntOrNull()
                if (section.singleChoice && availableNews != null && chosenCount != null && chosenCount > availableNews) {
                    Text("现在只有 $availableNews 条，会全部放上。", color = Mute, fontSize = 12.sp)
                } else if (selected.isEmpty()) {
                    Text("这个板块还没选内容，生成时会跳过。", color = accent, fontSize = 12.sp)
                } else if (!section.singleChoice && selected.size > 10) {
                    Text("选得比较多，图片会更长。", color = Mute, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionChips(
    options: List<SectionOption>,
    selected: Set<String>,
    onToggleOption: (String) -> Unit,
    accent: Color,
    chipOn: Color,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { option ->
            CompactFilterChip(
                selected = option.id in selected,
                onClick = { onToggleOption(option.id) },
                label = option.label,
                accent = accent,
                chipOn = chipOn,
            )
        }
    }
}

@Composable
private fun CompactSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.scale(0.82f),
        colors = SwitchDefaults.colors(
            checkedTrackColor = accent,
            checkedThumbColor = Color.White,
            checkedBorderColor = accent,
        ),
    )
}

@Composable
private fun CompactFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    accent: Color,
    chipOn: Color,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.height(28.dp),
        label = { Text(label, fontSize = 12.sp, lineHeight = 14.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = chipOn,
            selectedLabelColor = accent,
            containerColor = Color.White,
            labelColor = Ink,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Line,
            selectedBorderColor = accent,
        ),
    )
}

@Composable
private fun PosterHeaderPreview(
    style: PosterHeaderStyle,
    banner: String,
    today: Today.Snapshot,
    accent: Color,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    val solar = "${today.date.year}年${today.date.monthValue}月${today.date.dayOfMonth}日"
    val lunar = "农历${today.lunar.monthDayText}"
    when (style) {
        PosterHeaderStyle.Band -> {
            Column(modifier.padding(vertical = 4.dp)) {
                PosterHeaderMainRow(
                    banner = banner,
                    today = today,
                    solar = solar,
                    lunar = lunar,
                    accent = accent,
                    lineColor = lineColor,
                    weekZhFirst = true,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(lineColor),
                )
            }
        }

        PosterHeaderStyle.Calendar -> {
            Column(modifier.padding(vertical = 4.dp)) {
                PosterHeaderMainRow(
                    banner = banner,
                    today = today,
                    solar = solar,
                    lunar = lunar,
                    accent = accent,
                    lineColor = lineColor,
                    weekZhFirst = false,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(lineColor),
                )
            }
        }
    }
}

@Composable
private fun PosterHeaderMainRow(
    banner: String,
    today: Today.Snapshot,
    solar: String,
    lunar: String,
    accent: Color,
    lineColor: Color,
    weekZhFirst: Boolean,
) {
    val sideStackGap = 6.dp
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (weekZhFirst) {
                Text(today.weekdayZh, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(sideStackGap))
                Text(
                    today.weekdayEn,
                    color = Mute,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                )
            } else {
                Text(
                    today.weekdayEn,
                    color = Mute,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(sideStackGap))
                Text(today.weekdayZh, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(
            Modifier.weight(1.4f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            HeaderFadeRule(fadeInAtEnd = true, lineColor = lineColor, widthDp = 28.dp)
            Text(
                banner,
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            HeaderFadeRule(fadeInAtEnd = false, lineColor = lineColor, widthDp = 28.dp)
        }
        Column(
            Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Text(solar, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(sideStackGap))
            Text(lunar, color = Mute, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HeaderFadeRule(
    fadeInAtEnd: Boolean,
    lineColor: Color,
    widthDp: androidx.compose.ui.unit.Dp = 10.dp,
) {
    val colors = if (fadeInAtEnd) {
        listOf(Color.Transparent, lineColor)
    } else {
        listOf(lineColor, Color.Transparent)
    }
    Box(
        Modifier
            .width(widthDp)
            .height(1.dp)
            .background(Brush.horizontalGradient(colors)),
    )
}
