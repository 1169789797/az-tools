package com.qyan.aznews.lunar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 公历转农历。数据覆盖 1900-01-31 到 2100 年底，和常见农历表一致。
 * 2026-11-02 对应九月廿四，春节等已知日期已用单测对过。
 */
object Lunar {
    data class DateInfo(
        val year: Int,
        val month: Int,
        val day: Int,
        val leap: Boolean,
        val yearGanzhi: String,
    ) {
        val monthDayText: String get() = monthName(month, leap) + dayName(day)
        val fullText: String get() = "${yearGanzhi}年$monthDayText"
    }

    fun of(date: LocalDate): DateInfo {
        require(date.year in 1900..2100) { "农历只支持 1900 到 2100 年" }
        val base = LocalDate.of(1900, 1, 31)
        var offset = ChronoUnit.DAYS.between(base, date).toInt()
        var year = 1900
        var daysOfYear = 0
        while (year < 2101 && offset > 0) {
            daysOfYear = yearDays(year)
            offset -= daysOfYear
            year++
        }
        if (offset < 0) {
            offset += daysOfYear
            year--
        }

        val leapMonth = leapMonth(year)
        var isLeap = false
        var month = 1
        var monthLen = 0
        while (month < 13 && offset > 0) {
            if (leapMonth > 0 && month == leapMonth + 1 && !isLeap) {
                month--
                isLeap = true
                monthLen = leapDays(year)
            } else {
                monthLen = monthDays(year, month)
            }
            if (isLeap && month == leapMonth + 1) isLeap = false
            offset -= monthLen
            month++
        }
        if (offset == 0 && leapMonth > 0 && month == leapMonth + 1) {
            if (isLeap) {
                isLeap = false
            } else {
                isLeap = true
                month--
            }
        }
        if (offset < 0) {
            offset += monthLen
            month--
        }
        return DateInfo(
            year = year,
            month = month,
            day = offset + 1,
            leap = isLeap,
            yearGanzhi = ganzhi(year),
        )
    }

    private fun yearDays(year: Int): Int {
        var sum = 348
        var mask = 0x8000
        val info = LUNAR_INFO[year - 1900]
        while (mask > 0x8) {
            if ((info and mask) != 0) sum += 1
            mask = mask shr 1
        }
        return sum + leapDays(year)
    }

    private fun leapMonth(year: Int): Int = LUNAR_INFO[year - 1900] and 0xf

    private fun leapDays(year: Int): Int {
        return if (leapMonth(year) != 0) {
            if ((LUNAR_INFO[year - 1900] and 0x10000) != 0) 30 else 29
        } else {
            0
        }
    }

    private fun monthDays(year: Int, month: Int): Int {
        return if ((LUNAR_INFO[year - 1900] and (0x10000 shr month)) != 0) 30 else 29
    }

    private fun ganzhi(year: Int): String {
        val gan = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
        val zhi = arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
        return gan[(year - 4).mod(10)] + zhi[(year - 4).mod(12)]
    }

    private fun monthName(month: Int, leap: Boolean): String {
        val base = when (month) {
            1 -> "正月"
            11 -> "冬月"
            12 -> "腊月"
            else -> "${CN[month]}月"
        }
        return if (leap) "闰$base" else base
    }

    private fun dayName(day: Int): String = when (day) {
        10 -> "初十"
        20 -> "二十"
        30 -> "三十"
        in 1..9 -> "初${CN[day]}"
        in 11..19 -> "十${CN[day - 10]}"
        in 21..29 -> "廿${CN[day - 20]}"
        else -> day.toString()
    }

    private val CN = arrayOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")

    private val LUNAR_INFO = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977,
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0,
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0,
        0x0a2e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4,
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0,
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160,
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252,
        0x0d520,
    )
}
