package com.qyan.aznews.wechat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeChatArticleImageParserTest {

    @Test
    fun extractDataSrcOnlyImgTag() {
        val html = """
            <img data-ratio="1" data-src="https://mmbiz.qpic.cn/mmbiz_jpg/abc/640?wx_fmt=jpeg" data-type="jpg">
        """.trimIndent()
        val urls = WeChatArticleImageParser.extractImageUrls(html)
        assertEquals(1, urls.size)
        assertTrue(urls[0].contains("mmbiz_jpg"))
    }

    @Test
    fun extractPrefersDataSrcOverPlaceholderSrc() {
        val html = """
            <div id="js_content">
              <img data-src="https://mmbiz.qpic.cn/mmbiz_jpg/abc/640?wx_fmt=jpeg" src="https://mmbiz.qpic.cn/mmbiz_gif/xyz/640?wx_fmt=gif"/>
            </div>
        """.trimIndent()
        val urls = WeChatArticleImageParser.extractImageUrls(html)
        assertEquals(1, urls.size)
        assertTrue(urls[0].contains("mmbiz_jpg"))
    }

    @Test
    fun fallbackScanBareMmbizUrlWhenNoImg() {
        val html = """
            <script>var u="https://mmbiz.qpic.cn/mmbiz_gif/foo/640?wx_fmt=gif";</script>
        """.trimIndent()
        val urls = WeChatArticleImageParser.extractImageUrls(html)
        assertEquals(1, urls.size)
        assertTrue(urls[0].contains("mmbiz_gif"))
    }

    @Test
    fun normalizeProtocolRelativeAndHttp() {
        val https = WeChatArticleImageParser.normalizeUrl("//mmbiz.qpic.cn/mmbiz_png/x/0")
        assertTrue(https.startsWith("https://"))
        val upgraded = WeChatArticleImageParser.normalizeUrl("http://mmbiz.qpic.cn/mmbiz_jpg/x/0")
        assertTrue(upgraded.startsWith("https://"))
    }

    @Test
    fun fileNameUsesWxFmt() {
        val (name, mime) = WeChatArticleImageParser.fileNameFor(
            0,
            "https://mmbiz.qpic.cn/sz_mmbiz_png/foo/640?wx_fmt=png",
        )
        assertTrue(name.endsWith(".png"))
        assertEquals("image/png", mime)
    }
}