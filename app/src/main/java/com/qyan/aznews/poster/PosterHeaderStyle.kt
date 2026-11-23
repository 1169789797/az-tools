package com.qyan.aznews.poster

/** 每日要闻生成图顶区版式。养生图仍用默认 [Band]。 */
enum class PosterHeaderStyle(val label: String) {
    /** 居中报头：浅底条、品牌与星期居中，日期与农历分列下方。 */
    Band("报头带"),
    /** 全部居中叠放，无特大日号。 */
    Calendar("居中版"),
    ;

    companion object {
        fun fromOrdinal(ordinal: Int): PosterHeaderStyle =
            entries.getOrElse(ordinal) { Band }
    }
}