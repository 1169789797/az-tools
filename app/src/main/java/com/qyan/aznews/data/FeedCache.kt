package com.qyan.aznews.data

import android.content.Context
import java.io.File
import java.time.LocalDate

/**
 * 资讯原文存在应用私有目录。要闻按日期留档，其余板块按文件修改时间判断是否过期。
 */
object FeedCache {
    const val OIL_TTL_MS = 12 * 60 * 60 * 1000L
    const val WEATHER_TTL_MS = 60 * 60 * 1000L
    const val STOCK_TTL_MS = 3 * 60 * 1000L
    const val GOLD_TTL_MS = 60 * 60 * 1000L
    const val FX_TTL_MS = 60 * 60 * 1000L
    const val CRYPTO_TTL_MS = 5 * 60 * 1000L
    const val NEWS_RETRY_MS = 30 * 60 * 1000L
    private const val NEWS_KEEP_DAYS = 90L

    private lateinit var root: File
    private lateinit var appContext: Context

    fun init(context: Context) {
        val app = context.applicationContext
        if (!::root.isInitialized) {
            root = File(app.filesDir, "feed").apply { mkdirs() }
        }
        appContext = app
    }

    fun requireAppContext(): Context {
        check(::appContext.isInitialized) { "FeedCache.init 尚未调用" }
        return appContext
    }

    fun readFresh(path: String, maxAgeMillis: Long): String? {
        val file = file(path)
        if (!file.isFile) return null
        val age = System.currentTimeMillis() - file.lastModified()
        if (age > maxAgeMillis) return null
        return runCatching { file.readText() }.getOrNull()
    }

    fun readAny(path: String): String? {
        val file = file(path)
        if (!file.isFile) return null
        return runCatching { file.readText() }.getOrNull()
    }

    fun modifiedAt(path: String): Long? {
        val file = file(path)
        return if (file.isFile) file.lastModified() else null
    }

    fun write(path: String, text: String) {
        val file = file(path)
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        if (file.exists() && !file.delete()) {
            file.writeText(text)
            tmp.delete()
            return
        }
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }

    fun newsDates(): List<String> {
        val dir = file("news")
        if (!dir.isDirectory) return emptyList()
        return dir.listFiles().orEmpty()
            .map { it.name }
            .filter { it.matches(Regex("""\d{4}-\d{2}-\d{2}\.json""")) }
            .map { it.removeSuffix(".json") }
            .sortedDescending()
    }

    fun manualNewsDates(): List<String> {
        val dir = file("news/manual")
        if (!dir.isDirectory) return emptyList()
        return dir.listFiles().orEmpty()
            .map { it.name }
            .filter { it.matches(Regex("""\d{4}-\d{2}-\d{2}\.json""")) }
            .map { it.removeSuffix(".json") }
            .sortedDescending()
    }

    fun allNewsDates(): List<String> = (newsDates() + manualNewsDates()).distinct().sortedDescending()

    fun delete(path: String) {
        file(path).delete()
    }

    fun pruneNews(today: LocalDate) {
        val cutoff = today.minusDays(NEWS_KEEP_DAYS)
        newsDates().forEach { date ->
            val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return@forEach
            if (parsed.isBefore(cutoff)) file("news/$date.json").delete()
        }
        manualNewsDates().forEach { date ->
            val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return@forEach
            if (parsed.isBefore(cutoff)) file("news/manual/$date.json").delete()
        }
    }

    private fun file(path: String): File = File(root, path)
}
