package com.qyan.aznews.wechat

data class WeChatPreviewItem(
    val id: String,
    val sourceUrl: String,
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val articleIndex: Int,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WeChatPreviewItem) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}