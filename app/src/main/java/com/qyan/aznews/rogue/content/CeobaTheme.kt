package com.qyan.aznews.rogue.content

import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme

/**
 * 集成战略 #1。首版为结构 + 社区常见说法汇总，可随时改。
 */
object CeobaTheme {
    val theme = RogueTheme(
        id = "ceoba",
        order = 1,
        shortName = "灰蕈",
        nickname = "小刻肉鸽",
        fullName = "刻俄柏的灰蕈迷境",
        feature = "首次限时推出；奠定后续模式的基础框架。",
        blurb = "最早的集成战略主题，奠定希望招募与收藏品构筑框架；内容相对精简，适合先熟悉肉鸽流程。",
        mechanics = listOf(
            "基础希望系统：用希望消耗招募与晋升干员。",
            "收藏品构筑：战斗与事件掉落遗物，影响后续强度。",
            "多结局分支：通过特定事件与关卡进入不同终局。",
            "限时主题出身：机制比后续主题少，但仍可当作入门练习。",
        ),
        operators = listOf(
            "高台输出与群奶：保证中后期稳定清场。",
            "阻挡与减费干员：前期过渡更稳。",
            "有范围伤害或对精英特攻的干员，应对终局 Boss 更轻松。",
        ),
        stablePicks = listOf(
            "优先保证一条可重复的输出轴，再补治疗与控制。",
            "不期而遇优先拿能立刻提升战力的收藏品。",
            "第一次游玩先冲一结局熟悉节点与希望规划。",
        ),
        endings = listOf(
            RogueEnding(
                name = "迷尘幻梦",
                unlockSteps = listOf(
                    "正常推进至最终层。",
                    "击败最终 Boss「锈锤战士」即可进入本结局。",
                ),
                easeEvents = listOf("无额外结局藏品要求，属于默认终局。"),
                guide = EndingGuide(
                    operators = listOf("常规高台输出 + 治疗即可稳定通关。"),
                    stableChoices = listOf("按希望节奏精二核心输出，商店优先补关键战力。"),
                    tips = listOf("当作熟悉肉鸽节奏的练习局，不必硬冲高难。"),
                ),
            ),
            RogueEnding(
                name = "茫然行者",
                unlockSteps = listOf(
                    "触发「寒灾」相关结局路线。",
                    "击败对应最终 Boss「寒灾」。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "归于荒野",
                unlockSteps = listOf(
                    "触发「墓碑」相关结局路线。",
                    "击败对应最终 Boss「墓碑」。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
        ),
    )
}
