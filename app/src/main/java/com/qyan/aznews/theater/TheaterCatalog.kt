package com.qyan.aznews.theater

import java.time.LocalDate
import java.time.YearMonth

/**
 * 每月片单。上新月份：在 [months] 末尾加一条 [MonthPack]。
 * 每类 [picks] 建议 3～5 条，键为 [categories] 里的 [TheaterCategory.id]。
 */
object TheaterCatalog {
    data class TheaterCategory(
        val id: String,
        val label: String,
        val emoji: String,
    )

    data class MonthPack(
        val yearMonth: YearMonth,
        /** 本月一句旁白，会画进海报底纹区。 */
        val blurb: String,
        val picks: Map<String, List<String>>,
    )

    val categories: List<TheaterCategory> = listOf(
        TheaterCategory("drama", "电视剧", "📺"),
        TheaterCategory("anime", "动漫番剧", "🎌"),
        TheaterCategory("short_video", "短视频", "📱"),
        TheaterCategory("silly_anime", "沙雕动画", "🤪"),
        TheaterCategory("movie", "电影", "🎬"),
        TheaterCategory("variety", "综艺", "🎤"),
    )

    private val months: List<MonthPack> = listOf(
        MonthPack(
            yearMonth = YearMonth.of(2026, 11),
            blurb = "秋末冬初，长剧收官、新番接力，院线与短视频都在抢注意力。",
            picks = mapOf(
                "drama" to listOf(
                    "《好好的时光》",
                    "《隐身的名字》",
                    "《在人间》",
                    "《棋士》",
                    "《凡人修仙传》（剧版）",
                ),
                "anime" to listOf(
                    "《药屋少女的呢喃》第二季",
                    "《坂本日常》",
                    "《一拳超人 第三季》",
                    "《乱破》",
                    "《蓝色管弦乐》",
                ),
                "short_video" to listOf(
                    "影视飓风「年度片单幕后」",
                    "李子柒回归田园系列",
                    "papi酱生活观察短剧",
                    "大漠叔叔海边整活",
                    "半佛仙人商业寓言",
                ),
                "silly_anime" to listOf(
                    "《诸葛九九》新番吐槽线",
                    "《种植优等生》沙雕科普",
                    "刺客伍六七同人小剧场热梗",
                    "《那年那兔那些事儿》玩梗二创",
                    "《会长是女仆大人》怀旧整活",
                ),
                "movie" to listOf(
                    "《哪吒之魔童闹海》",
                    "《志愿军：存亡之战》",
                    "《731》",
                    "《毒液：最后一舞》",
                    "《周处除三害》（流媒体轮回热议）",
                ),
                "variety" to listOf(
                    "《再见爱人 第四季》",
                    "《花儿与少年·丝路季》",
                    "《奔跑吧 12》",
                    "《乐队的夏天 2026》",
                    "《食万八千里 3》",
                ),
            ),
        ),
    )

    fun resolve(date: LocalDate = LocalDate.now()): MonthPack {
        val target = YearMonth.from(date)
        return months.lastOrNull { it.yearMonth == target }
            ?: months.maxByOrNull { it.yearMonth }
            ?: error("TheaterCatalog 尚无片单，请先添加 MonthPack")
    }

    fun picksFor(pack: MonthPack, selectedCategoryIds: Set<String>): List<Pair<TheaterCategory, List<String>>> {
        val allowed = if (selectedCategoryIds.isEmpty()) categories.map { it.id }.toSet() else selectedCategoryIds
        return categories.mapNotNull { cat ->
            if (cat.id !in allowed) return@mapNotNull null
            val list = pack.picks[cat.id]?.filter { it.isNotBlank() }.orEmpty().take(5)
            if (list.isEmpty()) return@mapNotNull null
            cat to list
        }
    }
}