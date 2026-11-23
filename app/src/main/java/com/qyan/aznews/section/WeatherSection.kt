package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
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

    private data class Forecast(
        val currentC: Double,
        val code: Int,
        val maxes: DoubleArray,
        val mins: DoubleArray,
    )

    private val cities = listOf(
        City("guangzhou", "广州", "", 23.1291, 113.2644),
        City("shenzhen", "深圳", "", 22.5431, 114.0579),
        City("zhuhai", "珠海", "", 22.2707, 113.5767),
        City("gz-tianhe", "广州天河", "区县", 23.1247, 113.3612),
        City("gz-liwan", "广州荔湾", "区县", 23.1259, 113.2436),
        City("sz-nanshan", "深圳南山", "区县", 22.5312, 113.9294),
        City("zj-chikan", "湛江赤坎", "区县", 21.2735, 110.3653),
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
    override val description = "默认广东（广州、深圳）。含一周冷暖与穿衣建议，1 小时内用本地缓存。"
    override val options = cities.map {
        SectionOption(it.id, it.label, it.group, pinned = it.group.isEmpty())
    }
    /** 新装与配置迁移后的默认：广东主要城市一周预报。 */
    override val defaultOptionIds = setOf("guangzhou", "shenzhen")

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
            "温度为即时值；其后为今日高低温、未来一周区间与穿衣建议"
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

    private suspend fun fetch(city: City): LineRow {
        val key = "weather/${city.id}.json"
        val cached = FeedCache.readFresh(key, FeedCache.WEATHER_TTL_MS)
        val forecast = if (cached != null) {
            parseOpenMeteoOrWttr(cached)
        } else {
            val remote = fetchRemote(city)
            FeedCache.write(key, remote.first)
            remote.second
        }
        return toRow(city, forecast)
    }

    private suspend fun fetchRemote(city: City): Pair<String, Forecast> {
        val errors = mutableListOf<String>()
        repeat(2) { attempt ->
            runCatching { fetchOpenMeteo(city) }
                .onSuccess { return it }
                .onFailure { errors += "open-meteo: ${it.message}" }
            if (attempt == 0) delay(400)
        }
        runCatching { fetchWttr(city) }
            .onSuccess { return it }
            .onFailure { errors += "wttr: ${it.message}" }
        val stale = FeedCache.readAny("weather/${city.id}.json")
        if (stale != null) {
            return stale to parseOpenMeteoOrWttr(stale)
        }
        error(errors.lastOrNull() ?: "天气暂时拿不到")
    }

    private fun fetchOpenMeteo(city: City): Pair<String, Forecast> {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${city.latitude}&longitude=${city.longitude}" +
            "&current=temperature_2m" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&timezone=Asia%2FShanghai&forecast_days=7"
        val body = Http.get(url)
        return body to parseOpenMeteo(body)
    }

    private fun fetchWttr(city: City): Pair<String, Forecast> {
        val url = "https://wttr.in/~${city.latitude},${city.longitude}?format=j1"
        val body = Http.get(url)
        return body to parseWttr(body)
    }

    private fun parseOpenMeteoOrWttr(body: String): Forecast {
        val json = JSONObject(body)
        return when {
            json.has("current") && json.has("daily") -> parseOpenMeteo(body)
            json.has("current_condition") && json.has("weather") -> parseWttr(body)
            else -> error("本地天气缓存格式无法识别")
        }
    }

    private fun parseOpenMeteo(body: String): Forecast {
        val json = JSONObject(body)
        val current = json.getJSONObject("current").getDouble("temperature_2m")
        val daily = json.getJSONObject("daily")
        val maxArr = daily.getJSONArray("temperature_2m_max")
        val minArr = daily.getJSONArray("temperature_2m_min")
        val code = daily.getJSONArray("weather_code").getInt(0)
        val maxes = DoubleArray(maxArr.length()) { maxArr.getDouble(it) }
        val mins = DoubleArray(minArr.length()) { minArr.getDouble(it) }
        return Forecast(current, code, maxes, mins)
    }

    private fun parseWttr(body: String): Forecast {
        val json = JSONObject(body)
        val current = json.getJSONArray("current_condition").getJSONObject(0)
        val currentC = current.getString("temp_C").toDouble()
        val weather = json.getJSONArray("weather")
        val maxes = DoubleArray(weather.length()) { weather.getJSONObject(it).getString("maxtempC").toDouble() }
        val mins = DoubleArray(weather.length()) { weather.getJSONObject(it).getString("mintempC").toDouble() }
        val code = wttrToWmo(current.optString("weatherCode").toIntOrNull() ?: 113)
        return Forecast(currentC, code, maxes, mins)
    }

    private fun toRow(city: City, forecast: Forecast): LineRow {
        val todayMax = forecast.maxes.firstOrNull() ?: forecast.currentC
        val todayMin = forecast.mins.firstOrNull() ?: forecast.currentC
        val weekMax = forecast.maxes.maxOrNull() ?: todayMax
        val weekMin = forecast.mins.minOrNull() ?: todayMin
        val trend = weekTemperatureTrend(forecast.maxes, forecast.mins)
        val dress = dressAdvice((todayMax + todayMin) / 2.0)
        return LineRow(
            name = city.label,
            value = weatherText(forecast.code),
            trailing = buildString {
                append("${forecast.currentC.roundToInt()}°")
                append("  今${todayMin.roundToInt()}~${todayMax.roundToInt()}°")
                append("  一周${weekMin.roundToInt()}~${weekMax.roundToInt()}°")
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

    /** wttr.in 天气码粗映射到 WMO 风格，够海报文案用。 */
    private fun wttrToWmo(code: Int): Int = when (code) {
        113 -> 0
        116 -> 2
        119, 122 -> 3
        143, 248, 260 -> 45
        176, 263, 266, 293, 296 -> 61
        299, 302, 305, 308, 356, 359 -> 65
        200, 386, 389, 392, 395 -> 95
        227, 230, 320, 323, 326, 329, 332, 335, 338, 368, 371 -> 71
        else -> 2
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
