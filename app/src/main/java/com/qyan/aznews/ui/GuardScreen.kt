package com.qyan.aznews.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.guard.GuardCatalog
import com.qyan.aznews.guard.GuardGuide
import com.qyan.aznews.guard.GuardGuides
import com.qyan.aznews.guard.GuardOperator
import com.qyan.aznews.ui.components.AzPageHint
import com.qyan.aznews.ui.components.AzTopBar
import com.qyan.aznews.ui.components.AzType
import com.qyan.aznews.ui.theme.AzCardShape
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.ChipOn
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

@Composable
fun GuardScreen(onBack: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf("home") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedGuideId by rememberSaveable { mutableStateOf<String?>(null) }

    val selected = selectedId?.let { id -> GuardCatalog.operators.find { it.id == id } }
    val selectedGuide = selectedGuideId?.let { id -> GuardGuides.all.find { it.id == id } }

    when {
        selectedGuide != null -> {
            GuideDetail(guide = selectedGuide, onBack = { selectedGuideId = null })
        }
        tab == "guides" -> {
            GuideList(
                onBack = { tab = "home" },
                onOpen = { selectedGuideId = it.id },
            )
        }
        selected != null -> {
            GuardDetail(op = selected, onBack = { selectedId = null })
        }
        tab == "operators" -> {
            GuardList(
                onBack = { tab = "home" },
                onOpen = { selectedId = it.id },
            )
        }
        else -> {
            GuardHome(
                onBack = onBack,
                onOpenOperators = { tab = "operators" },
                onOpenGuides = { tab = "guides" },
            )
        }
    }
}

@Composable
private fun GuardHome(
    onBack: () -> Unit,
    onOpenOperators: () -> Unit,
    onOpenGuides: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = GuardCatalog.TITLE, onBack = onBack)
        AzPageHint("${GuardCatalog.SUBTITLE} · 可查干员数据，也可看三期环境实战攻略。")
        Spacer(Modifier.height(16.dp))

        HomeEntry(
            title = "干员数据",
            subtitle = "共 ${GuardCatalog.operators.size} 名，按盟约、等阶筛选",
            desc = "查看特质类型、初始与精锐效果，以及职业、技能、售价。",
            onClick = onOpenOperators,
        )
        HomeEntry(
            title = "玩法攻略",
            subtitle = "共 ${GuardGuides.all.size} 套 · 电表倒转、莱塔尼亚、乌萨斯等",
            desc = "2026-11 ~ 2026-12 社区资料整理，含核心思路、操作步骤与来源链接。",
            onClick = onOpenGuides,
        )
    }
}

@Composable
private fun HomeEntry(
    title: String,
    subtitle: String,
    desc: String,
    onClick: () -> Unit,
) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .border(1.dp, Line, AzCardShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Red, fontSize = AzType.body)
                Spacer(Modifier.height(6.dp))
                Text(desc, color = Mute, fontSize = AzType.caption, lineHeight = 17.sp)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Mute,
            )
        }
    }
}

@Composable
private fun GuardList(
    onBack: () -> Unit,
    onOpen: (GuardOperator) -> Unit,
) {
    BackHandler(onBack = onBack)
    var query by rememberSaveable { mutableStateOf("") }
    var covenant by rememberSaveable { mutableStateOf("全部") }
    var tier by rememberSaveable { mutableStateOf("全部") }

    val results = GuardCatalog.filter(query, covenant, tier)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = GuardCatalog.TITLE, onBack = onBack)
        AzPageHint("${GuardCatalog.SUBTITLE} · 可按盟约、等阶筛选，点开看特质详情。")

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("搜索干员、盟约或特质", color = Mute, fontSize = AzType.body) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = Mute, modifier = Modifier.size(18.dp))
            },
        )

        Spacer(Modifier.height(12.dp))
        Text("盟约", color = Mute, fontSize = AzType.caption)
        Spacer(Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("全部") + GuardCatalog.allCovenants) { label ->
                FilterChip(
                    selected = covenant == label,
                    onClick = { covenant = label },
                    label = { Text(label, fontSize = AzType.caption) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipOn,
                        selectedLabelColor = Red,
                    ),
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("等阶", color = Mute, fontSize = AzType.caption)
        Spacer(Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GuardCatalog.tierOptions()) { label ->
                FilterChip(
                    selected = tier == label,
                    onClick = { tier = label },
                    label = { Text(label, fontSize = AzType.caption) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipOn,
                        selectedLabelColor = Red,
                    ),
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "共 ${results.size} 名干员",
            color = Mute,
            fontSize = AzType.caption,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(results, key = { it.id }) { op ->
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape)
                        .clickable { onOpen(op) },
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            op.tierLabel,
                            color = Red,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(38.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(op.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                op.covenants.joinToString(" · "),
                                color = Mute,
                                fontSize = AzType.caption,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(op.traitType, color = Red, fontSize = AzType.micro)
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Mute,
                        )
                    }
                }
            }
            item {
                Text(
                    "共 ${GuardCatalog.operators.size} 名干员。数据整理自 Stronghold-Protocol 项目（第三期 act3autochess-v3_1），最终以游戏内为准。",
                    color = Mute,
                    fontSize = AzType.caption,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun GuardDetail(
    op: GuardOperator,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = op.name, onBack = onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(op.tierLabel, color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text(op.covenants.joinToString(" · "), color = Mute, fontSize = AzType.body)
                }
            }
            item {
                DetailSection("特质类型", op.traitType)
            }
            item {
                DetailSection("特质效果（初始）", op.trait)
            }
            op.traitElite?.let { elite ->
                item {
                    DetailSection("特质效果（精锐）", elite)
                }
            }
            op.note?.let { note ->
                item {
                    DetailSection("备注", note)
                }
            }
            op.extra.forEach { (title, value) ->
                item {
                    DetailSection(title, value)
                }
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(title, color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(body, color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun GuideList(
    onBack: () -> Unit,
    onOpen: (GuardGuide) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "玩法攻略", onBack = onBack)
        AzPageHint("三期环境实战思路，资料时间：2026-11 ~ 2026-12。社区观点版本敏感，请结合 ban 位与发牌调整。")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(GuardGuides.all, key = { it.id }) { guide ->
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape)
                        .clickable { onOpen(guide) },
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    guide.title,
                                    color = Ink,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(guide.tag, color = Red, fontSize = AzType.micro)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(guide.subtitle, color = Mute, fontSize = AzType.caption, lineHeight = 17.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(guide.period, color = Mute, fontSize = AzType.micro)
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Mute,
                        )
                    }
                }
            }
            item {
                Text(
                    "资料整理自 NGA、TapTap、VGTip、B 站等公开社区，含 12 月 2 日平衡补丁前后的讨论，仅供参考。",
                    color = Mute,
                    fontSize = AzType.caption,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun GuideDetail(
    guide: GuardGuide,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = guide.title, onBack = onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text(guide.tag, color = Red, fontSize = AzType.micro, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(guide.subtitle, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(guide.summary, color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("资料时间：${guide.period}", color = Mute, fontSize = AzType.caption)
                    }
                }
            }
            item { GuideSectionBlock("推荐策略", listOf(guide.strategy)) }
            item { GuideSectionBlock("核心思路", guide.core) }
            item { GuideSectionBlock("关键干员", guide.operators) }
            item { GuideSectionBlock("操作步骤", guide.steps) }
            item { GuideSectionBlock("注意事项", guide.cautions) }
            item {
                Column {
                    GuideSectionTitle("资料来源")
                    Spacer(Modifier.height(8.dp))
                    guide.sources.forEach { (label, url) ->
                        Text(
                            text = "· $label",
                            color = Red,
                            fontSize = AzType.body,
                            lineHeight = 20.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                                .padding(vertical = 4.dp),
                        )
                    }
                }
            }
            item {
                Text(
                    "社区攻略主观且版本敏感，最终请以游戏内实际数据与自身 ban 位为准。",
                    color = Mute,
                    fontSize = AzType.caption,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun GuideSectionTitle(title: String) {
    Text(title, color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun GuideSectionBlock(title: String, items: List<String>) {
    Column {
        GuideSectionTitle(title)
        Spacer(Modifier.height(8.dp))
        Surface(
            color = Card,
            shape = AzCardShape,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Line, AzCardShape),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                items.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    Row {
                        Text("·", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(item, color = Ink, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
