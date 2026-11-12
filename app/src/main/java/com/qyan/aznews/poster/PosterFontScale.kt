package com.qyan.aznews.poster

/** 生成图正文字号档位，当前默认「小」；中、大各在基准上加 2sp。 */
enum class PosterFontScale(val label: String, val delta: Float) {
    Small("小", 0f),
    Medium("中", 2f),
    Large("大", 4f),
    ;

    companion object {
        fun fromOrdinal(ordinal: Int): PosterFontScale =
            entries.getOrElse(ordinal) { Small }
    }
}
