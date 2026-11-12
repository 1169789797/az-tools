package com.qyan.aznews.section

import org.json.JSONArray
import org.json.JSONObject

data class ManualNewsDraft(
    val date: String,
    val quote: String,
    val lines: List<String>,
)

object ManualNews {
    private val lineNumberPrefix = Regex("""^\d+[、.,．)\s]+""")

    fun normalizeLine(raw: String): String {
        return raw.trim().replace(lineNumberPrefix, "").trim()
    }

    fun parseLines(text: String): List<String> {
        return text.lineSequence()
            .map { normalizeLine(it) }
            .filter { it.isNotBlank() }
            .toList()
    }

    fun linesToText(lines: List<String>): String = lines.joinToString("\n")

    fun encode(date: String, items: List<String>, quote: String?): String {
        val news = JSONArray()
        items.forEach { news.put(it) }
        val data = JSONObject()
            .put("date", date)
            .put("source", "manual")
            .put("news", news)
            .put("tip", quote.orEmpty())
        return JSONObject()
            .put("code", 200)
            .put("manual", true)
            .put("data", data)
            .toString()
    }

    fun isManualBody(body: String): Boolean {
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return false
        if (root.optBoolean("manual", false)) return true
        return root.optJSONObject("data")?.optString("source") == "manual"
    }
}
