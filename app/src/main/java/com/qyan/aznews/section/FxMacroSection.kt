package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

/** 离岸人民币（USD/CNH）与美元指数（DXY）。 */
object FxMacroSection : InfoSection {
    override val id = "fx_macro"
    override val title = "离岸·美指"
    override val description = "1 美元兑离岸人民币、美元指数。1 小时内用本地缓存。"
    override val options: List<SectionOption> = emptyList()
    override val defaultOptionIds: Set<String> = emptySet()

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val snapshot = fetchSnapshot()
        SectionPayload(
            banner = "宏观汇率",
            heading = "离岸·美指",
            kind = PayloadKind.Lines,
            lines = listOf(
                LineRow(
                    name = "美元/离岸人民币",
                    value = "1美元≈${money2(snapshot.cnhPerUsd)}元",
                    trailing = snapshot.cnhNote,
                    tone = snapshot.cnhTone,
                ),
                LineRow(
                    name = "美元指数 DXY",
                    value = money2(snapshot.dxy),
                    trailing = snapshot.dxyTrailing,
                    tone = snapshot.dxyTone,
                ),
            ),
            note = "离岸价为离岸市场参考；美指为广义美元强弱指标",
        )
    }

    private data class Snapshot(
        val cnhPerUsd: Double,
        val cnhNote: String,
        val cnhTone: Tone,
        val dxy: Double,
        val dxyTrailing: String,
        val dxyTone: Tone,
    )

    private fun fetchSnapshot(): Snapshot {
        val body = FeedCache.readFresh(CACHE_KEY, FeedCache.FX_TTL_MS)
            ?: try {
                loadRemote().also { FeedCache.write(CACHE_KEY, it) }
            } catch (error: Exception) {
                FeedCache.readAny(CACHE_KEY) ?: throw error
            }
        return decode(body)
    }

    private fun loadRemote(): String {
        val er = JSONObject(Http.get("https://open.er-api.com/v6/latest/USD"))
        if (er.optString("result") != "success") error("离岸人民币接口异常")
        val rates = er.getJSONObject("rates")
        val cnh = rates.optDouble("CNH")
        if (cnh.isNaN() || cnh <= 0) error("未返回离岸人民币")
        val dxyJson = JSONObject(
            Http.get("https://push2.eastmoney.com/api/qt/stock/get?secid=100.UDI&fields=f43,f170"),
        )
        val dxyData = dxyJson.optJSONObject("data") ?: error("美元指数暂时拿不到")
        val dxy = dxyData.getInt("f43") / 100.0
        val dxyPct = dxyData.optInt("f170") / 100.0
        return JSONObject().apply {
            put("cnhPerUsd", cnh)
            put("dxy", dxy)
            put("dxyPct", dxyPct)
        }.toString()
    }

    private fun decode(body: String): Snapshot {
        val json = JSONObject(body)
        val cnh = json.getDouble("cnhPerUsd")
        val dxy = json.getDouble("dxy")
        val dxyPct = json.optDouble("dxyPct")
        return Snapshot(
            cnhPerUsd = cnh,
            cnhNote = "离岸参考",
            cnhTone = Tone.Flat,
            dxy = dxy,
            dxyTrailing = if (dxyPct.isNaN()) "" else String.format(Locale.US, "%+.2f%%", dxyPct),
            dxyTone = when {
                dxyPct.isNaN() || abs(dxyPct) < 0.005 -> Tone.Flat
                dxyPct > 0 -> Tone.Up
                else -> Tone.Down
            },
        )
    }

    private fun money2(value: Double) = String.format(Locale.US, "%.2f", value)

    private const val CACHE_KEY = "fx_macro/snapshot.json"
}