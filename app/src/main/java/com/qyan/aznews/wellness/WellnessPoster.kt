package com.qyan.aznews.wellness

import com.qyan.aznews.poster.Poster
import com.qyan.aznews.poster.PosterBlock
import com.qyan.aznews.poster.Today
import com.qyan.aznews.poster.WellnessLine

/**
 * 把当天的养生模块收成一张海报。
 * 新模块加在 [blocks] 里，并在海报绘制里补上对应画法。
 */
object WellnessPoster {
    /** 生成图顶栏左侧品牌字。 */
    const val BANNER = "居姐早餐推荐"

    private const val DISCLAIMER =
        "按广东、广西的时令整理，仅供日常饮食参考，不能代替诊疗。身体不适请及时就医。"

    private val closings = listOf(
        "应季而食，是最省事的养生。",
        "吃对当令，比乱进补踏实。",
        "顺着这个季节吃饭就好。",
        "广东广西这一季，就吃这一季的。",
        "少一点花样，多吃眼前的时令。",
        "润的、清的，按天气来。",
        "今天的桌子，跟着节气走。",
    )

    fun compose(today: Today.Snapshot = Today.snapshot()): Poster {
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
            blocks = blocks(today),
            quote = closings[today.date.dayOfYear % closings.size],
            disclaimer = DISCLAIMER,
            kicker = SeasonalProduce.REGION,
        )
    }

    private fun blocks(today: Today.Snapshot): List<PosterBlock> {
        val month = today.date.monthValue
        val season = SeasonalProduce.of(month)
        val breakfastPicks = GuangdongBreakfast.picksOfDay(today.date.dayOfYear)
        return listOf(
            PosterBlock.Wellness(
                title = "🥬 应季鲜享（${month}月·${season.season}）",
                lines = listOf(
                    WellnessLine("蔬菜", season.vegetableText),
                    WellnessLine("水果", season.fruitText),
                ),
                tip = "💡 ${season.tip}",
            ),
            PosterBlock.Wellness(
                title = "🥣 广东人的早餐",
                lines = listOf(
                    WellnessLine("今日可点", breakfastPicks.joinToString("、")),
                ) + GuangdongBreakfast.groups.map { group ->
                    WellnessLine(group.label, group.text)
                },
                tip = "💡 ${GuangdongBreakfast.tip}",
            ),
        )
    }
}
