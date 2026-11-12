package com.qyan.aznews.rogue.content

import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme

/**
 * 集成战略 #4。首版为结构 + 社区常见说法汇总，可随时改。
 */
object SamiTheme {
    val theme = RogueTheme(
        id = "sami",
        order = 4,
        shortName = "银凇",
        nickname = "萨米肉鸽",
        fullName = "探索者的银凇止境",
        feature = "引入「密文板」机制。",
        blurb = "萨米主题；密文板宣告节点、抗干扰与折叠空间是核心新机制。",
        mechanics = listOf(
            "密文板：对节点宣告，改变节点类型或收益。",
            "抗干扰指数：部分高结局选项会消耗抗干扰。",
            "折叠 / 奇境类节点：与结局道具获取强相关。",
            "塌缩与负面藏品：四结局命运所指三次选择可主动吃 debuff 或花钱消灾。",
        ),
        operators = listOf(
            "对高抗性、高血量敌人有稳定手段的输出。",
            "能处理多路与突发精英的控场干员。",
            "生存向干员与奶妈，方便硬抗负面藏品局。",
        ),
        stablePicks = listOf(
            "先搞懂密文板宣告优先级，再规划结局路线。",
            "四结局三次选择可用「安玛的爱」等抵消 debuff（若持有）。",
            "商店「视界邀约」等便宜关键藏品不要漏。",
        ),
        endings = listOf(
            RogueEnding(
                name = "一结局（默认）",
                unlockSteps = listOf("不拿特殊结局道具，正常打通第五层终局。"),
                easeEvents = listOf("默认终局，适合熟悉密文板。"),
                guide = EndingGuide(
                    operators = listOf("常规输出轴即可。"),
                    stableChoices = listOf("先把抗干扰与希望规划跑顺。"),
                    tips = listOf("熟悉宣告后再冲二/三/四结局。"),
                ),
            ),
            RogueEnding(
                name = "二结局（树痕）",
                unlockSteps = listOf(
                    "「失与得」选择寻求树痕踪迹，获得特殊密文板。",
                    "用该密文板宣告节点，获得「树痕之盔」。",
                    "第五层 Boss 前命运所指选择戴上树痕之盔。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "三结局（无垠）",
                unlockSteps = listOf(
                    "「先行一步」选择藏品「路网」。",
                    "下一层直接出现命运所指，拿取「无垠赠礼」。",
                    "推进至对应终局。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "四结局（探测）",
                unlockSteps = listOf(
                    "商店购买「视界邀约」。",
                    "不期而遇「变化」出示邀约，战后得「维度流质」。",
                    "第五层后命运所指三次选择：可吃负面或花抗干扰 / 钱 / 藏品消灾。",
                ),
                easeEvents = listOf(
                    "三次选择中的付费 / 交藏品选项可避免重度 debuff。",
                    "「安玛的爱」可抵消其中一次负面（若持有）。",
                ),
                guide = null,
            ),
        ),
    )
}
