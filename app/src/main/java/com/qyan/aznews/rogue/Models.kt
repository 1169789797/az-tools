package com.qyan.aznews.rogue

/**
 * 肉鸽攻略静态数据模型。后续补文案主要改 [content] 包内各主题文件。
 */
data class EndingGuide(
    val operators: List<String>,
    val stableChoices: List<String>,
    val tips: List<String>,
)

data class RogueEnding(
    val name: String,
    val unlockSteps: List<String>,
    val easeEvents: List<String> = emptyList(),
    val guide: EndingGuide? = null,
)

data class RogueTheme(
    val id: String,
    /** 官方序号，如 1 = #1 */
    val order: Int,
    val shortName: String,
    /** 常见俗称，对照表用 */
    val nickname: String,
    val fullName: String,
    val isCurrent: Boolean = false,
    /** 对照表里的特色机制摘要 */
    val feature: String,
    val blurb: String,
    val mechanics: List<String>,
    val operators: List<String>,
    val stablePicks: List<String>,
    val endings: List<RogueEnding>,
)
