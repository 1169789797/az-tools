package com.qyan.aznews.theater

import com.qyan.aznews.poster.Poster
import com.qyan.aznews.poster.PosterBlock
import com.qyan.aznews.poster.Today
import com.qyan.aznews.poster.WellnessLine

/**
 * 当月热门剧场分享图。新类别在 [TheaterCatalog.categories] 维护即可。
 */
object TheaterPoster {
    const val BANNER = "热门剧场"

    private const val DISCLAIMER =
        "片单按公开口碑与网络讨论热度整理，娱乐向参考；上映与独播以各平台为准。"

    private val closings = listOf(
        "本月想追的，就放进收藏夹慢慢看。",
        "好剧好片不赶趟，有空再补也行。",
        "剩饭可以留，好内容也可以囤。",
        "分类只是方便找，合口味最重要。",
        "沙雕严肃都可以，开心第一。",
    )

    fun compose(
        today: Today.Snapshot = Today.snapshot(),
        selectedCategoryIds: Set<String> = TheaterCatalog.categories.map { it.id }.toSet(),
    ): Poster {
        val pack = TheaterCatalog.resolve(today.date)
        val ym = pack.yearMonth
        val grouped = TheaterCatalog.picksFor(pack, selectedCategoryIds)
        return Poster(
            weekdayEn = today.weekdayEn,
            weekdayZh = today.weekdayZh,
            motto = today.motto,
            dayOfMonth = today.date.dayOfMonth,
            lunarTop = "农历",
            lunarBottom = today.lunar.monthDayText,
            solarTop = "${today.date.year}年",
            solarBottom = "${today.date.monthValue}月${today.date.dayOfMonth}日",
            banner = BANNER,
            blocks = grouped.mapIndexed { index, (cat, items) ->
                PosterBlock.Wellness(
                    title = "${cat.emoji} ${cat.label}",
                    lines = items.mapIndexed { i, title -> WellnessLine("${i + 1}", title.trim()) },
                    tip = if (index == 0) "💡 ${pack.blurb}" else "💡 ${ym.monthValue}月·${cat.label}",
                )
            },
            quote = closings[today.date.dayOfYear % closings.size],
            disclaimer = DISCLAIMER,
            kicker = "${ym.year}年${ym.monthValue}月片单",
        )
    }
}