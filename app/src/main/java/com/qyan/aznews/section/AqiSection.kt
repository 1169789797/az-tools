package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.roundToInt

object AqiSection : InfoSection {
    override val id = "aqi"
    override val title = "空气质量"
    override val description = "美国 AQI 与 PM2.5。默认广州、深圳；1 小时内用本地缓存。"
    override val options = SectionCities.options(pinnedGroups = setOf("", "其他"))
    override val defaultOptionIds = setOf("guangzhou", "shenzhen")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = SectionCities.all.filter { it.id in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一个城市")
        val results = coroutineScope {
            chosen.map { city ->
                async { city to runCatching { fetch(city) } }
            }.awaitAll()
        }
        val rows = mutableListOf<LineRow>()
        val failed = mutableListOf<String>()
        results.forEach { (city, result) ->
            result.onSuccess { rows += it }.onFailure { failed += city.label }
        }
        if (rows.isEmpty()) error("空气质量暂时拿不到")
        SectionPayload(
            banner = "空气质量",
            heading = "空气质量",
            kind = PayloadKind.Lines,
            lines = rows,
            note = buildString {
                append("AQI 为 US 标准，仅供参考")
                if (failed.isNotEmpty()) append("  ·  未取到：").append(failed.joinToString("、"))
            },
        )
    }

    private fun fetch(city: SectionCity): LineRow {
        val key = "aqi/${city.id}.json"
        val body = FeedCache.readFresh(key, FeedCache.WEATHER_TTL_MS)
            ?: try {
                val url = "https://air-quality-api.open-meteo.com/v1/air-quality" +
                    "?latitude=${city.latitude}&longitude=${city.longitude}" +
                    "&current=us_aqi,pm2_5"
                Http.get(url).also { FeedCache.write(key, it) }
            } catch (error: Exception) {
                FeedCache.readAny(key) ?: throw error
            }
        val json = JSONObject(body)
        val current = json.getJSONObject("current")
        val aqi = current.optDouble("us_aqi").takeIf { !it.isNaN() }?.roundToInt() ?: error("无 AQI")
        val pm25 = current.optDouble("pm2_5").takeIf { !it.isNaN() }
        val level = levelOf(aqi)
        return LineRow(
            name = city.label,
            value = "AQI $aqi（$level）",
            trailing = pm25?.let { "PM2.5 ${String.format("%.1f", it)}μg/m³" }.orEmpty(),
        )
    }

    private fun levelOf(aqi: Int): String = when {
        aqi <= 50 -> "优"
        aqi <= 100 -> "良"
        aqi <= 150 -> "轻度污染"
        aqi <= 200 -> "中度污染"
        aqi <= 300 -> "重度污染"
        else -> "严重污染"
    }
}