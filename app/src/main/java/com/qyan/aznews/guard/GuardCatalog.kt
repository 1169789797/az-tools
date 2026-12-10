package com.qyan.aznews.guard

private val TIER_LABELS = listOf("Ⅰ阶", "Ⅱ阶", "Ⅲ阶", "Ⅳ阶", "Ⅴ阶", "Ⅵ阶")

/**
 * 卫戍协议第三期干员数据。
 *
 * 数据字段按「干员名 / 等阶 / 盟约 / 特质类型 / 特质效果 / 精锐效果 / 备注」组织，
 * 其他信息可放进 [extra]，详情页会自动展示。
 */
data class GuardOperator(
    val id: String,
    val name: String,
    /** 等阶：1~6，对应 Ⅰ~Ⅵ 阶 */
    val tier: Int,
    /** 所属盟约，可多个（地域盟约 + 机制盟约） */
    val covenants: List<String>,
    /** 特质类型：整备能力 / 作战能力 / 持续叠加 / 单次叠加 等 */
    val traitType: String,
    /** 特质效果（初始） */
    val trait: String,
    /** 特质效果（精锐/强化后），没有可留空 */
    val traitElite: String? = null,
    /** 备注、用法提示 */
    val note: String? = null,
    /** 额外字段，键为标题、值为内容 */
    val extra: List<Pair<String, String>> = emptyList(),
) {
    val tierLabel: String get() = TIER_LABELS.getOrElse(tier - 1) { "${tier}阶" }
}

object GuardCatalog {
    const val TITLE = "卫戍协议"
    const val SUBTITLE = "第三期 · 干员数据"

    /** 数据已由 Stronghold-Protocol 项目 act3autochess-v3_1 整理，非示例。 */
    val isSampleData = false

    /** 第三期全部干员，按等阶与商店顺序排列。 */
    val operators: List<GuardOperator> = GUARD_OPERATORS

    /** 所有出现过的盟约，按首次出现顺序排列，供筛选条使用。 */
    val allCovenants: List<String> =
        operators.flatMap { it.covenants }.distinct()

    fun tierOptions(): List<String> = listOf("全部") + TIER_LABELS

    fun filter(query: String, covenant: String?, tierLabel: String?): List<GuardOperator> {
        val q = query.trim()
        return operators.filter { op ->
            val matchQuery = q.isEmpty() ||
                op.name.contains(q, ignoreCase = true) ||
                op.covenants.any { it.contains(q, ignoreCase = true) } ||
                op.trait.contains(q, ignoreCase = true) ||
                op.traitType.contains(q, ignoreCase = true)
            val matchCovenant = covenant == null || covenant == "全部" || covenant in op.covenants
            val matchTier = tierLabel == null || tierLabel == "全部" || tierLabel == op.tierLabel
            matchQuery && matchCovenant && matchTier
        }
    }
}
