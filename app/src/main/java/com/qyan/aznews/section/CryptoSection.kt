package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.abs

object CryptoSection : InfoSection {
    private data class Coin(
        val id: String,
        val label: String,
        /** 币安 USDT 交易对；null 表示按 1 USDT ≈ 1 USD 用汇率折算。 */
        val binanceSymbol: String?,
    )

    private val coins = listOf(
        Coin("bitcoin", "BTC", "BTCUSDT"),
        Coin("ethereum", "ETH", "ETHUSDT"),
        Coin("solana", "SOL", "SOLUSDT"),
        Coin("tether", "USDT", null),
    )

    override val id = "crypto"
    override val title = "主流币"
    override val description = "BTC/ETH 等人民币约价与 24h 涨跌。5 分钟内用本地缓存。"
    override val options = coins.map { SectionOption(it.id, it.label) }
    override val defaultOptionIds = setOf("bitcoin", "ethereum")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = coins.filter { it.id in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一种币")
        val body = FeedCache.readFresh(CACHE_KEY, FeedCache.CRYPTO_TTL_MS)
            ?: try {
                loadRemote(chosen).also { FeedCache.write(CACHE_KEY, it) }
            } catch (error: Exception) {
                FeedCache.readAny(CACHE_KEY) ?: throw error
            }
        val root = JSONObject(body)
        val usdCny = root.optDouble("usdCny")
        if (usdCny.isNaN() || usdCny <= 0) error("主流币汇率暂时拿不到")
        val tickers = root.optJSONObject("tickers") ?: JSONObject()
        val rows = chosen.mapNotNull { coin -> toRow(coin, tickers, usdCny) }
        if (rows.isEmpty()) error("主流币行情暂时拿不到")
        SectionPayload(
            banner = "主流币",
            heading = "加密",
            kind = PayloadKind.Lines,
            lines = rows,
            note = "人民币约价（USDT×美元兑人民币），行情来自币安公开数据",
        )
    }

    private fun loadRemote(chosen: List<Coin>): String {
        val symbols = chosen.mapNotNull { it.binanceSymbol }.distinct()
        val tickers = if (symbols.isEmpty()) {
            JSONObject()
        } else {
            fetchTickers(symbols)
        }
        val usdCny = fetchUsdCny()
        return JSONObject()
            .put("usdCny", usdCny)
            .put("tickers", tickers)
            .toString()
    }

    private fun fetchTickers(symbols: List<String>): JSONObject {
        val raw = symbols.joinToString(",", prefix = "[", postfix = "]") { "\"$it\"" }
        val encoded = URLEncoder.encode(raw, Charsets.UTF_8.name())
        val url = "$BINANCE_HOST/api/v3/ticker/24hr?symbols=$encoded"
        val array = JSONArray(Http.get(url))
        val out = JSONObject()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val symbol = item.optString("symbol")
            if (symbol.isNullOrBlank()) continue
            out.put(
                symbol,
                JSONObject()
                    .put("lastPrice", item.optString("lastPrice"))
                    .put("priceChangePercent", item.optString("priceChangePercent")),
            )
        }
        if (out.length() == 0) error("币安行情为空")
        return out
    }

    private fun fetchUsdCny(): Double {
        val cached = FeedCache.readFresh(FX_CACHE_KEY, FeedCache.FX_TTL_MS)
            ?: FeedCache.readAny(FX_CACHE_KEY)
        if (cached != null) {
            val json = JSONObject(cached)
            val rate = when {
                json.has("usdCny") -> json.optDouble("usdCny")
                json.has("rate") -> json.optDouble("rate")
                else -> Double.NaN
            }
            if (!rate.isNaN() && rate > 0) return rate
        }
        return runCatching {
            val json = JSONObject(Http.get("$FRANKFURTER/latest?from=USD&to=CNY"))
            json.getJSONObject("rates").getDouble("CNY")
        }.getOrElse {
            val json = JSONObject(Http.get("https://open.er-api.com/v6/latest/USD"))
            if (json.optString("result") != "success") error("汇率返回异常")
            val rates = json.optJSONObject("rates") ?: json.getJSONObject("conversion_rates")
            rates.getDouble("CNY")
        }
    }

    private fun toRow(coin: Coin, tickers: JSONObject, usdCny: Double): LineRow? {
        if (coin.binanceSymbol == null) {
            return LineRow(
                name = coin.label,
                value = formatCny(usdCny),
                trailing = "≈1 USD",
                tone = Tone.Flat,
            )
        }
        val node = tickers.optJSONObject(coin.binanceSymbol) ?: return null
        val lastUsdt = node.optString("lastPrice").toDoubleOrNull() ?: return null
        if (lastUsdt <= 0) return null
        val change = node.optString("priceChangePercent").toDoubleOrNull() ?: Double.NaN
        val trailing = if (change.isNaN()) "--" else String.format(Locale.US, "%+.2f%%", change)
        return LineRow(
            name = coin.label,
            value = formatCny(lastUsdt * usdCny),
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

    /** 币安公开行情域名，大陆通常可直连；api.binance.com 在大陆常超时。 */
    private const val BINANCE_HOST = "https://data-api.binance.vision"
    private const val FRANKFURTER = "https://api.frankfurter.dev/v1"
    private const val FX_CACHE_KEY = "fx/rates-v3.json"
    private const val CACHE_KEY = "crypto/binance-cny-v1.json"
}
