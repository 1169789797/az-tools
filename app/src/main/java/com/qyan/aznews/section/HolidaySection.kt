package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 法定节假日与调休上班提示（内置国务院日程 2025～2026）。 */
object HolidaySection : InfoSection {
    override val id = "holiday"
    override val title = "节假日"
    override val description = "今日假期/调休，以及未来两个假期的倒计时与放假天数（内置日历，无需联网）。"
    override val options: List<SectionOption> = emptyList()
    override val defaultOptionIds: Set<String> = emptySet()

    private var calendar: HolidayCalendar? = null

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val cal = calendar ?: loadCalendar(FeedCache.requireAppContext()).also { calendar = it }
        val today = LocalDate.now()
        val tips = buildList {
            cal.holidays[today]?.let { add("今日：$it 假期") }
            cal.workdays[today]?.let { add("今日：$it（调休上班）") }
            cal.upcomingBreaks(today, limit = 2).forEach { br ->
                val days = ChronoUnit.DAYS.between(today, br.start)
                add(
                    "距 ${br.name} 还有 $days 天" +
                        "（${br.start.monthValue}月${br.start.dayOfMonth}日起，放${br.daysOff}天）",
                )
            }
            if (isEmpty()) add("近期无国务院法定长假安排（以本地表为准）")
        }
        SectionPayload(
            banner = "节假日",
            heading = "节假日",
            kind = PayloadKind.News,
            news = tips,
            note = "节假日与调休按内置日历推算；放假天数为连休天数",
        )
    }

    private data class HolidayBreak(
        val name: String,
        val start: LocalDate,
        val end: LocalDate,
    ) {
        val daysOff: Int get() = ChronoUnit.DAYS.between(start, end).toInt() + 1
    }

    private data class HolidayCalendar(
        val holidays: Map<LocalDate, String>,
        val workdays: Map<LocalDate, String>,
        val breaks: List<HolidayBreak>,
    ) {
        fun upcomingBreaks(today: LocalDate, limit: Int): List<HolidayBreak> {
            return breaks.asSequence()
                .filter { it.start.isAfter(today) }
                .take(limit)
                .toList()
        }
    }

    private fun loadCalendar(context: android.content.Context): HolidayCalendar {
        val text = context.assets.open("cn_holidays.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)
        val holidays = parseMap(json.getJSONArray("holidays"))
        val workdays = parseMap(json.getJSONArray("workdays"))
        return HolidayCalendar(holidays, workdays, groupBreaks(holidays))
    }

    private fun groupBreaks(holidays: Map<LocalDate, String>): List<HolidayBreak> {
        val sorted = holidays.entries.sortedBy { it.key }
        if (sorted.isEmpty()) return emptyList()
        val result = mutableListOf<HolidayBreak>()
        var name = sorted[0].value
        var start = sorted[0].key
        var end = start
        for (i in 1 until sorted.size) {
            val date = sorted[i].key
            val label = sorted[i].value
            if (label == name && date == end.plusDays(1)) {
                end = date
            } else {
                result += HolidayBreak(name, start, end)
                name = label
                start = date
                end = date
            }
        }
        result += HolidayBreak(name, start, end)
        return result
    }

    private fun parseMap(array: org.json.JSONArray): Map<LocalDate, String> {
        val map = linkedMapOf<LocalDate, String>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val date = LocalDate.parse(item.getString("date"))
            val name = item.getString("name")
            map[date] = name
        }
        return map
    }
}
