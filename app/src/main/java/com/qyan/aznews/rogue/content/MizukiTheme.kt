package com.qyan.aznews.rogue.content

import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme

/**
 * 集成战略 #3。首版为结构 + 社区常见说法汇总，可随时改。
 */
object MizukiTheme {
    val theme = RogueTheme(
        id = "mizuki",
        order = 3,
        shortName = "水月",
        nickname = "水月肉鸽",
        fullName = "水月与深蓝之树",
        feature = "引入「骰子」机制与影响剧情走向的「灯火」动态系统。",
        blurb = "引入灯火与骰子；结局与灯火值、深蓝相关藏品强绑定。",
        mechanics = listOf(
            "灯火：战斗与事件会改变灯火，影响路线与结局。",
            "骰子：部分事件可用骰子判定，成功拿收益、失败有代价。",
            "认知塑造：永久天赋树，替代早期筹备思路。",
            "追忆映射：可额外以希望招募映射相关干员。",
        ),
        operators = listOf(
            "对海嗣 / 高防敌人友好的法伤或真伤输出。",
            "能稳定处理骑士与深蓝 Boss 机制的控场与治疗。",
            "减费与快速部署，方便应对突发高强度波次。",
        ),
        stablePicks = listOf(
            "先摸清灯火增减来源，再决定冲哪条结局。",
            "骰子判定前尽量抬高成功率或准备好失败后果。",
            "商店与希望优先服务本局核心输出。",
        ),
        endings = listOf(
            RogueEnding(
                name = "平凡即是喜乐",
                unlockSteps = listOf(
                    "未推进更高结局藏品链时，击败对应终局 Boss（偏执泡影等）。",
                ),
                easeEvents = listOf("默认向结局，适合熟悉灯火节奏。"),
                guide = EndingGuide(
                    operators = listOf("常规输出 + 治疗即可稳定通关。"),
                    stableChoices = listOf("控制灯火，避免误触深蓝高结局选项。"),
                    tips = listOf("先通一结局再尝试骑士 / 深蓝线。"),
                ),
            ),
            RogueEnding(
                name = "静谧时代",
                unlockSteps = listOf(
                    "不期而遇「狂徒妄念」获取「海潮的气息」，骑士以 NPC 加入。",
                    "骑士存活至第五层离队，终局改为骑士。",
                    "可选：四～五层「骑士仍在」挣脱获得「骑士骨血」降难。",
                ),
                easeEvents = listOf("骑士骨血：可大幅降低 Boss 防御，物攻队受益明显。"),
                guide = null,
            ),
            RogueEnding(
                name = "息潮的代价",
                unlockSteps = listOf(
                    "「开端」选择潜入深海，获得「主教的研究」（战斗额外扣灯火）。",
                    "四～五层「深蓝之心」搜寻园林，获得「深蓝之心」。",
                    "击败对应终局 Boss。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "如星空般深蓝",
                unlockSteps = listOf(
                    "「开端」选择深蓝相关选项，获得「深蓝回忆」（灯火大幅下降等负面）。",
                    "推进「深蓝仪式」「升华」等事件，持对应藏品进入高结局。",
                    "可选：「深蓝之树」等藏品可降低难度。",
                ),
                easeEvents = listOf("深蓝之树等仪式相关藏品可削弱 Boss 压力。"),
                guide = null,
            ),
        ),
    )
}
