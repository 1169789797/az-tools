package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

object StockSection : InfoSection {
    private data class Symbol(val code: String, val label: String, val group: String)

    private val symbols = listOf(
        Symbol("sh000001", "上证指数", "指数"),
        Symbol("sz399001", "深证成指", "指数"),
        Symbol("sz399006", "创业板指", "指数"),
        Symbol("sh000300", "沪深300", "指数"),
        Symbol("sh000016", "上证50", "指数"),
        Symbol("sh000688", "科创50", "指数"),
        Symbol("sh600519", "贵州茅台", "个股"),
        Symbol("sz300750", "宁德时代", "个股"),
        Symbol("sz002594", "比亚迪", "个股"),
        Symbol("sh601318", "中国平安", "个股"),
        Symbol("sh600036", "招商银行", "个股"),
        Symbol("sz000858", "五粮液", "个股"),
        Symbol("sz000333", "美的集团", "个股"),
        Symbol("sh600900", "长江电力", "个股"),
        Symbol("sh601012", "隆基绿能", "个股"),
        Symbol("sh688981", "中芯国际", "个股"),
    )

    override val id = "stock"
    override val title = "股票"
    override val description = "指数和个股行情，图上红涨绿跌。3 分钟内用本地缓存。"
    override val options = symbols.map { SectionOption(it.code, it.label, it.group) }
    override val defaultOptionIds = setOf("sh000001", "sz399001", "sz399006")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = symbols.filter { it.code in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一只股票或指数")
        val quotes = LinkedHashMap<String, Quote>()
        val missing = mutableListOf<Symbol>()
        chosen.forEach { symbol ->
            val cached = FeedCache.readFresh("stock/${symbol.code}.json", FeedCache.STOCK_TTL_MS)
            if (cached != null) quotes[symbol.code] = decode(symbol.code, cached) else missing += symbol
        }
        if (missing.isNotEmpty()) {
            try {
                val url = "https://qt.gtimg.cn/q=" + missing.joinToString(",") { it.code }
                val text = String(Http.getBytes(url), charset("GBK"))
                val parsed = parse(text)
                missing.forEach { symbol ->
                    val quote = parsed[symbol.code] ?: return@forEach
                    quotes[symbol.code] = quote
                    FeedCache.write("stock/${symbol.code}.json", encode(quote))
                }
            } catch (error: Exception) {
                missing.forEach { symbol ->
                    val stale = FeedCache.readAny("stock/${symbol.code}.json") ?: return@forEach
                    quotes[symbol.code] = decode(symbol.code, stale)
                }
                if (quotes.isEmpty()) throw error
            }
        }
        val rows = chosen.mapNotNull { symbol -> toRow(symbol, quotes[symbol.code]) }
        if (rows.isEmpty()) error("行情暂时拿不到")
        val time = chosen.firstNotNullOfOrNull { quotes[it.code]?.timeLabel }
        SectionPayload(
            banner = "股市行情",
            heading = "股市",
            kind = PayloadKind.Lines,
            lines = rows,
            note = listOfNotNull(sessionText(), time?.let { "行情 $it" }, "红涨绿跌").joinToString("  ·  "),
        )
    }

    private data class Quote(
        val symbol: String,
        val name: String,
        val price: Double?,
        val percent: Double?,
        val timeLabel: String?,
    )

    private fun toRow(symbol: Symbol, quote: Quote?): LineRow? {
        val price = quote?.price ?: return null
        val pct = quote.percent
        return LineRow(
            name = quote.name.ifBlank { symbol.label },
            value = String.format(Locale.US, "%.2f", price),
            trailing = if (pct == null) "--" else String.format(Locale.US, "%+.2f%%", pct),
            tone = when {
                pct == null || kotlin.math.abs(pct) < 0.0005 -> Tone.Flat
                pct > 0 -> Tone.Up
                else -> Tone.Down
            },
        )
    }

    private fun encode(quote: Quote): String {
        return JSONObject()
            .put("name", quote.name)
            .put("price", quote.price ?: JSONObject.NULL)
            .put("percent", quote.percent ?: JSONObject.NULL)
            .put("time", quote.timeLabel ?: "")
            .toString()
    }

    private fun decode(symbol: String, json: String): Quote {
        val obj = JSONObject(json)
        return Quote(
            symbol = symbol,
            name = obj.optString("name"),
            price = if (obj.isNull("price")) null else obj.optDouble("price"),
            percent = if (obj.isNull("percent")) null else obj.optDouble("percent"),
            timeLabel = obj.optString("time").ifBlank { null },
        )
    }

    private fun parse(text: String): Map<String, Quote> {
        val pattern = Regex("""v_(\w+)="([^"]*)"""")
        return pattern.findAll(text).associate { match ->
            val symbol = match.groupValues[1]
            val parts = match.groupValues[2].split("~")
            val timeIndex = parts.indexOfFirst { it.length == 14 && it.startsWith("20") && it.all(Char::isDigit) }
            val percent = if (timeIndex >= 0) parts.getOrNull(timeIndex + 2).toNumber() else null
            val timeLabel = if (timeIndex >= 0) formatTime(parts[timeIndex]) else null
            symbol to Quote(
                symbol = symbol,
                name = parts.getOrNull(1).orEmpty(),
                price = parts.getOrNull(3).toNumber(),
                percent = percent,
                timeLabel = timeLabel,
            )
        }
    }

    private fun String?.toNumber(): Double? = this?.replace("%", "")?.trim()?.toDoubleOrNull()

    private fun formatTime(raw: String): String {
        if (raw.length < 12) return raw
        return "${raw.substring(4, 6)}-${raw.substring(6, 8)} ${raw.substring(8, 10)}:${raw.substring(10, 12)}"
    }

    private fun sessionText(): String {
        val zone = ZoneId.of("Asia/Shanghai")
        val day = java.time.LocalDate.now(zone).dayOfWeek
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) return "周末休市"
        val now = LocalTime.now(zone)
        val minute = now.hour * 60 + now.minute
        val open = minute in (9 * 60 + 30) until (11 * 60 + 30) || minute in (13 * 60) until (15 * 60)
        return if (open) "交易中" else "非交易时段"
    }
}
