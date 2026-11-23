package com.qyan.aznews.section

/**
 * 一个可勾选的资讯板块。首页、本地记忆和海报都从这里来。
 *
 * 加新板块时实现这个接口，再注册到 [SectionRegistry]。
 * - [PayloadKind.News] 长文列表，带序号
 * - [PayloadKind.Lines] 一行一个对象，例如股票、天气、汇率
 * - [PayloadKind.Cells] 一行多列，例如油价的 92 / 95 / 柴油
 */
interface InfoSection {
    val id: String
    val title: String
    val description: String
    val options: List<SectionOption>
    val defaultOptionIds: Set<String>

    /** 为 true 时选项互斥，点一个就只留这一个。 */
    val singleChoice: Boolean get() = false

    suspend fun load(selectedOptionIds: Set<String>): SectionPayload
}

data class SectionOption(
    val id: String,
    val label: String,
    val group: String = "",
    /** 为 false 时不铺在卡片上，要点筛选图标才展开。 */
    val pinned: Boolean = true,
)

enum class PayloadKind { News, Lines, Cells }

enum class Tone { Up, Down, Flat }

data class LineRow(
    val name: String,
    val value: String,
    val trailing: String,
    val tone: Tone = Tone.Flat,
)

data class Cell(
    val label: String,
    val value: String,
    val delta: String,
    val tone: Tone,
    val inlineDelta: Boolean = false,
)

data class CellRow(
    val name: String,
    val cells: List<Cell>,
)

data class SectionPayload(
    val banner: String,
    val heading: String,
    val kind: PayloadKind,
    val news: List<String> = emptyList(),
    val lines: List<LineRow> = emptyList(),
    val cells: List<CellRow> = emptyList(),
    /** 有内容时，格子按这些列对齐，日期只画在表头。 */
    val columns: List<String> = emptyList(),
    val note: String? = null,
    val quote: String? = null,
)
