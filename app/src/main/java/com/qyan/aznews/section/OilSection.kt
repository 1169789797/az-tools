package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

object OilSection : InfoSection {
    private val provinces = listOf(
        "北京", "天津", "上海", "重庆", "河北", "山西", "辽宁", "吉林", "黑龙江",
        "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南",
        "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海",
        "内蒙古", "广西", "宁夏", "新疆", "西藏",
    )

    override val id = "oil"
    override val title = "油价"
    override val description = "92#、95# 汽油和 0# 柴油。其他省份点筛选再选，12 小时内用本地缓存。"
    override val options = listOf("广东", "广西").map { SectionOption(it, it) } +
        provinces.filter { it != "广东" && it != "广西" }
            .map { SectionOption(it, it, group = "其他省份", pinned = false) }
    override val defaultOptionIds = setOf("广东", "广西")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val wanted = provinces.filter { it in selectedOptionIds }
        if (wanted.isEmpty()) error("请至少选一个省份")
        val url = "https://datacenter-web.eastmoney.com/api/data/v1/get" +
            "?reportName=RPTA_WEB_YJ_JH" +
            "&columns=CITYNAME,V0,V92,V95,ZDE0,ZDE92,ZDE95,DIM_DATE" +
            "&pageNumber=1&pageSize=50" +
            "&sortColumns=DIM_DATE&sortTypes=-1" +
            "&source=WEB&client=WEB"
        val body = FeedCache.readFresh("oil/latest.json", FeedCache.OIL_TTL_MS)
            ?: try {
                Http.get(url, mapOf("Referer" to "https://data.eastmoney.com/"))
                    .also { FeedCache.write("oil/latest.json", it) }
            } catch (error: Exception) {
                FeedCache.readAny("oil/latest.json") ?: throw error
            }
        val root = JSONObject(body)
        if (!root.optBoolean("success")) error("油价数据暂时拿不到")
        val array = root.getJSONObject("result").getJSONArray("data")
        var latest = ""
        for (i in 0 until array.length()) {
            val date = array.getJSONObject(i).optString("DIM_DATE")
            if (date > latest) latest = date
        }
        if (latest.isBlank()) error("油价数据是空的")
        val byName = linkedMapOf<String, JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            if (!item.optString("DIM_DATE").startsWith(latest.take(10))) continue
            val name = item.optString("CITYNAME")
            if (name.isNotBlank() && name !in byName) byName[name] = item
        }
        val rows = wanted.mapNotNull { name ->
            val item = byName[name] ?: return@mapNotNull null
            CellRow(
                name = name,
                cells = listOfNotNull(
                    cell("92#", item, "V92", "ZDE92"),
                    cell("95#", item, "V95", "ZDE95"),
                    cell("0#", item, "V0", "ZDE0"),
                ),
            )
        }
        if (rows.isEmpty()) error("选中的省份这次没有价格")
        val missing = wanted.filter { name -> rows.none { it.name == name } }
        val day = latest.take(10).replace('-', '.')
        val note = buildString {
            append(day)
            append(" 零售价，单位元/升")
            if (missing.isNotEmpty()) append("  ·  未取到：").append(missing.joinToString("、"))
        }
        SectionPayload(
            banner = "今日油价",
            heading = "油价",
            kind = PayloadKind.Cells,
            cells = rows,
            columns = listOf("92#", "95#", "0#"),
            note = note,
        )
    }

    private fun cell(label: String, item: JSONObject, priceKey: String, deltaKey: String): Cell? {
        val price = item.optDouble(priceKey, Double.NaN)
        if (price.isNaN()) return null
        val delta = item.optDouble(deltaKey, Double.NaN)
        val tone = when {
            delta.isNaN() || abs(delta) < 0.0005 -> Tone.Flat
            delta > 0 -> Tone.Up
            else -> Tone.Down
        }
        val deltaText = when {
            delta.isNaN() -> ""
            tone == Tone.Flat -> "（持平）"
            else -> "（${String.format(Locale.US, "%+.2f", delta)}）"
        }
        return Cell(
            label = label,
            value = String.format(Locale.US, "%.2f", price),
            delta = deltaText,
            tone = tone,
            inlineDelta = true,
        )
    }
}
