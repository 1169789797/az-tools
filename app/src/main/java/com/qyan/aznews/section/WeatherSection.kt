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

object WeatherSection : InfoSection {
    private data class City(
        val id: String,
        val label: String,
        val group: String,
        val latitude: Double,
        val longitude: Double,
    )

    private val cities = listOf(
        City("gz-tianhe", "广州天河", "", 23.1247, 113.3612),
        City("gz-liwan", "广州荔湾", "", 23.1259, 113.2436),
        City("sz-nanshan", "深圳南山", "", 22.5312, 113.9294),
        City("zhuhai", "珠海", "其他", 22.2707, 113.5767),
        City("zj-chikan", "湛江赤坎", "其他", 21.2735, 110.3653),
        City("guangzhou", "广州", "其他", 23.1291, 113.2644),
        City("shenzhen", "深圳", "其他", 22.5431, 114.0579),
        City("beijing", "北京", "其他", 39.9042, 116.4074),
        City("shanghai", "上海", "其他", 31.2304, 121.4737),
        City("hangzhou", "杭州", "其他", 30.2741, 120.1551),
        City("chengdu", "成都", "其他", 30.5728, 104.0668),
        City("wuhan", "武汉", "其他", 30.5928, 114.3055),
        City("xian", "西安", "其他", 34.3416, 108.9398),
        City("changsha", "长沙", "其他", 28.2282, 112.9388),
    )

    override val id = "weather"
    override val title = "天气"
    override val description = "广州天河、荔湾，深圳南山。含一周冷暖与穿衣建议，1 小时内用本地缓存。"
    override val options = cities.map {
        SectionOption(it.id, it.label, it.group, pinned = it.group.isEmpty())
    }
    override val defaultOptionIds = setOf("gz-tianhe", "gz-liwan", "sz-nanshan")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = cities.filter { it.id in selectedOptionIds }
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
        if (rows.isEmpty()) error("天气暂时拿不到")
        val note = if (failed.isEmpty()) {
            "温度为即时值；其后为今日高低温、未来一周变冷/变热与穿衣建议"
        } else {
            "未取到：${failed.joinToString("、")}"
        }
        SectionPayload(
            banner = "城市天气",
            heading = "天气",
            kind = PayloadKind.Lines,
            lines = rows,
            note = note,
        )
    }

    private fun fetch(city: City): LineRow {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${city.latitude}&longitude=${city.longitude}" +
            "&current=temperature_2m" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&timezone=Asia%2FShanghai&forecast_days=7"
        val key = "weather/${city.id}.json"
        val body = FeedCache.readFresh(key, FeedCache.WEATHER_TTL_MS)
            ?: try {
                Http.get(url).also { FeedCache.write(key, it) }
            } catch (error: Exception) {
                FeedCache.readAny(key) ?: throw error
            }
        val json = JSONObject(body)
        val current = json.getJSONObject("current").getDouble("temperature_2m")
        val daily = json.getJSONObject("daily")
        val maxArr = daily.getJSONArray("temperature_2m_max")
        val minArr = daily.getJSONArray("temperature_2m_min")
        val code = daily.getJSONArray("weather_code").getInt(0)
        val max = maxArr.getDouble(0)
        val min = minArr.getDouble(0)
        val maxes = DoubleArray(maxArr.length()) { maxArr.getDouble(it) }
        val mins = DoubleArray(minArr.length()) { minArr.getDouble(it) }
        val trend = weekTemperatureTrend(maxes, mins)
        val dress = dressAdvice((max + min) / 2.0)
        return LineRow(
            name = city.label,
            value = weatherText(code),
            trailing = buildString {
                append("${current.roundToInt()}°  ${min.roundToInt()}~${max.roundToInt()}°")
                append("  ")
                append(trend)
                append("  ")
                append(dress)
            },
        )
    }

    /** 对比近三日前后段均温，判断未来一周偏冷还是偏热。 */
    private fun weekTemperatureTrend(maxes: DoubleArray, mins: DoubleArray): String {
        val days = minOf(maxes.size, mins.size)
        if (days < 4) return "周温—"
        val head = (0 until minOf(3, days)).map { (maxes[it] + mins[it]) / 2.0 }.average()
        val tail = ((days - 3) until days).map { (maxes[it] + mins[it]) / 2.0 }.average()
        val delta = tail - head
        return when {
            delta >= 1.5 -> "变热"
            delta <= -1.5 -> "变冷"
            else -> "平稳"
        }
    }

    /** 按今日预报均温给出简短穿衣建议。 */
    private fun dressAdvice(meanC: Double): String = when {
        meanC >= 28 -> "宜短袖"
        meanC >= 24 -> "宜薄衫"
        meanC >= 20 -> "宜长袖"
        meanC >= 15 -> "宜外套"
        meanC >= 10 -> "宜厚外套"
        meanC >= 5 -> "宜棉服"
        else -> "宜羽绒"
    }

    private fun weatherText(code: Int): String = when (code) {
        0 -> "晴"
        1 -> "大部晴朗"
        2 -> "多云"
        3 -> "阴"
        45, 48 -> "雾"
        51, 53, 55, 56, 57 -> "毛毛雨"
        61, 80 -> "小雨"
        63, 81 -> "中雨"
        65, 82 -> "大雨"
        66, 67 -> "冻雨"
        71, 85 -> "小雪"
        73 -> "中雪"
        75, 86 -> "大雪"
        77 -> "雪粒"
        95 -> "雷雨"
        96, 99 -> "雷雨冰雹"
        else -> "天气"
    }
}
