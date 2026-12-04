package com.qyan.aznews.wechat

/**
 * 从微信公众号文章 HTML 提取正文图片 URL。
 * 对齐 algorithm getDoroEmoji.js（img src），并补充 data-src / 正文 mmbiz 直链。
 */
object WeChatArticleImageParser {

    private val imgTagRegex = Regex("""<img\b[^>]*>""", setOf(RegexOption.IGNORE_CASE))
    private val dataSrcRegex =
        Regex("""data-src\s*=\s*(['"])(.*?)\1""", RegexOption.IGNORE_CASE)
    private val srcRegex =
        Regex("""\bsrc\s*=\s*(['"])(.*?)\1""", RegexOption.IGNORE_CASE)
    /** 无引号属性：src=https://... */
    private val bareAttrRegex =
        Regex("""(?:data-src|src)\s*=\s*([^\s>'"]+)""", RegexOption.IGNORE_CASE)
    private val backgroundUrlRegex =
        Regex("""background-image\s*:\s*url\(\s*['"]?([^'")]+)['"]?\s*\)""", RegexOption.IGNORE_CASE)
    /** 正文 / 脚本里偶发只出现直链 */
    private val mmbizUrlRegex =
        Regex(
            """https?://(?:mmbiz\.qpic\.cn|[^"'\\\s<>]*qpic\.cn)/[^\s"'<>\\]+""",
            RegexOption.IGNORE_CASE,
        )

    fun extractImageUrls(html: String): List<String> {
        val ordered = LinkedHashSet<String>()
        for (tag in imgTagRegex.findAll(html)) {
            pickUrlFromImgTag(tag.value)?.let { ordered.add(it) }
        }
        for (match in backgroundUrlRegex.findAll(html)) {
            addIfUsable(ordered, match.groupValues[1])
        }
        // 兜底：整页扫 mmbiz/qpic 直链（部分模板不写标准 img）
        if (ordered.isEmpty()) {
            for (match in mmbizUrlRegex.findAll(html)) {
                addIfUsable(ordered, match.value)
            }
        }
        return ordered.toList()
    }

    /** 懒加载优先 data-src，其次 src；每张 img 只保留一条。 */
    private fun pickUrlFromImgTag(tag: String): String? {
        val quoted = buildList {
            dataSrcRegex.find(tag)?.groupValues?.getOrNull(2)?.let { add(it) }
            srcRegex.find(tag)?.groupValues?.getOrNull(2)?.let { add(it) }
            bareAttrRegex.findAll(tag).forEach { add(it.groupValues[1]) }
        }
        return quoted
            .map { normalizeUrl(it) }
            .firstOrNull { isUsableImageUrl(it) }
    }

    private fun addIfUsable(sink: LinkedHashSet<String>, raw: String) {
        val url = normalizeUrl(raw)
        if (isUsableImageUrl(url)) sink.add(url)
    }

    fun fileNameFor(index: Int, imageUrl: String): Pair<String, String> {
        val parsed = runCatching { java.net.URI(imageUrl) }.getOrNull()
        val path = parsed?.path.orEmpty()
        val parts = path.trim('/').split('/')
        val typeId = parts.getOrNull(0).orEmpty()
            .replace(Regex("""[^A-Za-z0-9_-]"""), "_")
            .ifBlank { "mmbiz" }
            .take(24)
        val uniqueId = parts.getOrNull(1).orEmpty()
            .replace(Regex("""[^A-Za-z0-9_-]"""), "_")
            .ifBlank { "img_${index + 1}" }
            .take(48)
        val query = parsed?.query.orEmpty()
        val wxFmt = Regex("""(?:^|&)wx_fmt=([^&]+)""").find(query)?.groupValues?.get(1)?.lowercase()
        val format = when (wxFmt) {
            "jpeg", "jpg" -> "jpg"
            "png" -> "png"
            "gif" -> "gif"
            "webp" -> "webp"
            else -> inferExtFromPath(path)
        }
        val mime = mimeForExt(format)
        val name = "${typeId}-${index + 1}-${uniqueId}.$format"
        return name to mime
    }

    private fun inferExtFromPath(path: String): String {
        return when {
            path.contains("gif", ignoreCase = true) -> "gif"
            path.contains("png", ignoreCase = true) -> "png"
            path.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
    }

    fun mimeForExt(ext: String): String = when (ext.lowercase()) {
        "gif" -> "image/gif"
        "png" -> "image/png"
        "webp" -> "image/webp"
        else -> "image/jpeg"
    }

    fun isUsableImageUrl(url: String): Boolean {
        if (url.isBlank()) return false
        if (url.startsWith("data:", ignoreCase = true)) return false
        if (url.contains("svg", ignoreCase = true)) return false
        val lower = url.lowercase()
        if (!lower.startsWith("http")) return false
        // 排除明显非配图资源
        if (lower.contains("res.wx.qq.com")) return false
        if (lower.contains("__bridge")) return false
        return lower.contains("mmbiz") || lower.contains("qpic.cn")
    }

    fun normalizeUrl(url: String): String {
        var cleaned = url.replace("&amp;", "&").replace("\\/", "/").trim()
        // 去掉可能粘上的尾部分号、反引号
        cleaned = cleaned.trimEnd(';', '`', '\\')
        if (cleaned.startsWith("//")) cleaned = "https:$cleaned"
        if (cleaned.startsWith("http://", ignoreCase = true) &&
            (cleaned.contains("qpic.cn", ignoreCase = true) || cleaned.contains("mmbiz", ignoreCase = true))
        ) {
            cleaned = "https://" + cleaned.substring("http://".length)
        }
        return cleaned
    }
}