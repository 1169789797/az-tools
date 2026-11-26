package com.qyan.aznews.section

/**
 * 首页和海报的唯一名单。顺序就是图上从上到下的顺序。
 *
 * 以后加资讯，照着 [WeatherSection] 写一个 [InfoSection]，把实例加进 [all] 即可。
 * 勾选、记住选择、拉取、画进图片都会自动带上。
 */
object SectionRegistry {
    val all: List<InfoSection> = listOf(
        NewsSection,
        GoldSection,
        FxSection,
        FxMacroSection,
        GlobalIndexSection,
        CryptoSection,
        OilSection,
        StockSection,
        FuturesSection,
        BondSection,
        WeatherSection,
        AqiSection,
        HolidaySection,
        TheaterSection,
    )
}
