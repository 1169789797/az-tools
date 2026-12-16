package com.qyan.aznews.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.guard.BadStrategy
import com.qyan.aznews.guard.CovenantStack
import com.qyan.aznews.guard.GuardBadStrategies
import com.qyan.aznews.guard.BondEquip
import com.qyan.aznews.guard.BondLayerEquip
import com.qyan.aznews.guard.GuardEquipment
import com.qyan.aznews.guard.OperatorEquip
import com.qyan.aznews.guard.SpecialEquip
import com.qyan.aznews.guard.GuardCatalog
import com.qyan.aznews.guard.CovenantGuideEntry
import com.qyan.aznews.guard.GuardGuide
import com.qyan.aznews.guard.GuardGuides
import com.qyan.aznews.guard.GuardGuideIndex
import com.qyan.aznews.guard.GuardOperator
import com.qyan.aznews.guard.GuardStacks
import com.qyan.aznews.guard.GuardStrategyIcons
import com.qyan.aznews.guard.StrategyGuideEntry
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
    var selectedStackId by rememberSaveable { mutableStateOf<String?>(null) }

    // 我的收藏：独立 SharedPreferences 文件持久化，App 升级不会丢失（不随版本数据重置）。
    val context = LocalContext.current
    val favPrefs = context.getSharedPreferences("aznews_guard_favorites", Context.MODE_PRIVATE)
    var favoriteRaw by rememberSaveable {
        mutableStateOf(favPrefs.getString("ids", "").orEmpty())
    }

    fun favoriteIds(): Set<String> = favoriteRaw.split(",").filter { it.isNotBlank() }.toSet()

    fun isFavorite(id: String): Boolean = id in favoriteIds()

    fun toggleFavorite(id: String) {
        val set = favoriteIds().toMutableSet()
        if (!set.add(id)) set.remove(id)
        val joined = set.joinToString(",")
        favoriteRaw = joined
        favPrefs.edit().putString("ids", joined).apply()
    }

    val selected = selectedId?.let { id -> GuardCatalog.operators.find { it.id == id } }
    val selectedGuide = selectedGuideId?.let { id -> GuardGuides.all.find { it.id == id } }
    val selectedStack = selectedStackId?.let { id -> GuardStacks.all.find { it.id == id } }

    when {
        selectedStack != null -> {
            StackDetail(stack = selectedStack, onBack = { selectedStackId = null })
        }
        tab == "equipment" -> {
            EquipmentScreen(onBack = { tab = "home" })
        }
        tab == "stacks" -> {
            StackList(
                onBack = { tab = "home" },
                onOpen = { selectedStackId = it.id },
            )
        }
        tab == "avoid" -> {
            BadStrategyList(onBack = { tab = "home" })
        }
        selectedGuide != null -> {
            GuideDetail(
                guide = selectedGuide,
                favorite = isFavorite(selectedGuide.id),
                onToggleFavorite = { toggleFavorite(selectedGuide.id) },
                onBack = { selectedGuideId = null },
            )
        }
        tab == "favorites" -> {
            FavoriteList(
                onBack = { tab = "home" },
                favorites = favoriteIds(),
                onOpen = { selectedGuideId = it.id },
                onToggleFavorite = { toggleFavorite(it) },
            )
        }
        tab == "guides" -> {
            GuideList(
                onBack = { tab = "home" },
                onOpen = { selectedGuideId = it.id },
                favoriteIds = favoriteIds(),
                onToggleFavorite = { toggleFavorite(it) },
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
                onOpenStacks = { tab = "stacks" },
                onOpenFavorites = { tab = "favorites" },
                onOpenAvoid = { tab = "avoid" },
                onOpenEquipment = { tab = "equipment" },
            )
        }
    }
}

@Composable
private fun GuardHome(
    onBack: () -> Unit,
    onOpenOperators: () -> Unit,
    onOpenGuides: () -> Unit,
    onOpenStacks: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAvoid: () -> Unit,
    onOpenEquipment: () -> Unit,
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
        AzPageHint("${GuardCatalog.SUBTITLE} · 可查干员数据、盟约叠层速查与三期实战攻略。")
        Spacer(Modifier.height(16.dp))

        HomeEntry(
            title = "盟约叠层",
            subtitle = "10 大核心盟约 · 叠层干员与手法速查",
            desc = "按盟约快速查看谁叠层、怎么叠、哪些不用堆，想玩哪个一目了然。",
            onClick = onOpenStacks,
        )
        HomeEntry(
            title = "我的收藏",
            subtitle = "单独收藏列表 · 存本机不随 App 升级丢失",
            desc = "收藏喜欢的攻略，随时快速回看。",
            onClick = onOpenFavorites,
        )
        HomeEntry(
            title = "干员数据",
            subtitle = "共 ${GuardCatalog.operators.size} 名，按盟约、等阶筛选",
            desc = "查看特质类型、初始与精锐效果，以及职业、技能、售价。",
            onClick = onOpenOperators,
        )
        HomeEntry(
            title = "玩法攻略",
            subtitle = "共 ${GuardGuides.all.size} 套 · 可按盟约/策略速查，附社区来源",
            desc = "2026-11 ~ 2026-12 社区资料整理，含核心思路、操作步骤与来源链接。",
            onClick = onOpenGuides,
        )
        HomeEntry(
            title = "装备图鉴",
            subtitle = "转职装 · 层数装 · 专武组合 · 干员适配",
            desc = "哪些装配转职球能转盟约、哪些直接加层、专武组合和关键干员带什么，一页查全。",
            onClick = onOpenEquipment,
        )
        HomeEntry(
            title = "避坑指南",
            subtitle = "社区差评策略 · 与攻略分开，单独看",
            desc = "哪些套路不推荐玩、哪些是用法误区，并标出 12-02 补丁后已改善的旧差评。",
            onClick = onOpenAvoid,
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
private fun StackList(
    onBack: () -> Unit,
    onOpen: (CovenantStack) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "盟约叠层", onBack = onBack)
        AzPageHint("10 大核心盟约的叠层干员与手法速查。层数与强度随版本变动，以游戏内实际数据为准。")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GuardStacks.all, key = { it.id }) { stack ->
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape)
                        .clickable { onOpen(stack) },
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stack.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(3.dp))
                            Text(stack.tag, color = Red, fontSize = AzType.micro)
                            Spacer(Modifier.height(4.dp))
                            Text(stack.mechanic, color = Mute, fontSize = AzType.caption, lineHeight = 16.sp)
                        }
                        ThinArrow(direction = 2, tint = Mute, modifier = Modifier.size(16.dp))
                    }
                }
            }
            item {
                Text(
                    "叠层手法来自社区实测整理，干员名与效果以第三期数据为准；随补丁变动，请以游戏内为准。",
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
private fun StackDetail(
    stack: CovenantStack,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = stack.name, onBack = onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text(stack.tag, color = Red, fontSize = AzType.micro, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(stack.mechanic, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(stack.summary, color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
            item { StackSectionTitle("核心叠层干员") }
            item {
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        stack.operators.forEachIndexed { index, op ->
                            if (index > 0) Spacer(Modifier.height(10.dp))
                            Row {
                                Text(
                                    "${op.tier}阶",
                                    color = if (op.core) Red else Mute,
                                    fontSize = AzType.micro,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(30.dp),
                                )
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            op.name,
                                            color = Ink,
                                            fontSize = 14.sp,
                                            fontWeight = if (op.core) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                        if (op.core) {
                                            Spacer(Modifier.width(6.dp))
                                            Text("核心", color = Red, fontSize = AzType.micro)
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(op.effect, color = Mute, fontSize = AzType.caption, lineHeight = 17.sp)
                                }
                            }
                        }
                    }
                }
            }
            item { StackSectionTitle("分阶段手法") }
            items(stack.phases) { phase ->
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(phase.title, color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(phase.detail, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                }
            }
            item { StackSectionTitle("不用堆 / 注意") }
            item {
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        stack.skip.forEachIndexed { index, text ->
                            if (index > 0) Spacer(Modifier.height(8.dp))
                            Row {
                                Text("·", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text(text, color = Ink, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            if (stack.faq.isNotEmpty()) {
                item { StackSectionTitle("常见疑问") }
                items(stack.faq, key = { it.question }) { faq ->
                    Surface(
                        color = Card,
                        shape = AzCardShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Line, AzCardShape),
                    ) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(faq.question, color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(faq.answer, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }
            item { StackSectionTitle("资料来源") }
            item {
                Column {
                    stack.sources.forEach { (label, url) ->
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
private fun StackSectionTitle(title: String) {
    Text(title, color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold)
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
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var orderRaw by rememberSaveable {
        mutableStateOf(prefs.getString("guard_guide_order", "").orEmpty())
    }
    var reordering by rememberSaveable { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf("all") } // all / covenant / strategy

    fun persistOrder(ids: List<String>) {
        val joined = ids.joinToString(",")
        orderRaw = joined
        prefs.edit().putString("guard_guide_order", joined).apply()
    }

    val savedIds = orderRaw.split(",").filter { it.isNotBlank() }
    val guides = GuardGuides.ordered(savedIds)

    fun move(index: Int, delta: Int) {
        val target = index + delta
        if (target !in guides.indices) return
        val mutable = guides.toMutableList()
        mutable.add(target, mutable.removeAt(index))
        persistOrder(mutable.map { it.id })
    }

    fun moveToTop(index: Int) {
        if (index <= 0) return
        val mutable = guides.toMutableList()
        mutable.add(0, mutable.removeAt(index))
        persistOrder(mutable.map { it.id })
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
            listOf("all" to "全部攻略", "covenant" to "按盟约", "strategy" to "按策略").forEach { (key, label) ->
                FilterChip(
                    selected = view == key,
                    onClick = { view = key },
                    label = { Text(label, fontSize = AzType.caption) },
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }
        if (view == "all") {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("共 ${guides.size} 套 · 收藏 ${favoriteIds.size} 套", color = Mute, fontSize = AzType.micro)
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
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (view) {
                "covenant" -> {
                    item { Text("按盟约：盟约怎么玩 + 最多 3 套推荐策略", color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold) }
                    items(GuardGuideIndex.byCovenant, key = { it.covenant }) { entry ->
                        CovenantGuideCard(entry = entry, onOpen = onOpen)
                    }
                }
                "strategy" -> {
                    item {
                        Surface(color = Card, shape = AzCardShape, modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape)) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text("通用策略（多数盟约都能配，不逐个列入）", color = Red, fontSize = AzType.body, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                GuardGuideIndex.universalStrategies.forEach {
                                    Text("· $it", color = Ink, fontSize = AzType.caption, lineHeight = 18.sp)
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                    items(GuardGuideIndex.byStrategy, key = { it.strategy }) { entry ->
                        StrategyGuideCard(entry = entry, onOpen = onOpen)
                    }
                }
                else -> {
                    items(guides, key = { it.id }) { guide ->
                        val index = guides.indexOf(guide)
                        GuideCard(
                            guide = guide,
                            index = index,
                            total = guides.size,
                            reordering = reordering,
                            favorite = guide.id in favoriteIds,
                            onOpen = { onOpen(guide) },
                            onToggleFavorite = { onToggleFavorite(guide.id) },
                            onMoveToTop = { moveToTop(index) },
                            onMove = { move(index, it) },
                        )
                    }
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
private fun CovenantGuideCard(entry: CovenantGuideEntry, onOpen: (GuardGuide) -> Unit) {
    Surface(color = Card, shape = AzCardShape, modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape)) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(entry.covenant, color = Red, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(entry.how, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(10.dp))
            Text("推荐策略（${entry.guideIds.size}）", color = Mute, fontSize = AzType.micro)
            Spacer(Modifier.height(4.dp))
            entry.guideIds.mapNotNull { id -> GuardGuides.all.find { it.id == id } }.forEach { guide ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpen(guide) }.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StrategyIcon(guideId = guide.id, size = 26)
                    Spacer(Modifier.width(7.dp))
                    Text(guide.title, color = Ink, fontSize = AzType.body, modifier = Modifier.weight(1f))
                    ThinArrow(direction = 2, tint = Mute, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun StrategyGuideCard(entry: StrategyGuideEntry, onOpen: (GuardGuide) -> Unit) {
    Surface(color = Card, shape = AzCardShape, modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape)) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StrategyIcon(strategyName = entry.strategy, size = 40)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.strategy, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("适合：${entry.covenants}", color = Mute, fontSize = AzType.caption, lineHeight = 18.sp)
                }
            }
            val guide = entry.guideId?.let { id -> GuardGuides.all.find { it.id == id } }
            if (guide != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().clickable { onOpen(guide) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("查看攻略：${guide.title}", color = Red, fontSize = AzType.body, modifier = Modifier.weight(1f))
                    ThinArrow(direction = 2, tint = Mute, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun FavoriteList(
    onBack: () -> Unit,
    favorites: Set<String>,
    onOpen: (GuardGuide) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val guides = GuardGuides.ordered(favorites.toList())
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "我的收藏", onBack = onBack)
        Text("共 ${guides.size} 套 · 收藏存本机，升级 App 不会丢失", color = Mute, fontSize = AzType.micro)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (guides.isEmpty()) {
                item { Text("还没有收藏，去攻略列表点星标收藏吧。", color = Mute, fontSize = AzType.body) }
            }
            items(guides, key = { it.id }) { guide ->
                GuideCard(
                    guide = guide,
                    index = 0,
                    total = 1,
                    reordering = false,
                    favorite = true,
                    onOpen = { onOpen(guide) },
                    onToggleFavorite = { onToggleFavorite(guide.id) },
                    onMoveToTop = {},
                    onMove = {},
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
    favorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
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
            StrategyIcon(guideId = guide.id, size = 38)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(guide.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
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
                Text(guide.period, color = Mute, fontSize = AzType.micro, maxLines = 1)
            }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                Text(if (favorite) "★" else "☆", color = if (favorite) Red else Mute, fontSize = 20.sp)
            }
            if (reordering) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp),
                ) {
                    IconButton(onClick = onMoveToTop, enabled = index > 0, modifier = Modifier.size(30.dp)) {
                        Text("⇈", color = if (index > 0) Red else Mute, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onMove(-1) }, enabled = index > 0, modifier = Modifier.size(30.dp)) {
                        ThinArrow(direction = 0, tint = if (index > 0) Red else Mute, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onMove(1) }, enabled = index < total - 1, modifier = Modifier.size(30.dp)) {
                        ThinArrow(direction = 1, tint = if (index < total - 1) Red else Mute, modifier = Modifier.size(18.dp))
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
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StrategyIcon(guideId = guide.id, size = 44)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(guide.tag, color = Red, fontSize = AzType.micro, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(guide.subtitle, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(guide.summary, color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier.fillMaxWidth().clickable { onToggleFavorite() },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (favorite) "★ 已收藏（点此取消）" else "☆ 收藏这套攻略",
                                color = if (favorite) Red else Mute,
                                fontSize = AzType.body,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("资料时间：${guide.period}", color = Mute, fontSize = AzType.caption)
                    }
                }
            }
            item { GuideSectionBlock("推荐策略", listOf(guide.strategy)) }
            item { GuideSectionBlock("升级节奏 · 各本找谁", guide.leveling) }
            item { GuideSectionBlock("操作步骤", guide.steps) }
            item { GuideSectionBlock("核心思路", guide.core) }
            item { GuideSectionBlock("关键干员", guide.operators) }
            if (guide.equipment.isNotEmpty()) {
                item { GuideSectionBlock("装备推荐", guide.equipment) }
            }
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

/** 策略头像图标：根据攻略 id 或策略名取官方 band 图标，取不到则不占位。 */
@Composable
private fun StrategyIcon(guideId: String? = null, strategyName: String? = null, size: Int = 34) {
    val res = guideId?.let { GuardStrategyIcons.forGuide(it) }
        ?: strategyName?.let { GuardStrategyIcons.forStrategy(it) }
    if (res != null) {
        Image(
            painter = painterResource(id = res),
            contentDescription = null,
            modifier = Modifier.size(size.dp),
        )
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

/** 装备图鉴：独立页面，三块内容用切换标签分开。 */
@Composable
private fun EquipmentScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var view by rememberSaveable { mutableStateOf("bond") } // bond / layer / special / operator
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "装备图鉴", onBack = onBack)
        Row(Modifier.fillMaxWidth()) {
            listOf("bond" to "转职装", "layer" to "层数装", "special" to "专武/组合", "operator" to "干员适配").forEach { (key, label) ->
                FilterChip(
                    selected = view == key,
                    onClick = { view = key },
                    label = { Text(label, fontSize = AzType.caption) },
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (view) {
                "bond" -> {
                    item {
                        Surface(
                            color = Card,
                            shape = AzCardShape,
                            modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text("怎么转盟约（配转职球）", color = Red, fontSize = AzType.body, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(GuardEquipment.MORPH_NOTE, color = Ink, fontSize = 13.sp, lineHeight = 20.sp)
                            }
                        }
                    }
                    item {
                        Text(
                            "转职装（${GuardEquipment.bondEquips.size} 件 / ${GuardEquipment.bondEquips.map { it.bond }.distinct().size} 类）·「转职球 + 下列任一装备」才开盟约户口",
                            color = Red,
                            fontSize = AzType.section,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    val groups = GuardEquipment.bondEquips
                        .groupBy { it.group.ifBlank { it.name } }
                        .map { (name, members) -> name to members }
                    items(groups, key = { it.first }) { (name, members) ->
                        if (members.size == 1) {
                            BondEquipCard(members.first())
                        } else {
                            BondEquipGroupCard(name, members)
                        }
                    }
                }
                "layer" -> {
                    item {
                        Text(
                            "直接加层装备（${GuardEquipment.bondLayerEquips.size}）· 不走转职球，和转职装不是一回事",
                            color = Red,
                            fontSize = AzType.section,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(GuardEquipment.bondLayerEquips, key = { it.name }) { eq -> BondLayerEquipCard(eq) }
                }
                "special" -> {
                    item {
                        Text(
                            "专武 / 两件组合装（${GuardEquipment.specialEquips.size}）",
                            color = Red,
                            fontSize = AzType.section,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(GuardEquipment.specialEquips, key = { it.name }) { eq -> SpecialEquipCard(eq) }
                }
                else -> {
                    item {
                        Text(
                            "关键干员适配装备（${GuardEquipment.operatorEquips.size}）· 社区实战共识，版本敏感",
                            color = Red,
                            fontSize = AzType.section,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(GuardEquipment.operatorEquips, key = { it.operator }) { eq -> OperatorEquipCard(eq) }
                }
            }
            item {
                Column {
                    Spacer(Modifier.height(4.dp))
                    Text("资料来源", color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    GuardEquipment.sources.forEach { (label, url) ->
                        if (url.isNotBlank()) {
                            Text(
                                text = "· $label",
                                color = Red,
                                fontSize = AzType.caption,
                                lineHeight = 19.sp,
                                modifier = Modifier.clickable {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                            )
                        } else {
                            Text("· $label", color = Mute, fontSize = AzType.caption, lineHeight = 19.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                    }
                    Text(
                        "装备数据以游戏内为准；同名 2 件自动合成进阶（金），被替换的装备会销毁。",
                        color = Mute,
                        fontSize = AzType.caption,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BondEquipCard(eq: BondEquip) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(eq.icon), contentDescription = eq.name, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Text(eq.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Surface(color = Red.copy(alpha = 0.14f), shape = AzCardShape) {
                    Text("转【${eq.bond}】", color = Red, fontSize = AzType.micro, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("${eq.tier} 阶 · ${eq.price} 费", color = Mute, fontSize = AzType.micro)
            Spacer(Modifier.height(4.dp))
            Text(eq.effect, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            if (eq.note.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(eq.note, color = Red, fontSize = AzType.caption, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun BondEquipGroupCard(name: String, members: List<BondEquip>) {
    val first = members.first()
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(first.icon), contentDescription = name, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Text(name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Surface(color = Red.copy(alpha = 0.14f), shape = AzCardShape) {
                    Text("转【${first.bond}】", color = Red, fontSize = AzType.micro, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${members.minOf { it.tier }}~${members.maxOf { it.tier }} 阶 · " +
                    "${members.minOf { it.price }}~${members.maxOf { it.price }} 费 · 共 ${members.size} 件",
                color = Mute,
                fontSize = AzType.micro,
            )
            if (name == GuardEquipment.HAMMER_GROUP) {
                Spacer(Modifier.height(5.dp))
                Text(GuardEquipment.HAMMER_NOTE, color = Red, fontSize = AzType.caption, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(8.dp))
            members.forEach { member ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(member.icon), contentDescription = member.name, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${member.name}  T${member.tier}", color = Ink, fontSize = AzType.caption, modifier = Modifier.weight(1f))
                }
                Text(
                    member.effect,
                    color = Mute,
                    fontSize = AzType.micro,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(start = 32.dp),
                )
                Spacer(Modifier.height(5.dp))
            }
            members.firstOrNull { it.note.isNotBlank() }?.let { special ->
                Spacer(Modifier.height(2.dp))
                Text(special.note, color = Red, fontSize = AzType.caption, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun BondLayerEquipCard(eq: BondLayerEquip) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(eq.icon), contentDescription = eq.name, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Text(eq.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Surface(color = Mute.copy(alpha = 0.16f), shape = AzCardShape) {
                    Text("直接加层", color = Mute, fontSize = AzType.micro, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("${eq.tier} 阶 · ${eq.price} 费 · ${eq.bond}", color = Mute, fontSize = AzType.micro)
            Spacer(Modifier.height(4.dp))
            Text(eq.effect, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(5.dp))
            Text("不走转职球：直接给层数，不是转盟约户口。", color = Red, fontSize = AzType.caption, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun SpecialEquipCard(eq: SpecialEquip) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(eq.icon), contentDescription = eq.name, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Text(eq.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(eq.kind, color = Red, fontSize = AzType.micro)
            }
            Spacer(Modifier.height(5.dp))
            Text("${eq.tier} 阶 · ${eq.price} 费", color = Mute, fontSize = AzType.micro)
            Spacer(Modifier.height(5.dp))
            Text(eq.effect, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(7.dp))
            Text("用法：" + eq.note, color = Mute, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun OperatorEquipCard(eq: OperatorEquip) {
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (eq.icon != null) {
                    Image(painterResource(eq.icon), contentDescription = eq.operator, modifier = Modifier.size(38.dp))
                    Spacer(Modifier.width(10.dp))
                }
                Text(eq.operator, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(eq.role, color = Red, fontSize = AzType.micro)
            }
            Spacer(Modifier.height(8.dp))
            Text("首选：${eq.best.joinToString("、")}", color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            if (eq.alt.isNotEmpty() && eq.alt[0] != "—") {
                Spacer(Modifier.height(4.dp))
                Text("备选：${eq.alt.joinToString("、")}", color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            }
            if (eq.avoid.isNotEmpty() && eq.avoid[0] != "—") {
                Spacer(Modifier.height(4.dp))
                Text("别带：${eq.avoid.joinToString("、")}", color = Red, fontSize = 13.sp, lineHeight = 19.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text(eq.note, color = Mute, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

/** 避坑指南：独立列表，不混入攻略与速查索引。 */
@Composable
private fun BadStrategyList(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        AzTopBar(title = "避坑指南", onBack = onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Surface(
                    color = Card,
                    shape = AzCardShape,
                    modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text("先说清楚", color = Red, fontSize = AzType.section, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        GuardBadStrategies.generalNotes.forEach { note ->
                            Row {
                                Text("·", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text(note, color = Ink, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
            item {
                Text(
                    "不推荐 · 补丁后仍成立（${GuardBadStrategies.stillBad.size}）",
                    color = Red,
                    fontSize = AzType.section,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            items(GuardBadStrategies.stillBad, key = { it.id }) { BadStrategyCard(it) }
            item {
                Text(
                    "旧差评已过时 · 12-02 已改善（${GuardBadStrategies.improved.size}）",
                    color = Red,
                    fontSize = AzType.section,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            items(GuardBadStrategies.improved, key = { it.id }) { BadStrategyCard(it) }
            item {
                Text(
                    "常见误区 · 策略本身不差（${GuardBadStrategies.misuses.size}）",
                    color = Red,
                    fontSize = AzType.section,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            items(GuardBadStrategies.misuses, key = { it.id }) { BadStrategyCard(it) }
            item {
                Text(
                    "以上整理自社区主观评价，版本敏感；补丁或 ban 位变化后请以游戏内实际体验为准。",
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
private fun BadStrategyCard(item: BadStrategy) {
    val context = LocalContext.current
    Surface(
        color = Card,
        shape = AzCardShape,
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, AzCardShape),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StrategyIcon(strategyName = item.name, size = 36)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.verdict, color = Red, fontSize = AzType.micro, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text(item.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.summary, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(10.dp))
            Text("为什么", color = Red, fontSize = AzType.micro, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            item.problems.forEach { problem ->
                Row {
                    Text("·", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text(problem, color = Ink, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }
            if (item.patchNote != null) {
                Spacer(Modifier.height(4.dp))
                Text("补丁变化：${item.patchNote}", color = Red, fontSize = AzType.caption, lineHeight = 19.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text("建议：${item.alternative}", color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(10.dp))
            Text("社区来源", color = Mute, fontSize = AzType.micro)
            item.sources.forEach { (label, url) ->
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
                        .padding(vertical = 3.dp),
                )
            }
        }
    }
}
