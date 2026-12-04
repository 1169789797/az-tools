package com.qyan.aznews.wechat

import java.io.File

data class WeChatPreviewItem(
    val id: String,
    val sourceUrl: String,
    val fileName: String,
    val mimeType: String,
    /** 预览图落在应用缓存目录，避免整批 bytes 撑爆内存。 */
    val localCacheFile: File,
    val articleIndex: Int,
) {
    fun readBytes(): ByteArray = localCacheFile.readBytes()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WeChatPreviewItem) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}