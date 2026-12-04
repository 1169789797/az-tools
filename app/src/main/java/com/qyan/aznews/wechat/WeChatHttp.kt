package com.qyan.aznews.wechat

import com.qyan.aznews.net.Http
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * 公众号拉图专用 HTTP：文章页常达数 MB，全局 Http 的 15s/20s 超时在弱网下容易整页失败。
 */
internal object WeChatHttp {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(90, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun getHtml(url: String): String {
        val bytes = getBytes(
            url,
            mapOf(
                "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
                "Accept-Language" to "zh-CN,zh;q=0.9,en;q=0.8",
                "Cache-Control" to "max-age=0",
                "Referer" to "https://mp.weixin.qq.com/",
            ),
        )
        return String(bytes, Charsets.UTF_8)
    }

    fun getImageBytes(url: String): ByteArray {
        val normalized = WeChatArticleImageParser.normalizeUrl(url)
        return getBytes(
            normalized,
            mapOf(
                "Accept" to "image/avif,image/webp,image/apng,image/*,*/*;q=0.8",
                "Accept-Language" to "zh-CN,zh;q=0.9,en;q=0.8",
                "Referer" to "https://mp.weixin.qq.com/",
            ),
        )
    }

    private fun getBytes(url: String, headers: Map<String, String>): ByteArray {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", Http.BROWSER)
            .header("Connection", "keep-alive")
        headers.forEach { (name, value) -> builder.header(name, value) }
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code}")
            }
            return response.body?.bytes() ?: error("空响应")
        }
    }
}