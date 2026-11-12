package com.qyan.aznews.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme
import com.qyan.aznews.rogue.RogueThemes
import com.qyan.aznews.ui.theme.Card
import com.qyan.aznews.ui.theme.Ink
import com.qyan.aznews.ui.theme.Line
import com.qyan.aznews.ui.theme.Mute
import com.qyan.aznews.ui.theme.Red

@Composable
fun RogueScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("aznews", Context.MODE_PRIVATE)
    var showCompare by rememberSaveable { mutableStateOf(false) }
    var themeId by rememberSaveable { mutableStateOf<String?>(null) }
    var endingIndex by rememberSaveable { mutableIntStateOf(-1) }

    val theme = themeId?.let { RogueThemes.byId(it) }
    when {
        showCompare -> {
            ThemeCompare(
                onBack = { showCompare = false },
                onOpenTheme = { id ->
                    showCompare = false
                    endingIndex = -1
                    prefs.edit().putString(KEY_LAST_THEME, id).apply()
                    themeId = id
                },
            )
        }
        theme != null && endingIndex >= 0 && endingIndex < theme.endings.size -> {
            EndingDetail(
                theme = theme,
                ending = theme.endings[endingIndex],
                onBack = { endingIndex = -1 },
            )
        }
        theme != null -> {
            ThemeHub(
                theme = theme,
                onBack = { themeId = null },
                onOpenEnding = { index ->
                    prefs.edit().putString(KEY_LAST_THEME, theme.id).apply()
                    endingIndex = index
                },
            )
        }
        else -> {
            ThemeList(
                lastThemeId = prefs.getString(KEY_LAST_THEME, null),
                onBack = onBack,
                onOpenCompare = { showCompare = true },
                onOpen = { id ->
                    prefs.edit().putString(KEY_LAST_THEME, id).apply()
                    endingIndex = -1
                    themeId = id
                },
            )
        }
    }
}

@Composable
private fun ThemeList(
    lastThemeId: String?,
    onBack: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpen: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink("工具箱", onBack)
        Text("肉鸽攻略", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "集成战略主题一览。可先看主题对照，再进机制与结局攻略。",
            color = Mute,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            color = Card,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Line, RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenCompare),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("主题对照", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "按上线顺序：官方名、俗称、特色机制一览。",
                    color = Mute,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        RogueThemes.all.forEach { theme ->
            Surface(
                color = Card,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .clickable { onOpen(theme.id) },
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "#${theme.order}",
                        color = Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                theme.shortName,
                                color = Ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (theme.isCurrent) {
                                Spacer(Modifier.width(8.dp))
                                Text("当前", color = Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(theme.fullName, color = Mute, fontSize = 13.sp, lineHeight = 18.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(theme.nickname, color = Mute, fontSize = 12.sp)
                        if (theme.id == lastThemeId) {
                            Spacer(Modifier.height(4.dp))
                            Text("上次打开", color = Mute, fontSize = 12.sp)
                        }
                    }
                    Text(
                        "${theme.endings.size} 结局",
                        color = Mute,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        Text(
            "对照资料整理自公开主题年表；攻略正文为社区常见说法汇总，可随时改。",
            color = Mute,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp),
        )
    }
}

@Composable
private fun ThemeCompare(
    onBack: () -> Unit,
    onOpenTheme: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink("主题列表", onBack)
        Text("主题对照", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "截至目前上线的集成战略主题，按上线顺序排列。点卡片可进入该主题详情。",
            color = Mute,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(18.dp))
        RogueThemes.byOrder.forEach { theme ->
            Surface(
                color = Card,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .clickable { onOpenTheme(theme.id) },
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "#${theme.order}",
                            color = Red,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            theme.fullName,
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (theme.isCurrent) {
                            Text("当前", color = Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("俗称", color = Mute, fontSize = 12.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(theme.nickname, color = Ink, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("特色机制", color = Mute, fontSize = 12.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(theme.feature, color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
                }
            }
        }
        Text(
            "资料来源：公开主题对照表（docs/ArkNight）。最新主题以游戏内为准。",
            color = Mute,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp),
        )
    }
}

@Composable
private fun ThemeHub(
    theme: RogueTheme,
    onBack: () -> Unit,
    onOpenEnding: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink("主题列表", onBack)
        if (theme.isCurrent) {
            Text("当前主题", color = Red, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
        }
        Text("#${theme.order}  ${theme.shortName}", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(theme.fullName, color = Mute, fontSize = 14.sp)
        Spacer(Modifier.height(2.dp))
        Text(theme.nickname, color = Mute, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Text(theme.blurb, color = Ink, fontSize = 15.sp, lineHeight = 24.sp)
        Spacer(Modifier.height(12.dp))
        Text(theme.feature, color = Mute, fontSize = 14.sp, lineHeight = 22.sp)
        Spacer(Modifier.height(20.dp))

        SectionTitle("机制要点")
        BulletBlock(theme.mechanics)
        Spacer(Modifier.height(18.dp))

        SectionTitle("强力 / 稳定干员倾向")
        BulletBlock(theme.operators)
        Spacer(Modifier.height(18.dp))

        SectionTitle("稳定选择")
        BulletBlock(theme.stablePicks)
        Spacer(Modifier.height(22.dp))

        SectionTitle("结局")
        Spacer(Modifier.height(8.dp))
        theme.endings.forEachIndexed { index, ending ->
            Surface(
                color = Card,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .clickable { onOpenEnding(index) },
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "%02d".format(index + 1),
                        color = Red,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Column(Modifier.padding(start = 14.dp).weight(1f)) {
                        Text(ending.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (ending.guide != null) "含攻略" else "攻略待补充",
                            color = Mute,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EndingDetail(
    theme: RogueTheme,
    ending: RogueEnding,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        BackLink(theme.shortName, onBack)
        Text(theme.fullName, color = Mute, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text(ending.name, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))

        SectionTitle("解锁步骤")
        BulletBlock(ending.unlockSteps)
        Spacer(Modifier.height(18.dp))

        if (ending.easeEvents.isNotEmpty()) {
            SectionTitle("降低难度 / 注意")
            BulletBlock(ending.easeEvents)
            Spacer(Modifier.height(18.dp))
        }

        SectionTitle("结局攻略")
        val guide = ending.guide
        if (guide == null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "攻略待补充。可先按上方解锁步骤推进；有稳定阵容后再改对应主题内容文件。",
                color = Mute,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        } else {
            GuideBlocks(guide)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GuideBlocks(guide: EndingGuide) {
    Spacer(Modifier.height(10.dp))
    Text("推荐干员倾向", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    BulletBlock(guide.operators)
    Spacer(Modifier.height(14.dp))
    Text("稳定选择", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    BulletBlock(guide.stableChoices)
    Spacer(Modifier.height(14.dp))
    Text("提示", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    BulletBlock(guide.tips)
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun BulletBlock(items: List<String>) {
    Spacer(Modifier.height(8.dp))
    items.forEach { item ->
        Row(Modifier.padding(bottom = 8.dp)) {
            Text("·", color = Red, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text(item, color = Ink, fontSize = 15.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BackLink(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "返回$label",
            tint = Red,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(label, color = Red, fontSize = 14.sp)
    }
}

private const val KEY_LAST_THEME = "rogue_last_theme"
