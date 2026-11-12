package com.qyan.aznews.rogue.content

import com.qyan.aznews.rogue.EndingGuide
import com.qyan.aznews.rogue.RogueEnding
import com.qyan.aznews.rogue.RogueTheme

/**
 * 集成战略 #5。首版为结构 + 社区常见说法汇总，可随时改。
 */
object SarkazTheme {
    val theme = RogueTheme(
        id = "sarkaz",
        order = 5,
        shortName = "萨卡兹",
        nickname = "萨卡兹肉鸽",
        fullName = "萨卡兹的无终奇语",
        feature = "引入「思绪」系统。",
        blurb = "思绪与构想合成是核心；多结局依赖命运所指、失与得与洞内奇境。",
        mechanics = listOf(
            "思绪系统：战斗与事件产出思绪，可合成更强效果。",
            "构想：与思绪合成，推进高结局道具链。",
            "去伪存真等节点：合成结局关键藏品。",
            "五结局引入绝望 / 拯救 / 停止等新思绪与对应难度选项。",
        ),
        operators = listOf(
            "对萨卡兹精英与领袖机制友好的爆发输出。",
            "能处理黑棺、多阶段 Boss 的生存与控制。",
            "快速清杂与对空，避免被杂兵拖垮节奏。",
        ),
        stablePicks = listOf(
            "一结局先通关，解锁后续结局相关内容。",
            "冲合成结局前预留构想与关键节点刷新手段。",
            "五结局前尽量在第五层处理完商店与合成。",
        ),
        endings = listOf(
            RogueEnding(
                name = "一结局（默认）",
                unlockSteps = listOf("不拿改变结局的关键道具，打通常规终局。"),
                easeEvents = listOf("默认终局；建议至少通一次以解锁后续内容。"),
                guide = EndingGuide(
                    operators = listOf("常规高台轴 + 治疗即可。"),
                    stableChoices = listOf("熟悉思绪获取与合成节奏。"),
                    tips = listOf("先通一结局再开二～五结局线。"),
                ),
            ),
            RogueEnding(
                name = "二结局（双王 / 巴别塔）",
                unlockSteps = listOf(
                    "至少通关一次一结局。",
                    "二层起命运所指拿纯白花瓣与无字地契。",
                    "去伪存真合成「巴别塔誓言」。",
                    "第五层 Boss 前命运所指选择巴别塔誓言相关选项。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "三结局（时与光）",
                unlockSteps = listOf(
                    "科技树解锁「失与得」节点（不必先通二结局）。",
                    "失与得选择方盒，获得「先知长角」。",
                    "第五层命运所指前刷新节点刷出命运所指，进洞打通奇境拿「时与光」。",
                    "打通第五层进入对应终局。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "四结局（阿那萨）",
                unlockSteps = listOf(
                    "至少通关一次一结局。",
                    "失与得拿「片瓣」（会清空源石锭并削弱后续收益）。",
                    "狭路相逢将花瓣投入故事，击败托生莲座等获得「阿那萨羯磨」。",
                    "第六层出现对应终局。",
                ),
                easeEvents = emptyList(),
                guide = null,
            ),
            RogueEnding(
                name = "五结局（无终）",
                unlockSteps = listOf(
                    "至少通关一次一结局并解锁相关内容。",
                    "不期而遇「空无前兆」接受后，作战出现「终曲合声」。",
                    "击杀得绝望等新思绪；可与构想合成拯救 / 停止，对应不同难度。",
                    "「孤注一掷」交出新思绪换 debuff 藏品与「无终之钥」，进入五结局 Boss。",
                ),
                easeEvents = listOf(
                    "绝望 < 拯救 < 停止：难度与 debuff 依次提升，可按阵容选择。",
                    "未击杀终曲合声可卖血换藏品，注意别卖穿。",
                ),
                guide = null,
            ),
        ),
    )
}
