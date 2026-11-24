package com.qyan.aznews.section

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.qyan.aznews.data.FeedCache

object GlobalIndexSection : InfoSection {
    private data class Symbol(val code: String, val label: String, val group: String)

    private val symbols = listOf(
        Symbol("hkHSI", "恒生指数", "港股"),
        Symbol("usDJI", "道琼斯", "美股"),
        Symbol("usIXIC", "纳斯达克", "美股"),
        Symbol("usINX", "标普500", "美股"),
    )

    override val id = "global_index"
    override val title = "港美指数"
    override val description = "恒生、道琼斯、纳斯达克、标普500。3 分钟内用本地缓存。"
    override val options = symbols.map { SectionOption(it.code, it.label, it.group) }
    override val defaultOptionIds = setOf("hkHSI", "usDJI", "usIXIC")

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.IO) {
        val chosen = symbols.filter { it.code in selectedOptionIds }
        if (chosen.isEmpty()) error("请至少选一个指数")
        val quotes = GtimgQuotes.loadQuotes(
            chosen.map { it.code },
            cachePrefix = "global_index",
            ttlMs = FeedCache.STOCK_TTL_MS,
        )
        val rows = chosen.mapNotNull { sym -> GtimgQuotes.toLineRow(sym.label, quotes[sym.code]) }
        if (rows.isEmpty()) error("港美指数暂时拿不到")
        val time = quotes.values.firstNotNullOfOrNull { it.timeLabel }
        SectionPayload(
            banner = "港美指数",
            heading = "港美指数",
            kind = PayloadKind.Lines,
            lines = rows,
            note = listOfNotNull(time?.let { "行情 $it" }, "红涨绿跌").joinToString("  ·  "),
        )
    }
}