package com.qyan.aznews.section

import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.net.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class NewsHistoryItem(
    val date: String,
    val label: String,
    val headline: String,
    val items: List<String>,
    val quote: String?,
)

data class NewsCacheInfo(
    val summary: String,
    val history: List<NewsHistoryItem>,
    val todayCount: Int = 0,
    val todayIsManual: Boolean = false,
)

object NewsSection : InfoSection {
    private val zone = ZoneId.of("Asia/Shanghai")
    private val clockFormat = DateTimeFormatter.ofPattern("M月d日 HH:mm")

    /** 官方文档推荐的公共实例，主域名在部分地区易超时或被墙。 */
    private val newsEndpoints = listOf(
        "https://60s.viki.moe/v2/60s",
        "https://60s.7se.cn/v2/60s",
        "https://60s.crystelf.top/v2/60s",
        "https://60s.zellon.top/v2/60s",
    )

    private val counts = listOf(15, 20, 25, 30)

    override val id = "news"
    override val title = "每日要闻"
    override val description = "同一天只请求一次，按日期留在手机上，可回看近 90 天。"
    override val options = counts.map { SectionOption(it.toString(), "${it}条") }
    override val defaultOptionIds = setOf(counts.first().toString())
    override val singleChoice = true

    private fun countOf(selectedOptionIds: Set<String>): Int {
        return selectedOptionIds.firstOrNull()?.toIntOrNull()?.takeIf { it in counts } ?: counts.first()
    }

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload {
        val payload = load(force = false)
        return payload.copy(news = payload.news.take(countOf(selectedOptionIds)))
    }

    suspend fun load(force: Boolean): SectionPayload = withContext(Dispatchers.IO) {
        val today = LocalDate.now(zone).toString()
        if (!force) {
            readManualBody(today)?.let { return@withContext parse(it) }
            FeedCache.readAny("news/$today.json")?.let { return@withContext parse(it) }
            val meta = readMeta()
            if (meta != null && System.currentTimeMillis() - meta.fetchedAt < FeedCache.NEWS_RETRY_MS) {
                FeedCache.readAny("news/${meta.apiDate}.json")?.let { return@withContext parse(it) }
            }
        }
        val body = runCatching { fetchRemoteBody() }.getOrElse { error ->
            readCachedFallback(today)?.let { return@withContext parse(it) }
            throw error
        }
        val apiDate = runCatching {
            JSONObject(body).getJSONObject("data").optString("date")
        }.getOrDefault("").ifBlank { today }
        FeedCache.write("news/$apiDate.json", body)
        FeedCache.write(
            "news/meta.json",
            JSONObject()
                .put("fetchedAt", System.currentTimeMillis())
                .put("apiDate", apiDate)
                .toString(),
        )
        FeedCache.pruneNews(LocalDate.now(zone))
        parse(body)
    }

    fun inspect(): NewsCacheInfo {
        val today = LocalDate.now(zone).toString()
        val history = FeedCache.allNewsDates().mapNotNull { date ->
            val body = readBodyForDate(date) ?: return@mapNotNull null
            val payload = runCatching { parse(body) }.getOrNull() ?: return@mapNotNull null
            val manual = ManualNews.isManualBody(body)
            NewsHistoryItem(
                date = date,
                label = prettyDate(date) + if (manual) " · 手动" else "",
                headline = payload.news.firstOrNull().orEmpty(),
                items = payload.news,
                quote = payload.quote,
            )
        }
        val todayManualAt = FeedCache.modifiedAt(manualPath(today))
        val todaySavedAt = FeedCache.modifiedAt("news/$today.json")
        val meta = readMeta()
        val todayBody = readBodyForDate(today)
        val todayPayload = todayBody?.let { runCatching { parse(it) }.getOrNull() }
        val todayIsManual = todayBody != null && ManualNews.isManualBody(todayBody)
        val summary = when {
            todayIsManual && todayManualAt != null ->
                "今天用手动要闻（${formatTime(todayManualAt)} 保存），生成不会请求接口。可进「手动编辑」修改或清除。"
            todaySavedAt != null ->
                "今天的要闻已在本地（${formatTime(todaySavedAt)} 获取）。再次生成直接用这份，不会请求接口。"
            meta != null && meta.apiDate != today &&
                System.currentTimeMillis() - meta.fetchedAt < FeedCache.NEWS_RETRY_MS ->
                "今天的要闻还没更新，先用 ${prettyDate(meta.apiDate)} 的内容。半小时内不会重复请求。"
            history.isNotEmpty() ->
                "还没有今天的要闻。生成时会请求一次；也可用手动编辑，不依赖接口。"
            else ->
                "还没有存过要闻。可手动编辑，或第一次生成时请求接口。"
        }
        return NewsCacheInfo(
            summary = summary,
            history = history,
            todayCount = todayPayload?.news?.size ?: 0,
            todayIsManual = todayIsManual,
        )
    }

    fun hasManualFor(date: String = LocalDate.now(zone).toString()): Boolean =
        readManualBody(date) != null

    fun loadFromApiCache(date: String = LocalDate.now(zone).toString()): ManualNewsDraft? {
        val body = FeedCache.readAny("news/$date.json") ?: return null
        val payload = runCatching { parse(body) }.getOrNull() ?: return null
        return ManualNewsDraft(
            date = date,
            quote = payload.quote.orEmpty(),
            lines = payload.news,
        )
    }

    fun loadDraft(date: String = LocalDate.now(zone).toString()): ManualNewsDraft {
        readManualBody(date)?.let { body ->
            val payload = parse(body)
            return ManualNewsDraft(
                date = date,
                quote = payload.quote.orEmpty(),
                lines = payload.news,
            )
        }
        FeedCache.readAny("news/$date.json")?.let { body ->
            val payload = runCatching { parse(body) }.getOrNull()
            if (payload != null) {
                return ManualNewsDraft(
                    date = date,
                    quote = payload.quote.orEmpty(),
                    lines = payload.news,
                )
            }
        }
        return ManualNewsDraft(date = date, quote = "", lines = emptyList())
    }

    fun saveManual(date: String, items: List<String>, quote: String?) {
        val cleaned = items.map { ManualNews.normalizeLine(it) }.filter { it.isNotBlank() }
        if (cleaned.isEmpty()) error("至少写一条要闻")
        val body = ManualNews.encode(date, cleaned, quote?.trim()?.ifBlank { null })
        FeedCache.write(manualPath(date), body)
        FeedCache.pruneNews(LocalDate.now(zone))
    }

    fun clearManual(date: String = LocalDate.now(zone).toString()) {
        FeedCache.delete(manualPath(date))
    }

    private fun manualPath(date: String) = "news/manual/$date.json"

    private fun readManualBody(date: String): String? = FeedCache.readAny(manualPath(date))

    private fun readBodyForDate(date: String): String? {
        readManualBody(date)?.let { return it }
        return FeedCache.readAny("news/$date.json")
    }

    private fun fetchRemoteBody(): String {
        var last: Throwable? = null
        for (url in newsEndpoints) {
            val result = runCatching {
                val body = Http.get(url)
                validateNewsApiBody(body)
                body
            }
            result.onSuccess { return it }
            result.onFailure { last = it }
        }
        throw last ?: IllegalStateException("要闻接口不可用")
    }

    private fun readCachedFallback(today: String): String? {
        FeedCache.readAny("news/$today.json")?.let { return it }
        val meta = readMeta()
        meta?.apiDate?.let { date ->
            FeedCache.readAny("news/$date.json")?.let { return it }
        }
        return FeedCache.newsDates().maxOrNull()?.let { FeedCache.readAny("news/$it.json") }
    }

    internal fun validateNewsApiBody(body: String) {
        val root = JSONObject(body)
        val code = root.optInt("code", 0)
        if (code != 200) {
            val message = root.optString("message").trim()
            error(message.ifBlank { "要闻接口返回错误（$code）" })
        }
        val array = root.getJSONObject("data").getJSONArray("news")
        if (array.length() == 0) error("今天没有读到要闻")
    }

    private fun parse(body: String): SectionPayload {
        val data = JSONObject(body).getJSONObject("data")
        val array = data.getJSONArray("news")
        val items = buildList {
            for (i in 0 until array.length()) {
                val text = array.optString(i).trim()
                if (text.isNotEmpty()) add(text)
            }
        }
        if (items.isEmpty()) error("今天没有读到要闻")
        val tip = data.optString("tip").trim().ifBlank { null }
        val apiDate = data.optString("date")
        val today = LocalDate.now(zone).toString()
        val manual = data.optString("source") == "manual" || ManualNews.isManualBody(body)
        val note = when {
            manual -> "手动编辑的要闻"
            apiDate.isNotBlank() && apiDate != today -> "要闻日期 ${prettyDate(apiDate)}"
            else -> null
        }
        return SectionPayload(
            banner = "每日60秒读懂世界",
            heading = "今日要闻",
            kind = PayloadKind.News,
            news = items,
            note = note,
            quote = tip,
        )
    }

    private data class Meta(val fetchedAt: Long, val apiDate: String)

    private fun readMeta(): Meta? {
        val raw = FeedCache.readAny("news/meta.json") ?: return null
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        val date = json.optString("apiDate")
        if (date.isBlank()) return null
        return Meta(json.optLong("fetchedAt"), date)
    }

    private fun formatTime(millis: Long): String {
        return Instant.ofEpochMilli(millis).atZone(zone).format(clockFormat)
    }

    private fun prettyDate(date: String): String {
        val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
        return "${parsed.monthValue}月${parsed.dayOfMonth}日"
    }
}
