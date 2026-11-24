package com.qyan.aznews.poster

import com.qyan.aznews.lunar.Lunar
import com.qyan.aznews.section.SectionPayload
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object Today {
    val zone: ZoneId = ZoneId.of("Asia/Shanghai")

    private val mottos = listOf(
        "今日事，今日知。",
        "先看明白，再做决定。",
        "心里有数，步子才稳。",
        "把一天收成一张图。",
        "重要的，都在这里。",
        "少一点嘈杂，多一点清楚。",
        "知道今天，才好安排。",
    )

    private val weekdays = listOf("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

    data class Snapshot(
        val date: LocalDate,
        val weekdayZh: String,
        val weekdayEn: String,
        val lunar: Lunar.DateInfo,
        val motto: String,
        val clock: ZonedDateTime,
    )

    fun snapshot(clock: ZonedDateTime = ZonedDateTime.now(zone)): Snapshot {
        val date = clock.toLocalDate()
        return Snapshot(
            date = date,
            weekdayZh = weekdays[date.dayOfWeek.ordinal],
            weekdayEn = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "MONDAY"
                DayOfWeek.TUESDAY -> "TUESDAY"
                DayOfWeek.WEDNESDAY -> "WEDNESDAY"
                DayOfWeek.THURSDAY -> "THURSDAY"
                DayOfWeek.FRIDAY -> "FRIDAY"
                DayOfWeek.SATURDAY -> "SATURDAY"
                DayOfWeek.SUNDAY -> "SUNDAY"
            },
            lunar = Lunar.of(date),
            motto = mottos[date.dayOfYear % mottos.size],
            clock = clock,
        )
    }
}

object PosterComposer {
    private const val FALLBACK_QUOTE = "把目光放远一点，脚步放稳一点。"

    fun compose(
        payloads: List<SectionPayload>,
        disclaimer: String? = null,
        today: Today.Snapshot = Today.snapshot(),
        bannerCustom: String = "",
    ): Poster {
        val showHeading = payloads.size > 1
        val banner = PosterDefaults.resolveBanner(bannerCustom)
        val blocks = payloads.map { payload ->
            val heading = if (showHeading) payload.heading else null
            when (payload.kind) {
                com.qyan.aznews.section.PayloadKind.News ->
                    PosterBlock.News(heading, payload.news, payload.note)
                com.qyan.aznews.section.PayloadKind.Lines ->
                    PosterBlock.Lines(heading, payload.lines, payload.note)
                com.qyan.aznews.section.PayloadKind.Cells ->
                    PosterBlock.Cells(heading, payload.cells, payload.columns, payload.note)
            }
        }
        return Poster(
            weekdayEn = today.weekdayEn,
            weekdayZh = today.weekdayZh,
            motto = today.motto,
            dayOfMonth = today.date.dayOfMonth,
            lunarTop = "农历",
            lunarBottom = today.lunar.monthDayText,
            solarTop = "${today.date.year}年",
            solarBottom = "${today.date.monthValue}月${today.date.dayOfMonth}日",
            banner = banner,
            blocks = blocks,
            quote = payloads.firstNotNullOfOrNull { it.quote?.takeIf(String::isNotBlank) } ?: FALLBACK_QUOTE,
            disclaimer = disclaimer?.takeIf { it.isNotBlank() },
        )
    }
}
