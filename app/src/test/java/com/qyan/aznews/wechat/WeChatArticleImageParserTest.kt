package com.qyan.aznews.wechat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeChatArticleImageParserTest {

    @Test
    fun extractFromImgSrcAndDataSrc() {
        val html = """
            <div id="js_content">
              <img data-src="https://mmbiz.qpic.cn/mmbiz_jpg/abc/640?wx_fmt=jpeg" src="https://mmbiz.qpic.cn/mmbiz_gif/xyz/640?wx_fmt=gif"/>
              <img src="data:image/png;base64,xxx"/>
            </div>
        """.trimIndent()
        val urls = WeChatArticleImageParser.extractImageUrls(html)
        assertEquals(2, urls.size)
        assertTrue(urls[0].contains("mmbiz_jpg"))
        assertTrue(urls[1].contains("mmbiz_gif"))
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