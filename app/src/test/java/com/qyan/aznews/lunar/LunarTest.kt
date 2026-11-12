package com.qyan.aznews.lunar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

class LunarTest {
    @Test
    fun november2026MatchesDailyPoster() {
        val info = Lunar.of(LocalDate.of(2026, 11, 2))
        assertEquals(2026, info.year)
        assertEquals(9, info.month)
        assertEquals(24, info.day)
        assertFalse(info.leap)
        assertEquals("九月廿四", info.monthDayText)
        assertEquals("丙午", info.yearGanzhi)
    }

    @Test
    fun springFestival2026() {
        val info = Lunar.of(LocalDate.of(2026, 2, 17))
        assertEquals("正月初一", info.monthDayText)
    }

    @Test
    fun dayBeforeSpringFestivalUsesPreviousYear() {
        val info = Lunar.of(LocalDate.of(2026, 1, 1))
        assertEquals(2025, info.year)
        assertEquals(11, info.month)
        assertEquals(13, info.day)
        assertEquals("冬月十三", info.monthDayText)
        assertEquals("乙巳", info.yearGanzhi)
    }
}
