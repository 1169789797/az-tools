package com.qyan.aznews.wechat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeChatImageGrabberTest {

    @Test
    fun parseUrlFromWeChatShareText() {
        val text = "【快看】https://mp.weixin.qq.com/s/AbCdEfGhIjKlMnOp?utm=1）\n第二行废话"
        val urls = WeChatImageGrabber.parseArticleUrls(text)
        assertEquals(1, urls.size)
        assertTrue(urls[0].startsWith("https://mp.weixin.qq.com/s/AbCdEfGhIjKlMnOp"))
        assertTrue(!urls[0].endsWith("）"))
    }

    @Test
    fun parseMultipleLines() {
        val text = """
            https://mp.weixin.qq.com/s/aaa
            https://mp.weixin.qq.com/s/bbb
        """.trimIndent()
        assertEquals(2, WeChatImageGrabber.parseArticleUrls(text).size)
    }
}