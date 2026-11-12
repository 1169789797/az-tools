package com.qyan.aznews.rogue.content

import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme

/**
 * 集成战略 #2。首版为结构 + 社区常见说法汇总，可随时改。
 */
object PhantomTheme {
    val theme = RogueTheme(
        id = "phantom",
        order = 2,
        shortName = "傀影",
        nickname = "傀影肉鸽",
        fullName = "傀影与猩红孤钻",
        feature = "首个常驻主题；新增「月度小队」模式。",
        blurb = "常驻集成战略首个完整主题，古堡剧团氛围；结局藏品与不期而遇联动明显。",
        mechanics = listOf(
            "月度小队 / 后续回顾玩法（主题完结后部分功能调整）。",
            "结局由特定不期而遇选项与藏品决定，持有高结局藏品会覆盖低结局。",
            "部分结局有「降难度」藏品链，可显著削弱终局 Boss。",
            "深入调查等高难模式在内容拓展后开放。",
        ),
        operators = listOf(
            "对单与对群输出兼备的干员，方便过剧团精英与 Boss。",
            "反伤 / 护盾类干员对部分 Boss（如剧团喉舌）很稳。",
            "治疗与减速控场，应对长时间高强度输出关。",
        ),
        stablePicks = listOf(
            "一结局练手：不拿特殊结局藏品，直接打傀影。",
            "冲高结局前先确认本层是否还会刷出关键不期而遇。",
            "商店优先保证核心输出精二与关键藏品位。",
        ),
        endings = listOf(
            RogueEnding(
                name = "舞会终场",
                unlockSteps = listOf(
                    "未持有「恍悟」「初幕」等更高结局藏品。",
                    "完成关卡 ISW-DF「覆水难收」，击败傀影。",
                ),
                easeEvents = listOf("默认结局，无额外降难链。"),
                guide = EndingGuide(
                    operators = listOf("常规输出轴 + 治疗即可。"),
                    stableChoices = listOf("避开二/三/四结局事件选项，或拿到藏品后也不要推进到覆盖结局。"),
                    tips = listOf("适合熟悉节点与希望规划后再挑战分支结局。"),
                ),
            ),
            RogueEnding(
                name = "滑稽喜剧",
                unlockSteps = listOf(
                    "不期而遇「解脱？」选择仔细查看，获得「残破的玩偶」。",
                    "第五层险路恶敌变为「别无所求」，Boss 为伤心的大锁。",
                    "可选：经「疯狂玩偶」拿「无用的剪刀」，再经「解脱」拿「空白遗书」降低难度。",
                ),
                easeEvents = listOf(
                    "空白遗书：可显著降低大锁战压力（如禁疗相关）。",
                ),
                guide = null,
            ),
            RogueEnding(
                name = "盛大揭幕",
                unlockSteps = listOf(
                    "需先在正式调查及以上难度完成「滑稽喜剧」以解锁相关内容。",
                    "「赴宴」选白得衣服 →「替罪领巾」；三层 Boss 后拿「替补演员」。",
                    "持「替补演员」时「追随者集会」推门而入，获得「恍悟」。",
                    "持「恍悟」通过第五层，进入第六层打「剧团喉舌」。",
                ),
                easeEvents = listOf("反伤、护盾等构筑对喉舌较稳（社区常见说法）。"),
                guide = null,
            ),
            RogueEnding(
                name = "沉默之章",
                unlockSteps = listOf(
                    "内容拓展Ⅱ后，正式调查及以上完成任一结局以解锁。",
                    "「别打扰他们」靠近听取 → 战斗后得「死囚之舞」。",
                    "「复仇剧」查看对方所写 → 战斗后得「初幕」。",
                    "持「初幕」通过第五层，第六层打「剧作家」。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
        ),
    )
}
