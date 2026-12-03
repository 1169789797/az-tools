package com.qyan.aznews.wechat

/**
 * 从微信公众号文章 HTML 提取正文图片 URL（对齐 algorithm getDoroEmoji.js，并补充 data-src）。
 */
object WeChatArticleImageParser {

    private val imgTagRegex = Regex("""<img\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val attrRegex = Regex("""(?:src|data-src)\s*=\s*['"]([^'"]+)['"]""", RegexOption.IGNORE_CASE)

    fun extractImageUrls(html: String): List<String> {
        val ordered = LinkedHashSet<String>()
        for (tag in imgTagRegex.findAll(html)) {
            for (match in attrRegex.findAll(tag.value)) {
                val url = match.groupValues[1].trim()
                if (isUsableImageUrl(url)) ordered.add(normalizeUrl(url))
            }
        }
        return ordered.toList()
    }

    fun fileNameFor(index: Int, imageUrl: String): Pair<String, String> {
        val parsed = runCatching { java.net.URI(imageUrl) }.getOrNull()
        val path = parsed?.path.orEmpty()
        val parts = path.trim('/').split('/')
        val typeId = parts.getOrNull(0).orEmpty().ifBlank { "mmbiz" }
        val uniqueId = parts.getOrNull(1).orEmpty().ifBlank { "img_${index + 1}" }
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

    private fun isUsableImageUrl(url: String): Boolean {
        if (url.isBlank()) return false
        if (url.startsWith("data:", ignoreCase = true)) return false
        if (url.contains("svg", ignoreCase = true)) return false
        val lower = url.lowercase()
        if (!lower.startsWith("http")) return false
        return lower.contains("mmbiz") || lower.contains("qpic.cn")
    }

    private fun normalizeUrl(url: String): String =
        url.replace("&amp;", "&")
}