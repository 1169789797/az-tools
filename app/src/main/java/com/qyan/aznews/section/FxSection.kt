package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

object FxSection : InfoSection {
    override val id = "fx"
    override val title = "汇率"
    override val description = "1 美元/人民币及 1 人民币兑日元、港币、台币，均为约数。1 小时内用本地缓存。"
    override val options: List<SectionOption> = emptyList()
    override val defaultOptionIds: Set<String> = emptySet()

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val data = fetchRates()
        val lines = listOf(
            LineRow(
                name = "美元/人民币",
                value = "1美元≈${money2(data.usdCny)}元",
                trailing = data.usdTrailing,
                tone = data.usdTone,
            ),
            LineRow(
                name = "人民币/日元",
                value = "1人民币≈${money2(data.jpyPerCny)}日元",
                trailing = "",
            ),
            LineRow(
                name = "人民币/港币",
                value = "1人民币≈${money2(data.hkdPerCny)}港币",
                trailing = "1港币≈${money2(1.0 / data.hkdPerCny)}元",
            ),
            LineRow(
                name = "人民币/台币",
                value = "1人民币≈${money2(data.twdPerCny)}台币",
                trailing = "",
            ),
        )
        val note = buildString {
            if (data.date.isNotBlank()) {
                append(data.date.replace('-', '.'))
                append(" 参考汇率，均为约数")
            } else {
                append("参考汇率，均为约数")
            }
        }
        SectionPayload(
            banner = "汇率",
            heading = "汇率",
            kind = PayloadKind.Lines,
            lines = lines,
            note = note,
        )
    }

    private data class Rates(
        val date: String,
        val usdCny: Double,
        val jpyPerCny: Double,
        val hkdPerCny: Double,
        val twdPerCny: Double,
        val usdTrailing: String,
        val usdTone: Tone,
    )

    private fun fetchRates(): Rates {
        val body = FeedCache.readFresh(CACHE_KEY, FeedCache.FX_TTL_MS)
            ?: try {
                loadRemote().also { FeedCache.write(CACHE_KEY, it) }
            } catch (error: Exception) {
                FeedCache.readAny(CACHE_KEY) ?: throw error
            }
        return decode(body)
    }

    private fun loadRemote(): String {
        return runCatching { loadFrankfurter() }.getOrElse { first ->
            runCatching { loadErApi() }.getOrElse { throw first }
        }
    }

    private fun loadFrankfurter(): String {
        val json = JSONObject(
            Http.get("$FRANKFURTER/latest?from=USD&to=CNY,JPY,HKD,TWD"),
        )
        val date = json.getString("date")
        val rates = json.getJSONObject("rates")
        val usdCny = rates.getDouble("CNY")
        val previous = runCatching { fetchFrankfurterUsdPrevious(date) }.getOrNull()
        return encode(
            date = date,
            usdCny = usdCny,
            usdPrevious = previous,
            jpyPerCny = rates.getDouble("JPY") / usdCny,
            hkdPerCny = rates.getDouble("HKD") / usdCny,
            twdPerCny = rates.getDouble("TWD") / usdCny,
        )
    }

    private fun loadErApi(): String {
        val json = JSONObject(Http.get("https://open.er-api.com/v6/latest/USD"))
        if (json.optString("result") != "success") error("汇率返回异常")
        val rates = json.optJSONObject("rates") ?: json.getJSONObject("conversion_rates")
        val usdCny = rates.getDouble("CNY")
        return encode(
            date = LocalDate.now().toString(),
            usdCny = usdCny,
            usdPrevious = null,
            jpyPerCny = rates.getDouble("JPY") / usdCny,
            hkdPerCny = rates.getDouble("HKD") / usdCny,
            twdPerCny = rates.getDouble("TWD") / usdCny,
        )
    }

    private fun fetchFrankfurterUsdPrevious(endDate: String): Double? {
        val end = runCatching { LocalDate.parse(endDate) }.getOrNull() ?: return null
        val start = end.minusDays(7)
        val url = "$FRANKFURTER/$start..$end?from=USD&to=CNY"
        val json = JSONObject(Http.get(url))
        if (!json.has("rates")) return null
        val rates = json.getJSONObject("rates")
        val keys = rates.keys().asSequence().toList().sorted()
        if (keys.size < 2) return null
        val prevKey = keys[keys.size - 2]
        return rates.getJSONObject(prevKey).getDouble("CNY")
    }

    private fun encode(
        date: String,
        usdCny: Double,
        usdPrevious: Double?,
        jpyPerCny: Double,
        hkdPerCny: Double,
        twdPerCny: Double,
    ): String {
        return JSONObject().apply {
            put("date", date)
            put("usdCny", usdCny)
            if (usdPrevious != null) put("usdPrevious", usdPrevious)
            put("jpyPerCny", jpyPerCny)
            put("hkdPerCny", hkdPerCny)
            put("twdPerCny", twdPerCny)
        }.toString()
    }

    private fun decode(body: String): Rates {
        val json = JSONObject(body)
        val usdCny = when {
            json.has("usdCny") -> json.getDouble("usdCny")
            json.has("rate") -> json.getDouble("rate")
            else -> error("汇率缓存无效")
        }
        val previous = json.optDouble("usdPrevious").takeIf { json.has("usdPrevious") && !it.isNaN() }
            ?: json.optDouble("previous").takeIf { json.has("previous") && !it.isNaN() }
        val trailing = if (previous != null) {
            val delta = usdCny - previous
            when {
                abs(delta) < 0.005 -> "较前一交易日 持平"
                else -> String.format(Locale.US, "较前一交易日 %+.2f", delta)
            }
        } else {
            ""
        }
        val tone = when {
            previous == null -> Tone.Flat
            abs(usdCny - previous) < 0.005 -> Tone.Flat
            usdCny > previous -> Tone.Up
            else -> Tone.Down
        }
        val jpy = readPerCny(json, "jpyPerCny", "jpyFor100Cny")
        val hkd = readPerCny(json, "hkdPerCny", "hkdFor100Cny")
        val twd = readPerCny(json, "twdPerCny", "twdFor100Cny")
        return Rates(
            date = json.optString("date").orEmpty(),
            usdCny = usdCny,
            jpyPerCny = jpy,
            hkdPerCny = hkd,
            twdPerCny = twd,
            usdTrailing = trailing,
            usdTone = tone,
        )
    }

    private fun readPerCny(json: JSONObject, perKey: String, legacy100Key: String): Double {
        if (json.has(perKey)) return json.getDouble(perKey)
        if (json.has(legacy100Key)) return json.getDouble(legacy100Key) / 100.0
        error("汇率缓存不完整，请联网重新获取")
    }

    private fun money2(value: Double): String = String.format(Locale.US, "%.2f", value)

    private const val FRANKFURTER = "https://api.frankfurter.dev/v1"
    private const val CACHE_KEY = "fx/rates-v3.json"
}
