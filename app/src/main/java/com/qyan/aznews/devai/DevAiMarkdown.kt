package com.qyan.aznews.devai

import android.content.Context
import com.qyan.aznews.hardware.HardwareMarkdown

/** assets/dev-ai/ 下的 Markdown 阅读。 */
object DevAiMarkdown {
    private const val ROOT = "dev-ai"

    fun loadAsset(context: Context, relativePath: String): String =
        HardwareMarkdown.loadAssetFromRoot(context, ROOT, relativePath)

    fun toHtmlDocument(title: String, markdown: String): String =
        HardwareMarkdown.toHtmlDocument(title, markdown)
}