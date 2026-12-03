package com.qyan.aznews.wechat

import android.content.Context
import com.qyan.aznews.data.ImageStore
import com.qyan.aznews.net.Http
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.coroutines.coroutineContext

class WeChatImageGrabber(
    private val context: Context,
    private val onLog: (String) -> Unit,
) {

    suspend fun fetchForPreview(urlText: String, delayMs: Long = 100L): PreviewFetchResult {
        val urls = parseArticleUrls(urlText)
        if (urls.isEmpty()) {
            return PreviewFetchResult(emptyList(), 0, listOf("请粘贴至少一个以 http 开头的公众号文章链接。"))
        }
        onLog("共 ${urls.size} 篇文章待处理")
        val items = mutableListOf<WeChatPreviewItem>()
        val notes = mutableListOf<String>()

        urls.forEachIndexed { articleIndex, articleUrl ->
            coroutineContext.ensureActive()
            onLog("── 文章 ${articleIndex + 1}/${urls.size} ──")
            onLog(articleUrl)
            try {
                val html = fetchArticleHtml(articleUrl)
                if (html.length < 1000) {
                    notes.add("警告：页面较短（${html.length} 字）")
                    onLog("警告：页面较短，可能未完整加载")
                }
                val images = WeChatArticleImageParser.extractImageUrls(html)
                onLog("找到 ${images.size} 张图片")
                if (images.isEmpty()) {
                    notes.add("$articleUrl：未找到图片")
                    return@forEachIndexed
                }
                images.forEachIndexed { index, imgUrl ->
                    coroutineContext.ensureActive()
                    val (fileName, mime) = WeChatArticleImageParser.fileNameFor(index, imgUrl)
                    try {
                        val bytes = fetchImageBytes(imgUrl)
                        val id = "${articleIndex}_${index}_$imgUrl"
                        items.add(
                            WeChatPreviewItem(
                                id = id,
                                sourceUrl = imgUrl,
                                fileName = fileName,
                                mimeType = mime,
                                bytes = bytes,
                                articleIndex = articleIndex,
                            ),
                        )
                        onLog("已加载预览 $fileName")
                    } catch (e: Exception) {
                        val msg = "加载失败 $fileName：${e.message ?: "未知错误"}"
                        notes.add(msg)
                        onLog(msg)
                    }
                    if (index < images.lastIndex) delay(delayMs)
                }
            } catch (e: Exception) {
                val msg = "文章抓取失败：${e.message ?: "未知错误"}"
                notes.add(msg)
                onLog(msg)
            }
        }
        onLog("预览就绪：共 ${items.size} 张，请勾选后保存")
        return PreviewFetchResult(items, urls.size, notes)
    }

    suspend fun saveSelected(
        items: List<WeChatPreviewItem>,
        albumSubPath: String = albumSubPathForToday(),
        delayMs: Long = 50L,
    ): SaveResult {
        var saved = 0
        var failed = 0
        val notes = mutableListOf<String>()
        onLog("保存到 Pictures/$albumSubPath")
        items.forEachIndexed { index, item ->
            coroutineContext.ensureActive()
            try {
                ImageStore.saveImageBytes(
                    context = context,
                    bytes = item.bytes,
                    displayName = item.fileName,
                    mimeType = item.mimeType,
                    albumSubPath = albumSubPath,
                )
                saved++
                onLog("已保存 ${item.fileName}")
            } catch (e: Exception) {
                failed++
                val msg = "失败 ${item.fileName}：${e.message ?: "未知错误"}"
                notes.add(msg)
                onLog(msg)
            }
            if (index < items.lastIndex) delay(delayMs)
        }
        onLog("保存完成：成功 $saved 张，失败 $failed 张")
        return SaveResult(saved, failed, albumSubPath, notes)
    }

    private fun fetchArticleHtml(url: String): String {
        return Http.get(
            url,
            mapOf(
                "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8",
                "Accept-Language" to "zh-CN,zh;q=0.9",
                "Referer" to "https://mp.weixin.qq.com/",
            ),
        )
    }

    private fun fetchImageBytes(url: String): ByteArray {
        return Http.getBytes(
            url,
            mapOf(
                "Accept" to "image/webp,image/apng,image/*,*/*;q=0.8",
                "Accept-Language" to "zh-CN,zh;q=0.9",
                "Referer" to "https://mp.weixin.qq.com/",
            ),
        )
    }

    private fun parseArticleUrls(text: String): List<String> =
        text.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("http", ignoreCase = true) }
            .distinct()
            .toList()

    data class PreviewFetchResult(
        val items: List<WeChatPreviewItem>,
        val articles: Int,
        val notes: List<String>,
    )

    data class SaveResult(
        val saved: Int,
        val failed: Int,
        val albumSubPath: String,
        val notes: List<String>,
    )

    companion object {
        const val ALBUM_BASE = "阿Z工具/公众号"

        fun albumSubPathForToday(): String {
            val date = LocalDate.now(ZoneId.of("Asia/Shanghai"))
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
            return "$ALBUM_BASE/$date"
        }
    }
}