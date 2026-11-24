package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

object GoldSection : InfoSection {
    private data class Item(val id: String, val label: String, val page: String?)

    private val items = listOf(
        Item("spot", "纯黄金", null),
        Item("zlf", "周六福", "https://cngoldprice.com/brand/zlf/today-gold-price"),
        Item("ctf", "周大福", "https://cngoldprice.com/brand/chow-tai-fook/today-gold-price"),
        Item("luk", "六福珠宝", "https://cngoldprice.com/brand/luk-fook/today-gold-price"),
    )

    override val id = "gold"
    override val title = "每日金价"
    override val description = "上金所纯金，以及周六福、周大福、六福珠宝的足金饰品价。图上是近 5 日，1 小时内用本地缓存。"
    override val options = items.map { SectionOption(it.id, it.label) }
    override val defaultOptionIds = items.map { it.id }.toSet()

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = items.filter { it.id in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一项金价")
        val series = mutableListOf<Pair<String, List<Point>>>()
        val missing = mutableListOf<String>()
        chosen.forEach { item ->
            val points = runCatching { prices(item) }.getOrNull().orEmpty()
            if (points.size < 2) missing += item.label else series += item.label to points
        }
        if (series.isEmpty()) error("金价暂时拿不到")
        val (columns, rows) = table(series)
        val note = buildString {
            columns.lastOrNull()?.let { append("截至 ").append(it).append("  ·  ") }
            append("纯金为上金所 Au99.99，元/克。品牌为足金饰品指导价，近 5 日，门店以现场标价为准")
            if (missing.isNotEmpty()) append("  ·  未取到：").append(missing.joinToString("、"))
        }
        SectionPayload(
            banner = "每日金价",
            heading = "金价",
            kind = PayloadKind.Cells,
            cells = rows,
            columns = columns,
            note = note,
        )
    }

    private fun prices(item: Item): List<Point> {
        return if (item.page == null) spot() else brand(item.id, item.page)
    }

    private fun spot(): List<Point> {
        val body = fetch(
            "gold/au9999.json",
            "https://push2his.eastmoney.com/api/qt/stock/kline/get" +
                "?secid=118.AU9999&klt=101&fqt=1&lmt=8&end=20500101" +
                "&fields1=f1,f2,f3,f4,f5,f6" +
                "&fields2=f51,f52,f53,f54,f55,f56,f57,f58,f59,f60,f61",
            mapOf("Referer" to "https://quote.eastmoney.com/"),
        )
        val lines = JSONObject(body).getJSONObject("data").getJSONArray("klines")
        return List(lines.length()) { index ->
            val parts = lines.getString(index).split(",")
            Point(parts[0], parts[2].toDouble())
        }
    }

    private fun brand(id: String, url: String): List<Point> {
        val html = fetch("gold/$id.html", url)
        val points = HISTORY.findAll(html).map { match ->
            Point(match.groupValues[1], match.groupValues[2].toDouble())
        }.toList()
        if (points.size < 2) error("品牌金价暂时拿不到")
        return points
    }

    private fun fetch(path: String, url: String, headers: Map<String, String> = emptyMap()): String {
        FeedCache.readFresh(path, FeedCache.GOLD_TTL_MS)?.let { return it }
        return try {
            Http.get(url, headers).also { FeedCache.write(path, it) }
        } catch (error: Exception) {
            FeedCache.readAny(path) ?: throw error
        }
    }

    private fun table(series: List<Pair<String, List<Point>>>): Pair<List<String>, List<CellRow>> {
        val maps = series.map { (label, points) -> label to points.associate { it.date to it.price } }
        var dates = maps.map { it.second.keys }.reduce { left, right -> left.intersect(right) }.sorted()
        if (dates.size < 2) dates = maps.first().second.keys.sorted()
        dates = dates.takeLast(5)
        val columns = dates.map { it.substring(5).replace('-', '/') }
        val rows = maps.map { (label, byDate) ->
            val prices = dates.map { byDate[it] }
            CellRow(
                name = label,
                cells = prices.mapIndexed { index, price ->
                    val previous = prices.getOrNull(index - 1)
                    val delta = if (index == prices.lastIndex && price != null && previous != null) {
                        price - previous
                    } else {
                        Double.NaN
                    }
                    Cell(
                        label = "",
                        value = if (price == null) "—" else money(price),
                        delta = deltaText(delta),
                        tone = toneOf(delta),
                    )
                },
            )
        }
        return columns to rows
    }

    private fun money(value: Double): String {
        return if (abs(value - value.toLong()) < 0.001) value.toLong().toString()
        else String.format(Locale.US, "%.2f", value)
    }

    private fun deltaText(delta: Double): String {
        if (delta.isNaN()) return ""
        if (abs(delta) < 0.005) return "持平"
        return if (abs(delta - delta.toLong()) < 0.001) String.format(Locale.US, "%+d", delta.toLong())
        else String.format(Locale.US, "%+.2f", delta)
    }

    private fun toneOf(delta: Double): Tone = when {
        delta.isNaN() || abs(delta) < 0.005 -> Tone.Flat
        delta > 0 -> Tone.Up
        else -> Tone.Down
    }

    private data class Point(val date: String, val price: Double)

    private val HISTORY = Regex("""\\?"date\\?":\\?"(\d{4}-\d{2}-\d{2})\\?",\\?"price\\?":(\d+(?:\.\d+)?)""")
}
