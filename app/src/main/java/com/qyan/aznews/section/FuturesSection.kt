package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

/** 螺纹钢、沪金主力连续合约（新浪期货连续）。 */
object FuturesSection : InfoSection {
    private data class Contract(val code: String, val label: String)

    private val contracts = listOf(
        Contract("RB0", "螺纹钢"),
        Contract("AU0", "沪金"),
    )

    override val id = "futures"
    override val title = "期货主力"
    override val description = "螺纹钢、沪金连续合约参考价。3 分钟内用本地缓存。"
    override val options = contracts.map { SectionOption(it.code, it.label) }
    override val defaultOptionIds = setOf("RB0", "AU0")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = contracts.filter { it.code in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一个合约")
        val quotes = fetchQuotes(chosen.map { it.code })
        val rows = chosen.mapNotNull { c -> toRow(c, quotes[c.code]) }
        if (rows.isEmpty()) error("期货行情暂时拿不到")
        SectionPayload(
            banner = "期货",
            heading = "期货",
            kind = PayloadKind.Lines,
            lines = rows,
            note = "连续合约为新浪行情参考价，非下单价",
        )
    }

    private data class Quote(val name: String, val price: Double, val percent: Double?)

    private fun fetchQuotes(codes: List<String>): Map<String, Quote> {
        val key = "futures/${codes.sorted().joinToString("_")}.txt"
        val body = FeedCache.readFresh(key, FeedCache.STOCK_TTL_MS)
            ?: try {
                val list = codes.joinToString(",")
                Http.get(
                    "https://hq.sinajs.cn/list=$list",
                    mapOf("Referer" to "https://finance.sina.com.cn"),
                ).also { FeedCache.write(key, it) }
            } catch (error: Exception) {
                FeedCache.readAny(key) ?: throw error
            }
        return parseSina(body)
    }

    private fun parseSina(text: String): Map<String, Quote> {
        val pattern = Regex("""hq_str_(\w+)="([^"]*)"""")
        return pattern.findAll(text).mapNotNull { match ->
            val code = match.groupValues[1]
            val parts = match.groupValues[2].split(",")
            if (parts.size < 9) return@mapNotNull null
            val name = parts[0].ifBlank { code }
            val settle = parts.getOrNull(2)?.toDoubleOrNull()
            val last = parts.getOrNull(8)?.toDoubleOrNull() ?: return@mapNotNull null
            val pct = if (settle != null && abs(settle) > 0.0001) {
                (last - settle) / settle * 100.0
            } else {
                null
            }
            code to Quote(name, last, pct)
        }.toMap()
    }

    private fun toRow(contract: Contract, quote: Quote?): LineRow? {
        if (quote == null) return null
        val pct = quote.percent
        return LineRow(
            name = contract.label,
            value = formatPrice(quote.price),
            trailing = if (pct == null) "--" else String.format(Locale.US, "%+.2f%%", pct),
            tone = when {
                pct == null || abs(pct) < 0.005 -> Tone.Flat
                pct > 0 -> Tone.Up
                else -> Tone.Down
            },
        )
    }

    private fun formatPrice(value: Double): String = when {
        value >= 1000 -> String.format(Locale.US, "%.0f", value)
        value >= 100 -> String.format(Locale.US, "%.2f", value)
        else -> String.format(Locale.US, "%.4f", value)
    }
}