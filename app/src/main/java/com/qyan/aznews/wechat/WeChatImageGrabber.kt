package com.qyan.aznews.wechat

import android.content.Context
import com.qyan.aznews.data.ImageStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.coroutines.coroutineContext

class WeChatImageGrabber(
    private val context: Context,
    private val onLog: (String) -> Unit,
) {

    /**
     * 拉取文章图片并写入预览缓存；每就绪一张就回调 [onItem]，方便界面边下边显。
     * 调用方应在 IO 调度器上执行。
     */
    suspend fun fetchForPreview(
        urlText: String,
        delayMs: Long = 80L,
        onItem: (WeChatPreviewItem) -> Unit = {},
    ): PreviewFetchResult {
        val urls = parseArticleUrls(urlText)
        if (urls.isEmpty()) {
            onLog("未识别到公众号链接（需要包含 mp.weixin.qq.com）")
            return PreviewFetchResult(emptyList(), 0, listOf("请粘贴至少一个公众号文章链接。"))
        }
        clearPreviewCache()
        onLog("共 ${urls.size} 篇文章")
        val items = mutableListOf<WeChatPreviewItem>()
        val notes = mutableListOf<String>()
        val cacheDir = previewCacheDir()

        urls.forEachIndexed { articleIndex, articleUrl ->
            coroutineContext.ensureActive()
            onLog("文章 ${articleIndex + 1}/${urls.size}")
            onLog(articleUrl)
            try {
                val html = WeChatHttp.getHtml(articleUrl)
                onLog("页面 ${html.length} 字")
                if (html.length < 1000) {
                    onLog("警告：页面过短，可能触发验证/风控")
                    notes.add("页面过短（${html.length}）")
                }
                val images = WeChatArticleImageParser.extractImageUrls(html)
                onLog("解析到 ${images.size} 张图")
                if (images.isEmpty()) {
                    notes.add("$articleUrl：未找到图片")
                    return@forEachIndexed
                }
                images.forEachIndexed { index, imgUrl ->
                    coroutineContext.ensureActive()
                    val (fileName, mime) = WeChatArticleImageParser.fileNameFor(index, imgUrl)
                    try {
                        val bytes = WeChatHttp.getImageBytes(imgUrl)
                        if (bytes.isEmpty()) error("图片字节为空")
                        val cacheFile = File(cacheDir, "${articleIndex}_${index}_$fileName")
                        cacheFile.writeBytes(bytes)
                        val item = WeChatPreviewItem(
                            id = "${articleIndex}_${index}_$imgUrl",
                            sourceUrl = imgUrl,
                            fileName = fileName,
                            mimeType = mime,
                            localCacheFile = cacheFile,
                            articleIndex = articleIndex,
                        )
                        items.add(item)
                        onItem(item)
                        onLog("预览 ${items.size} · $fileName")
                    } catch (e: Exception) {
                        val msg = "下载失败 $fileName：${e.message ?: "未知错误"}"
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
        onLog(if (items.isEmpty()) "没有可用预览" else "共 ${items.size} 张可勾选保存")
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
        onLog("写入相册 Pictures/$albumSubPath")
        items.forEachIndexed { index, item ->
            coroutineContext.ensureActive()
            try {
                ImageStore.saveImageBytes(
                    context = context,
                    bytes = item.readBytes(),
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
        onLog("保存完成：成功 $saved，失败 $failed")
        return SaveResult(saved, failed, albumSubPath, notes)
    }

    fun clearPreviewCache() {
        previewCacheDir().listFiles()?.forEach { it.delete() }
    }

    private fun previewCacheDir(): File =
        File(context.cacheDir, "wechat_preview").apply { mkdirs() }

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

        private val articleUrlRegex =
            Regex("""https?://mp\.weixin\.qq\.com/[^\s<>"'）)】\]，,]+""", RegexOption.IGNORE_CASE)

        fun parseArticleUrls(text: String): List<String> {
            val fromRegex = articleUrlRegex.findAll(text)
                .map { trimArticleUrlTail(it.value) }
                .filter { it.isNotBlank() }
            // 兼容整行就是链接
            val fromLines = text.lineSequence()
                .map { it.trim() }
                .filter { it.contains("mp.weixin.qq.com", ignoreCase = true) }
                .mapNotNull { line ->
                    articleUrlRegex.find(line)?.value?.let { trimArticleUrlTail(it) }
                        ?: line.takeIf { it.startsWith("http", ignoreCase = true) }?.let { trimArticleUrlTail(it) }
                }
            return (fromRegex + fromLines).distinct().toList()
        }

        private fun trimArticleUrlTail(raw: String): String {
            return raw.trimEnd(
                ',',
                '，',
                '.',
                '。',
                '!',
                '！',
                '?',
                '？',
                ')',
                '）',
                ']',
                '】',
                '」',
                '>',
                '"',
                '\'',
                '…',
                ';',
                '；',
            )
        }

        fun albumSubPathForToday(): String {
            val date = LocalDate.now(ZoneId.of("Asia/Shanghai"))
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
            return "$ALBUM_BASE/$date"
        }
    }
}