package com.qyan.aznews.wellness

import com.qyan.aznews.poster.PosterBlock
import com.qyan.aznews.poster.Today
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class WellnessPosterTest {
    @Test
    fun novemberIsAutumnProduceForGuangdongGuangxi() {
        val season = SeasonalProduce.of(11)
        assertEquals("秋季", season.season)
        assertEquals("广东 · 广西", SeasonalProduce.REGION)
        assertTrue(season.vegetables.contains("莲藕"))
        assertTrue(season.vegetables.contains("南瓜"))
        assertTrue(season.vegetables.contains("山药"))
        assertTrue(season.fruits.contains("苹果"))
        assertTrue(season.fruits.contains("梨"))
        assertTrue(season.fruits.contains("柚子"))
        assertTrue(season.tip.contains("润"))
    }

    @Test
    fun everyMonthMapsToOneSeason() {
        val names = (1..12).map { SeasonalProduce.of(it).season }
        assertEquals(
            listOf("冬季", "冬季", "春季", "春季", "春季", "夏季", "夏季", "夏季", "秋季", "秋季", "秋季", "冬季"),
            names,
        )
    }

    @Test
    fun posterLabelsRegionAndSeasonalCard() {
        val clock = ZonedDateTime.of(2026, 11, 2, 8, 0, 0, 0, ZoneId.of("Asia/Shanghai"))
        val poster = WellnessPoster.compose(Today.snapshot(clock))
        assertEquals("居姐早餐推荐", poster.banner)
        assertEquals("广东 · 广西", poster.kicker)
        assertEquals("2026年", poster.solarTop)
        assertEquals("11月2日", poster.solarBottom)
        assertEquals(2, poster.blocks.size)
        val card = poster.blocks[0] as PosterBlock.Wellness
        assertEquals("🥬 应季鲜享（11月·秋季）", card.title)
        assertEquals("蔬菜", card.lines[0].label)
        assertTrue(card.lines[0].text.startsWith("莲藕、南瓜、山药"))
        assertEquals("水果", card.lines[1].label)
        assertTrue(card.lines[1].text.startsWith("苹果、梨、柚子"))
        assertTrue(card.tip.contains("白色食物"))
        val breakfast = poster.blocks[1] as PosterBlock.Wellness
        assertEquals("🥣 广东人的早餐", breakfast.title)
        assertEquals("今日可点", breakfast.lines[0].label)
        assertTrue(breakfast.lines.any { it.label == "肠粉" && it.text.contains("肠粉（加蛋）") })
        assertTrue(breakfast.lines.any { it.label == "粥品" && it.text.contains("皮蛋瘦肉粥") })
        assertTrue(breakfast.tip.contains("温热"))
        assertTrue(poster.disclaimer!!.contains("广东、广西"))
        assertEquals(LocalDate.of(2026, 11, 2), Today.snapshot(clock).date)
    }

    @Test
    fun guangdongBreakfastCoversUserExamples() {
        val all = GuangdongBreakfast.groups.flatMap { it.items }
        listOf(
            "肠粉（加蛋）",
            "皮蛋瘦肉粥",
            "猪杂汤粉",
            "炒粉",
            "煎堆",
            "油条豆浆",
            "水煮蛋",
            "蒸玉米",
            "糯米鸡",
            "煎饺",
            "叉烧包",
            "流沙包",
            "生煎包",
            "小笼包",
        ).forEach { name ->
            assertTrue("$name 应在清单里", all.contains(name))
        }
    }
}
