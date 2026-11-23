package com.qyan.aznews.poster

import androidx.compose.ui.graphics.Color
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * 每日要闻海报配色（周一～周日各一套 accent；paper/line 为配套浅底与分隔线）。
 * [accent] 顶区品牌色、板块标题；[colorName] 色名，用于预览列表。
 */
data class PosterPalette(
    val weekdayZh: String,
    val accent: Int,
    val paper: Int,
    val line: Int,
    val previewSurface: Int,
    val previewBorder: Int,
    val chipOn: Int,
    val colorName: String = "",
) {
    val accentCompose: Color get() = Color(accent)
    val paperCompose: Color get() = Color(paper)
    val lineCompose: Color get() = Color(line)
    val previewSurfaceCompose: Color get() = Color(previewSurface)
    val previewBorderCompose: Color get() = Color(previewBorder)
    val chipOnCompose: Color get() = Color(chipOn)

    companion object {
        private fun c(hex: String): Int = android.graphics.Color.parseColor(hex)

        internal fun entry(
            weekdayZh: String,
            accent: String,
            paper: String,
            line: String,
            previewSurface: String,
            previewBorder: String,
            chipOn: String,
            colorName: String = "",
        ) = PosterPalette(
            weekdayZh = weekdayZh,
            accent = c(accent),
            paper = c(paper),
            line = c(line),
            previewSurface = c(previewSurface),
            previewBorder = c(previewBorder),
            chipOn = c(chipOn),
            colorName = colorName,
        )
    }
}

object PosterPalettes {
    private val weekdays = listOf(
        "星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日",
    )

    /** 方案 A（彩虹工作日），索引 0 = 周一 … 6 = 周日。 */
    val schemeA: List<PosterPalette> = listOf(
        PosterPalette.entry(
            "星期一", "#1D4ED8", "#F8FAFF", "#D4E0F5", "#EEF3FF", "#C5D8F0", "#E0EBFF",
        ),
        PosterPalette.entry(
            "星期二", "#0F766E", "#F6FFFE", "#C8EBE6", "#E6F7F4", "#A8DDD4", "#DDF5F0",
        ),
        PosterPalette.entry(
            "星期三", "#B45309", "#FFFCF6", "#EDE0CC", "#FFF4E0", "#E8CFA8", "#FFEDD5",
        ),
        PosterPalette.entry(
            "星期四", "#6D28D9", "#FAF8FF", "#E2D9F5", "#F0EAFF", "#C9B8F0", "#EDE5FF",
        ),
        PosterPalette.entry(
            "星期五", "#C2410C", "#FFF8F4", "#F0DDD2", "#FFEDE4", "#E8C4B0", "#FFE4D6",
        ),
        PosterPalette.entry(
            "星期六", "#15803D", "#F7FBF8", "#D4EBDC", "#E8F5EC", "#A8D4B8", "#DCFCE7",
        ),
        PosterPalette.entry(
            "星期日", "#BE123C", "#FFFAFB", "#F5D6DE", "#FFE8EE", "#E8B8C8", "#FFE0E8",
        ),
    )

    /** 方案 B（低饱和报刊风），索引 0 = 周一 … 6 = 周日。 */
    val schemeB: List<PosterPalette> = listOf(
        PosterPalette.entry(
            "星期一", "#334155", "#FAFAF9", "#E5E7EB", "#F1F5F9", "#CBD5E1", "#E2E8F0",
        ),
        PosterPalette.entry(
            "星期二", "#0369A1", "#F8FAFC", "#D6E4EE", "#F0F9FF", "#BAE6FD", "#E0F2FE",
        ),
        PosterPalette.entry(
            "星期三", "#4D7C0F", "#FAFBF7", "#DDE5D0", "#F4F8EC", "#C5D9A8", "#ECFCCB",
        ),
        PosterPalette.entry(
            "星期四", "#7C2D12", "#FFFBF8", "#EDE0D8", "#FFF5F0", "#E7CFC4", "#FFEDD5",
        ),
        PosterPalette.entry(
            "星期五", "#1E40AF", "#F8F9FF", "#D8DFF0", "#EEF2FF", "#C7D2FE", "#E0E7FF",
        ),
        PosterPalette.entry(
            "星期六", "#115E59", "#F6FAFA", "#CFE8E6", "#F0FDFA", "#99D5CF", "#CCFBF1",
        ),
        PosterPalette.entry(
            "星期日", "#9F1239", "#FFFAFA", "#EDD0D8", "#FFF1F2", "#FECDD3", "#FFE4E6",
        ),
    )

    /**
     * 自定义莫兰迪暖色（索引 0 = 周一 … 6 = 周日，与 [DayOfWeek.ordinal] 一致）。
     * accent：砖红 / 焦糖橘 / 奶茶棕 / 疯狂星期四红 / 雾霾蓝 / 粉红 / 玫瑰灰。
     */
    val schemeMorandi: List<PosterPalette> = listOf(
        PosterPalette.entry(
            "星期一", "#C85C5C", "#FFFAF9", "#F0D6D6", "#FFF0F0", "#E8B4B4", "#FFE4E4",
            colorName = "砖红",
        ),
        PosterPalette.entry(
            "星期二", "#D98C5F", "#FFFBF7", "#F2E0D4", "#FFF4EB", "#E8C8A8", "#FFECD9",
            colorName = "焦糖橘",
        ),
        PosterPalette.entry(
            "星期三", "#A8847A", "#FFFAF8", "#E8DAD6", "#F8F0ED", "#D4B8B0", "#F5E8E4",
            colorName = "奶茶棕",
        ),
        PosterPalette.entry(
            "星期四", "#E4002B", "#FFF7F7", "#F5C4CC", "#FFEBEE", "#F08A9A", "#FFD6DC",
            colorName = "疯狂星期四",
        ),
        PosterPalette.entry(
            "星期五", "#5F749B", "#F8F9FC", "#D4DAE8", "#EEF1F8", "#B8C4DC", "#E2E8F4",
            colorName = "雾霾蓝",
        ),
        PosterPalette.entry(
            "星期六", "#EF6888", "#FFFAFC", "#F5D0DC", "#FFEEF4", "#F0A8C0", "#FFD6E6",
            colorName = "粉红",
        ),
        PosterPalette.entry(
            "星期日", "#B27A82", "#FFFAFB", "#E8D4D8", "#FFF0F2", "#DCB8BE", "#FFE8EC",
            colorName = "玫瑰灰",
        ),
    )

    /**
     * 方案 C（商务冷灰蓝），索引 0 = 周一 … 6 = 周日。
     * 浅米白底 + 低饱和冷灰蓝点缀，克制专业，适合金融资讯阅读。
     */
    val schemeBusiness: List<PosterPalette> = listOf(
        PosterPalette.entry(
            "星期一", "#475569", "#FAF9F6", "#E2E8F0", "#F1F5F9", "#CBD5E1", "#E2E8F0",
            colorName = "石板灰",
        ),
        PosterPalette.entry(
            "星期二", "#0284C7", "#FAF9F6", "#BAE6FD", "#F0F9FF", "#BAE6FD", "#E0F2FE",
            colorName = "晴空蓝",
        ),
        PosterPalette.entry(
            "星期三", "#0E7490", "#FAF9F6", "#A5F3FC", "#ECFEFF", "#A5F3FC", "#CFFAFE",
            colorName = "青碧",
        ),
        PosterPalette.entry(
            "星期四", "#4F46E5", "#FAF9F6", "#C7D2FE", "#EEF2FF", "#C7D2FE", "#E0E7FF",
            colorName = "靛蓝",
        ),
        PosterPalette.entry(
            "星期五", "#2563EB", "#FAF9F6", "#BFDBFE", "#EFF6FF", "#BFDBFE", "#DBEAFE",
            colorName = "商务蓝",
        ),
        PosterPalette.entry(
            "星期六", "#0D9488", "#FAF9F6", "#99F6E4", "#F0FDFA", "#99F6E4", "#CCFBF1",
            colorName = "松石",
        ),
        PosterPalette.entry(
            "星期日", "#64748B", "#FAF9F6", "#CBD5E1", "#F8FAFC", "#CBD5E1", "#F1F5F9",
            colorName = "雾蓝灰",
        ),
    )

    /** 当前生效的星期配色表。 */
    private val active: List<PosterPalette> = schemeBusiness

    val all: List<PosterPalette> = active

    fun forDayOfWeek(day: DayOfWeek): PosterPalette = active[day.ordinal]

    fun forDayOfWeekOrdinal(ordinal: Int): PosterPalette =
        active[ordinal.coerceIn(0, active.lastIndex)]

    fun forDate(date: LocalDate): PosterPalette = forDayOfWeek(date.dayOfWeek)

    fun forToday(clock: ZonedDateTime = ZonedDateTime.now(Today.zone)): PosterPalette =
        forDate(clock.toLocalDate())

    /** 用于配色预览：得到指定星期几对应的日期快照（取从今天起最近的一次该星期几）。 */
    fun snapshotForDayOfWeek(day: DayOfWeek, clock: ZonedDateTime = ZonedDateTime.now(Today.zone)): Today.Snapshot {
        val today = clock.toLocalDate()
        val diff = (day.ordinal - today.dayOfWeek.ordinal + 7) % 7
        val date = today.plusDays(diff.toLong())
        val atNoon = ZonedDateTime.of(date, LocalTime.NOON, Today.zone)
        return Today.snapshot(atNoon)
    }

    fun demoPoster(day: DayOfWeek): Poster {
        val snap = snapshotForDayOfWeek(day)
        return Poster(
            weekdayEn = snap.weekdayEn,
            weekdayZh = snap.weekdayZh,
            motto = snap.motto,
            dayOfMonth = snap.date.dayOfMonth,
            lunarTop = "农历",
            lunarBottom = snap.lunar.monthDayText,
            solarTop = "${snap.date.year}年",
            solarBottom = "${snap.date.monthValue}月${snap.date.dayOfMonth}日",
            banner = "阿Z早报",
            blocks = listOf(
                PosterBlock.News(
                    heading = "配色预览",
                    items = listOf(
                        "这是 ${weekdays[day.ordinal]} 的示例要闻，实际生成仍用当天配色。",
                        "顶区、标题竖条与「涨」会使用本套 accent 色。",
                    ),
                    note = null,
                ),
            ),
            quote = "配色预览 · 底部今日一句仍为蓝色。",
        )
    }
}
