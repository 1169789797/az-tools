package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

object CryptoSection : InfoSection {
    private data class Coin(val id: String, val label: String)

    private val coins = listOf(
        Coin("bitcoin", "BTC"),
        Coin("ethereum", "ETH"),
        Coin("solana", "SOL"),
        Coin("tether", "USDT"),
    )

    override val id = "crypto"
    override val title = "主流币"
    override val description = "BTC/ETH 等人民币现价与 24h 涨跌。5 分钟内用本地缓存。"
    override val options = coins.map { SectionOption(it.id, it.label) }
    override val defaultOptionIds = setOf("bitcoin", "ethereum")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = coins.filter { it.id in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一种币")
        val body = FeedCache.readFresh(CACHE_KEY, FeedCache.CRYPTO_TTL_MS)
            ?: try {
                val ids = chosen.joinToString(",") { it.id }
                Http.get(
                    "https://api.coingecko.com/api/v3/simple/price" +
                        "?ids=$ids&vs_currencies=cny&include_24hr_change=true",
                ).also { FeedCache.write(CACHE_KEY, it) }
            } catch (error: Exception) {
                FeedCache.readAny(CACHE_KEY) ?: throw error
            }
        val root = JSONObject(body)
        val rows = chosen.mapNotNull { coin -> toRow(coin, root.optJSONObject(coin.id)) }
        if (rows.isEmpty()) error("主流币行情暂时拿不到")
        SectionPayload(
            banner = "主流币",
            heading = "加密",
            kind = PayloadKind.Lines,
            lines = rows,
            note = "人民币计价，数据来自 CoinGecko",
        )
    }

    private fun toRow(coin: Coin, node: JSONObject?): LineRow? {
        if (node == null) return null
        val price = node.optDouble("cny")
        if (price.isNaN() || price <= 0) return null
        val change = node.optDouble("cny_24h_change")
        val trailing = if (change.isNaN()) "--" else String.format(Locale.US, "%+.2f%%", change)
        return LineRow(
            name = coin.label,
            value = formatCny(price),
            trailing = trailing,
            tone = when {
                change.isNaN() || abs(change) < 0.05 -> Tone.Flat
                change > 0 -> Tone.Up
                else -> Tone.Down
            },
        )
    }

    private fun formatCny(value: Double): String = when {
        value >= 10000 -> String.format(Locale.US, "%.0f", value)
        value >= 100 -> String.format(Locale.US, "%.2f", value)
        else -> String.format(Locale.US, "%.4f", value)
    }

    private const val CACHE_KEY = "crypto/cny.json"
}