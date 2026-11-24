package com.qyan.aznews.poster

/** 每日要闻生成图顶区标题默认值与解析。 */
object PosterDefaults {
    const val BANNER = "阿Z早报"
    const val MAX_BANNER_LENGTH = 24

    /** 用户未填（空白）时用 [BANNER]；否则用 trimmed 自定义文案。 */
    fun resolveBanner(custom: String): String {
        val trimmed = custom.trim()
        return if (trimmed.isEmpty()) BANNER else trimmed.take(MAX_BANNER_LENGTH)
    }
}