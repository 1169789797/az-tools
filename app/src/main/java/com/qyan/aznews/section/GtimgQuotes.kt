package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import java.util.Locale
import kotlin.math.abs

/** 腾讯财经 `qt.gtimg.cn` 行情拉取与解析（A 股 / 港美指数等）。 */
internal object GtimgQuotes {
    data class Quote(
        val symbol: String,
        val name: String,
        val price: Double?,
        val percent: Double?,
        val timeLabel: String?,
    )

    suspend fun loadQuotes(
        symbols: List<String>,
        cachePrefix: String,
        ttlMs: Long,
    ): Map<String, Quote> {
        val quotes = LinkedHashMap<String, Quote>()
        val missing = mutableListOf<String>()
        symbols.forEach { symbol ->
            val key = "$cachePrefix/$symbol.json"
            val cached = FeedCache.readFresh(key, ttlMs)
            if (cached != null) quotes[symbol] = decode(symbol, cached) else missing += symbol
        }
        if (missing.isNotEmpty()) {
            try {
                val url = "https://qt.gtimg.cn/q=" + missing.joinToString(",")
                val text = String(Http.getBytes(url), charset("GBK"))
                val parsed = parse(text)
                missing.forEach { symbol ->
                    val quote = parsed[symbol] ?: return@forEach
                    quotes[symbol] = quote
                    FeedCache.write("$cachePrefix/$symbol.json", encode(quote))
                }
            } catch (error: Exception) {
                missing.forEach { symbol ->
                    val stale = FeedCache.readAny("$cachePrefix/$symbol.json") ?: return@forEach
                    quotes[symbol] = decode(symbol, stale)
                }
                if (quotes.isEmpty()) throw error
            }
        }
        return quotes
    }

    fun toLineRow(label: String, quote: Quote?): LineRow? {
        val price = quote?.price ?: return null
        val pct = quote.percent
        return LineRow(
            name = quote.name.ifBlank { label },
            value = String.format(Locale.US, "%.2f", price),
            trailing = if (pct == null) "--" else String.format(Locale.US, "%+.2f%%", pct),
            tone = when {
                pct == null || abs(pct) < 0.0005 -> Tone.Flat
                pct > 0 -> Tone.Up
                else -> Tone.Down
            },
        )
    }

    fun encode(quote: Quote): String =
        org.json.JSONObject()
            .put("name", quote.name)
            .put("price", quote.price ?: org.json.JSONObject.NULL)
            .put("percent", quote.percent ?: org.json.JSONObject.NULL)
            .put("time", quote.timeLabel ?: "")
            .toString()

    fun decode(symbol: String, json: String): Quote {
        val obj = org.json.JSONObject(json)
        return Quote(
            symbol = symbol,
            name = obj.optString("name"),
            price = if (obj.isNull("price")) null else obj.optDouble("price"),
            percent = if (obj.isNull("percent")) null else obj.optDouble("percent"),
            timeLabel = obj.optString("time").ifBlank { null },
        )
    }

    fun parse(text: String): Map<String, Quote> {
        val pattern = Regex("""v_(\w+)="([^"]*)"""")
        return pattern.findAll(text).associate { match ->
            val symbol = match.groupValues[1]
            val parts = match.groupValues[2].split("~")
            val timeIndex = parts.indexOfFirst { it.length == 14 && it.startsWith("20") && it.all(Char::isDigit) }
            val percent = when {
                timeIndex >= 0 -> parts.getOrNull(timeIndex + 2).toNumber()
                else -> {
                    val dtIndex = parts.indexOfFirst { it.contains("202") && it.contains(":") }
                    if (dtIndex >= 0) parts.getOrNull(dtIndex + 2).toNumber() else null
                }
            }
            val timeLabel = when {
                timeIndex >= 0 -> formatTime(parts[timeIndex])
                else -> {
                    val dt = parts.firstOrNull { it.contains("202") && it.contains(":") }
                    dt?.takeIf { it.isNotBlank() }
                }
            }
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
}