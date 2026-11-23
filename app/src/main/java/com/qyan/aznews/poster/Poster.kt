package com.qyan.aznews.poster

import com.qyan.aznews.section.CellRow
import com.qyan.aznews.section.LineRow

data class Poster(
    val weekdayEn: String,
    val weekdayZh: String,
    val motto: String,
    val dayOfMonth: Int,
    val lunarTop: String,
    val lunarBottom: String,
    val solarTop: String,
    val solarBottom: String,
    val banner: String,
    val blocks: List<PosterBlock>,
    val quote: String,
    val disclaimer: String? = null,
    /** 顶区日期下面的一行，例如地区。为空则不画，每日要闻不受影响。 */
    val kicker: String? = null,
)

sealed class PosterBlock {
    abstract val heading: String?
    abstract val note: String?

    data class News(
        override val heading: String?,
        val items: List<String>,
        override val note: String?,
    ) : PosterBlock()

    data class Lines(
        override val heading: String?,
        val rows: List<LineRow>,
        override val note: String?,
    ) : PosterBlock()

    data class Cells(
        override val heading: String?,
        val rows: List<CellRow>,
        val columns: List<String> = emptyList(),
        override val note: String?,
    ) : PosterBlock()

    /** 养生图里的一张卡片：标题、若干「标签：内容」、底部一句提示。 */
    data class Wellness(
        override val heading: String? = null,
        val title: String,
        val lines: List<WellnessLine>,
        val tip: String,
        override val note: String? = null,
    ) : PosterBlock()
}

data class WellnessLine(
    val label: String,
    val text: String,
)
