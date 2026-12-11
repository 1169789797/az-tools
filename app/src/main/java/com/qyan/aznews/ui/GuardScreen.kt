package com.qyan.aznews.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

    // 熟练度：用户覆盖值持久化到 SharedPreferences，未标记的攻略回落到预设值。
    val context = LocalContext.current
    val masteryPrefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var masteryRaw by rememberSaveable {
        mutableStateOf(masteryPrefs.getString("guard_guide_mastery", "").orEmpty())
    }

    fun masteryMap(): Map<String, Int> = masteryRaw.split(",").mapNotNull { part ->
        val kv = part.split(":")
        if (kv.size == 2) kv[0] to (kv[1].toIntOrNull() ?: 0) else null
    }.toMap()

    fun masteryOf(id: String): Int =
        masteryMap()[id] ?: GuardGuides.all.find { it.id == id }?.defaultMastery ?: 0

    fun setMastery(id: String, level: Int) {
        val map = masteryMap().toMutableMap()
        // level <= 0 表示清除用户标记，恢复预设值。
        if (level <= 0) map.remove(id) else map[id] = level.coerceIn(1, 3)
        val joined = map.map { "${it.key}:${it.value}" }.joinToString(",")
        masteryRaw = joined
        masteryPrefs.edit().putString("guard_guide_mastery", joined).apply()
    }

    val selected = selectedId?.let { id -> GuardCatalog.operators.find { it.id == id } }
    val selectedGuide = selectedGuideId?.let { id -> GuardGuides.all.find { it.id == id } }

    when {
        selectedGuide != null -> {
            GuideDetail(
                guide = selectedGuide,
                mastery = masteryOf(selectedGuide.id),
                onSetMastery = { setMastery(selectedGuide.id, it) },
                onBack = { selectedGuideId = null },
            )
        }
        tab == "guides" -> {
            GuideList(
                onBack = { tab = "home" },
                onOpen = { selectedGuideId = it.id },
                masteryOf = { masteryOf(it) },
                onSetMastery = { id, level -> setMastery(id, level) },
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
            subtitle = "共 ${GuardGuides.all.size} 套 · 核心盟约单独分区，附 4 格熟练度目标",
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
    masteryOf: (String) -> Int,
    onSetMastery: (String, Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var orderRaw by rememberSaveable {
        mutableStateOf(prefs.getString("guard_guide_order", "").orEmpty())
    }
    var reordering by rememberSaveable { mutableStateOf(false) }

    fun persistOrder(ids: List<String>) {
        val joined = ids.joinToString(",")
        orderRaw = joined
        prefs.edit().putString("guard_guide_order", joined).apply()
    }

    val savedIds = orderRaw.split(",").filter { it.isNotBlank() }
    val guides = GuardGuides.ordered(savedIds)
    // 按熟练度分两组：高星（3→2→1）在前，零星在后；同星级内保留用户自定义顺序。
    val highGuides = guides.filter { masteryOf(it.id) > 0 }.sortedByDescending { masteryOf(it.id) }
    val zeroGuides = guides.filter { masteryOf(it.id) == 0 }

    fun persistSections(high: List<GuardGuide>, zero: List<GuardGuide>) {
        persistOrder((high + zero).map { it.id })
    }

    fun move(high: Boolean, index: Int, delta: Int) {
        val list = if (high) highGuides else zeroGuides
        val target = index + delta
        if (target !in list.indices) return
        val mutable = list.toMutableList()
        mutable.add(target, mutable.removeAt(index))
        if (high) persistSections(mutable, zeroGuides) else persistSections(highGuides, mutable)
    }

    fun moveToTop(high: Boolean, index: Int) {
        val list = if (high) highGuides else zeroGuides
        if (index <= 0) return
        val mutable = list.toMutableList()
        mutable.add(0, mutable.removeAt(index))
        if (high) persistSections(mutable, zeroGuides) else persistSections(highGuides, mutable)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "玩法攻略", onBack = onBack)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "已练 ${highGuides.size} / 未练 ${zeroGuides.size}",
                color = Mute,
                fontSize = AzType.micro,
            )
            Spacer(Modifier.weight(1f))
            if (reordering) {
                TextButton(onClick = { persistOrder(emptyList()) }) {
                    Text("恢复默认", color = Mute, fontSize = AzType.caption)
                }
            }
            TextButton(onClick = { reordering = !reordering }) {
                Text(
                    if (reordering) "完成排序" else "调整顺序",
                    color = Red,
                    fontSize = AzType.caption,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (reordering) {
            Text(
                "点「⇈」移到最上面，或用上下箭头移动；顺序自动保存。",
                color = Mute,
                fontSize = AzType.micro,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (highGuides.isNotEmpty()) {
                item {
                    Text(
                        "已练 · 高星优先（★★★ → ★）",
                        color = Red,
                        fontSize = AzType.section,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                items(highGuides, key = { it.id }) { guide ->
                    val index = highGuides.indexOf(guide)
                    GuideCard(
                        guide = guide,
                        index = index,
                        total = highGuides.size,
                        reordering = reordering,
                        mastery = masteryOf(guide.id),
                        onOpen = { onOpen(guide) },
                        onSetMastery = { onSetMastery(guide.id, it) },
                        onMoveToTop = { moveToTop(true, index) },
                        onMove = { move(true, index, it) },
                    )
                }
            }
            if (zeroGuides.isNotEmpty()) {
                item {
                    Text(
                        "未练 · 零星（0★）",
                        color = Red,
                        fontSize = AzType.section,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(zeroGuides, key = { it.id }) { guide ->
                    val index = zeroGuides.indexOf(guide)
                    GuideCard(
                        guide = guide,
                        index = index,
                        total = zeroGuides.size,
                        reordering = reordering,
                        mastery = masteryOf(guide.id),
                        onOpen = { onOpen(guide) },
                        onSetMastery = { onSetMastery(guide.id, it) },
                        onMoveToTop = { moveToTop(false, index) },
                        onMove = { move(false, index, it) },
                    )
                }
            }
            item {
                Text(
                    "资料整理自 NGA、TapTap、VGTip、B 站等公开社区，含 11 月 30 日补丁前后的讨论，仅供参考。",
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
private fun GuideCard(
    guide: GuardGuide,
    index: Int,
    total: Int,
    reordering: Boolean,
    mastery: Int,
    onOpen: () -> Unit,
    onSetMastery: (Int) -> Unit,
    onMoveToTop: () -> Unit,
    onMove: (Int) -> Unit,
) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Line, AzCardShape)
            .clickable(enabled = !reordering) { onOpen() },
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = if (reordering) 6.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    guide.title,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(guide.tag, color = Red, fontSize = AzType.micro, maxLines = 1)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        guide.subtitle,
                        color = Mute,
                        fontSize = AzType.caption,
                        lineHeight = 15.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MasteryStars(level = mastery, onPick = onSetMastery)
                    Spacer(Modifier.width(8.dp))
                    Text(guide.period, color = Mute, fontSize = AzType.micro, maxLines = 1)
                }
            }
            if (reordering) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp),
                ) {
                    IconButton(
                        onClick = onMoveToTop,
                        enabled = index > 0,
                        modifier = Modifier.size(30.dp),
                    ) {
                        Text(
                            "⇈",
                            color = if (index > 0) Red else Mute,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(
                        onClick = { onMove(-1) },
                        enabled = index > 0,
                        modifier = Modifier.size(30.dp),
                    ) {
                        ThinArrow(
                            direction = 0,
                            tint = if (index > 0) Red else Mute,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { onMove(1) },
                        enabled = index < total - 1,
                        modifier = Modifier.size(30.dp),
                    ) {
                        ThinArrow(
                            direction = 1,
                            tint = if (index < total - 1) Red else Mute,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                ThinArrow(direction = 2, tint = Mute, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun GuideDetail(
    guide: GuardGuide,
    mastery: Int,
    onSetMastery: (Int) -> Unit,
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
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MasteryStars(level = mastery, onPick = onSetMastery)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("资料时间：${guide.period}", color = Mute, fontSize = AzType.caption)
                    }
                }
            }
            item { GuideSectionBlock("推荐策略", listOf(guide.strategy)) }
            item { GuideSectionBlock("操作步骤", guide.steps) }
            item { GuideSectionBlock("核心思路", guide.core) }
            item { GuideSectionBlock("关键干员", guide.operators) }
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

/** 细线箭头：0=上，1=下，2=右。用描边绘制，避免实心图标太粗。 */
@Composable
private fun ThinArrow(direction: Int, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.4.dp.toPx()
        when (direction) {
            0 -> { // 上
                drawLine(tint, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.5f, h * 0.34f), stroke)
                drawLine(tint, Offset(w * 0.5f, h * 0.34f), Offset(w * 0.82f, h * 0.68f), stroke)
            }
            1 -> { // 下
                drawLine(tint, Offset(w * 0.18f, h * 0.32f), Offset(w * 0.5f, h * 0.66f), stroke)
                drawLine(tint, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.82f, h * 0.32f), stroke)
            }
            else -> { // 右
                drawLine(tint, Offset(w * 0.34f, h * 0.18f), Offset(w * 0.68f, h * 0.5f), stroke)
                drawLine(tint, Offset(w * 0.68f, h * 0.5f), Offset(w * 0.34f, h * 0.82f), stroke)
            }
        }
    }
}

@Composable
private fun MasteryStars(level: Int, onPick: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("熟练度", color = Mute, fontSize = AzType.micro)
        Spacer(Modifier.width(8.dp))
        (1..3).forEach { star ->
            Text(
                text = if (star <= level) "★" else "☆",
                color = if (star <= level) Red else Mute,
                fontSize = 19.sp,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .clickable {
                        // 点已点亮的最高星则清除标记，回落到默认熟练度。
                        onPick(if (star == level) 0 else star)
                    },
            )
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
