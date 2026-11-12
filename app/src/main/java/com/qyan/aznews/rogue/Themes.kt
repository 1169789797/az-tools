package com.qyan.aznews.rogue

import com.qyan.aznews.rogue.content.CeobaTheme
import com.qyan.aznews.rogue.content.HeiliuTheme
import com.qyan.aznews.rogue.content.JieyuanTheme
import com.qyan.aznews.rogue.content.MizukiTheme
import com.qyan.aznews.rogue.content.PhantomTheme
import com.qyan.aznews.rogue.content.SamiTheme
import com.qyan.aznews.rogue.content.SarkazTheme

/**
 * 集成战略主题注册表。主题列表把当前主题排到最前；对照表按官方序号。
 */
object RogueThemes {
    private val registered = listOf(
        CeobaTheme.theme,
        PhantomTheme.theme,
        MizukiTheme.theme,
        SamiTheme.theme,
        SarkazTheme.theme,
        JieyuanTheme.theme,
        HeiliuTheme.theme,
    )

    /** 工具箱入口列表：当前主题置顶，其余按官方序号。 */
    val all: List<RogueTheme>
        get() = registered.sortedWith(
            compareByDescending<RogueTheme> { it.isCurrent }.thenBy { it.order },
        )

    /** 对照表：严格按 #1 … #N。 */
    val byOrder: List<RogueTheme>
        get() = registered.sortedBy { it.order }

    fun byId(id: String): RogueTheme? = registered.find { it.id == id }
}
