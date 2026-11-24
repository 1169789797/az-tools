package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

/** 1 年期 / 5 年期 LPR 与中国十年国债收益率（内置表 + 东财十年债活跃券尝试刷新）。 */
object BondSection : InfoSection {
    override val id = "bond"
    override val title = "国债·LPR"
    override val description = "LPR 与十年国债收益率。LPR 以内置表为准，国债联网刷新。1 小时缓存。"
    override val options: List<SectionOption> = emptyList()
    override val defaultOptionIds: Set<String> = emptySet()

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val snapshot = loadSnapshot()
        SectionPayload(
            banner = "利率",
            heading = "国债·LPR",
            kind = PayloadKind.Lines,
            lines = listOf(
                LineRow(
                    name = "1年期 LPR",
                    value = percent(snapshot.lpr1y),
                    trailing = "报价 ${snapshot.asOf}",
                ),
                LineRow(
                    name = "5年期 LPR",
                    value = percent(snapshot.lpr5y),
                    trailing = "",
                ),
                LineRow(
                    name = "十年国债收益率",
                    value = percent(snapshot.yield10y),
                    trailing = snapshot.y10Trailing,
                    tone = snapshot.y10Tone,
                ),
            ),
            note = "LPR 按内置央行报价日；十年国债联网取自东财活跃券（失败则显示内置值）",
        )
    }

    private data class Snapshot(
        val asOf: String,
        val lpr1y: Double,
        val lpr5y: Double,
        val yield10y: Double,
        val y10Trailing: String,
        val y10Tone: Tone,
    )

    private fun loadSnapshot(): Snapshot {
        val base = loadAssets()
        val body = FeedCache.readFresh(CACHE_KEY, FeedCache.FX_TTL_MS)
            ?: run {
                val merged = runCatching { mergeRemote(base) }.getOrDefault(base.toString())
                FeedCache.write(CACHE_KEY, merged)
                merged
            }
        return decode(body, base)
    }

    private fun loadAssets(): JSONObject {
        val ctx = FeedCache.requireAppContext()
        val text = ctx.assets.open("cn_lpr.json").bufferedReader().use { it.readText() }
        return JSONObject(text)
    }

    private fun mergeRemote(base: JSONObject): String {
        val merged = JSONObject(base.toString())
        val yield = fetchChina10y()
        merged.put("yield10y", yield.value)
        merged.put("yield10yPrev", yield.previous)
        merged.put("yield10yDate", yield.dateLabel)
        return merged.toString()
    }

    private data class YieldPoint(val value: Double, val previous: Double?, val dateLabel: String)

    private fun fetchChina10y(): YieldPoint {
        val url = "https://push2his.eastmoney.com/api/qt/stock/kline/get" +
            "?secid=100.6S&fields1=f1,f2,f3,f4,f5,f6&fields2=f51,f52,f53,f54,f55,f56,f57&klt=101&fqt=0&end=20500000&lmt=5"
        val text = Http.get(url, mapOf("Referer" to "https://quote.eastmoney.com/bond/100.6S.html"))
        val data = JSONObject(text).optJSONObject("data")
            ?: error("十年国债行情为空")
        val lines = data.optJSONArray("klines") ?: error("十年国债行情为空")
        if (lines.length() == 0) error("十年国债行情为空")
        val latestParts = lines.getString(lines.length() - 1).split(",")
        val value = latestParts.getOrNull(1)?.toDoubleOrNull() ?: error("十年国债收益率无效")
        val prev = lines.takeIf { it.length() > 1 }
            ?.getString(lines.length() - 2)
            ?.split(",")
            ?.getOrNull(1)
            ?.toDoubleOrNull()
        val date = latestParts.getOrNull(0).orEmpty()
        return YieldPoint(value, prev, date)
    }

    private fun decode(body: String, base: JSONObject): Snapshot {
        val json = JSONObject(body)
        val lpr1y = json.optDouble("lpr1y", base.getDouble("lpr1y"))
        val lpr5y = json.optDouble("lpr5y", base.getDouble("lpr5y"))
        val y10 = json.optDouble("yield10y", base.getDouble("yield10y"))
        val prev = json.optDouble("yield10yPrev").takeIf { json.has("yield10yPrev") && !it.isNaN() }
        val asOf = json.optString("asOf", base.getString("asOf"))
        val trailing = buildList {
            json.optString("yield10yDate").takeIf { it.isNotBlank() }?.let { add(it) }
            if (prev != null) {
                val delta = y10 - prev
                if (abs(delta) >= 0.001) add(String.format(Locale.US, "%+.2fbp", delta * 100))
            }
        }.joinToString(" · ")
        val tone = when {
            prev == null -> Tone.Flat
            abs(y10 - prev) < 0.001 -> Tone.Flat
            y10 > prev -> Tone.Up
            else -> Tone.Down
        }
        return Snapshot(asOf, lpr1y, lpr5y, y10, trailing, tone)
    }

    private fun percent(value: Double) = String.format(Locale.US, "%.2f%%", value)

    private const val CACHE_KEY = "bond/lpr-y10.json"
}