package com.qyan.aznews.section

import org.junit.Assert.assertEquals
import org.junit.Test

class ManualNewsTest {
    @Test
    fun parseLines_stripsLeadingNumbers() {
        val lines = ManualNews.parseLines(
            """
            1、第一条
            2.第二条
            15) 第三条
            """.trimIndent(),
        )
        assertEquals(listOf("第一条", "第二条", "第三条"), lines)
    }
}
