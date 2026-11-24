package com.qyan.aznews.poster

/** 每日要闻生成图顶区版式。养生图仍用默认 [Band]。 */
enum class PosterHeaderStyle(val label: String) {
    /** 左中文星期在上；与右公历/农历同高同距；中为品牌+渐变线。 */
    Band("报刊条"),
    /** 左英文在上；其余同 [Band]。 */
    Calendar("三栏报头"),
    ;

    companion object {
        fun fromOrdinal(ordinal: Int): PosterHeaderStyle =
            entries.getOrElse(ordinal) { Band }
    }
}