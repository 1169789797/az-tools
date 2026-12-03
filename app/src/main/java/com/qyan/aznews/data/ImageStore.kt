package com.qyan.aznews.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.qyan.aznews.poster.Today
import java.io.File
import java.time.format.DateTimeFormatter

object ImageStore {
    fun saveImageBytes(
        context: Context,
        bytes: ByteArray,
        displayName: String,
        mimeType: String,
        albumSubPath: String = "阿Z工具",
    ): String {
        val name = sanitizeFileName(displayName, mimeType)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/$albumSubPath")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("系统没有允许写入相册")
        resolver.openOutputStream(uri)?.use { output ->
            output.write(bytes)
        } ?: error("图片写入失败")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return name
    }

    private fun sanitizeFileName(name: String, mimeType: String): String {
        var cleaned = name.trim().replace(Regex("""[\\/:*?"<>|]"""), "_")
        if (cleaned.isBlank()) cleaned = "azimg_${System.currentTimeMillis()}"
        if (!cleaned.contains('.')) {
            cleaned += when (mimeType) {
                "image/png" -> ".png"
                "image/gif" -> ".gif"
                "image/webp" -> ".webp"
                else -> ".jpg"
            }
        }
        return cleaned
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, namePrefix: String = "阿Z早报"): String {
        val stamp = Today.snapshot().clock.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val name = "${namePrefix}_$stamp.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/阿Z工具")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("系统没有允许写入相册")
        resolver.openOutputStream(uri)?.use { output ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) error("图片写入失败")
        } ?: error("图片写入失败")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return name
    }

    fun share(
        context: Context,
        bitmap: Bitmap,
        chooserTitle: String = "分享阿Z早报",
        fileNamePrefix: String = "share",
    ) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val stamp = Today.snapshot().clock.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"))
        val file = File(dir, "${fileNamePrefix}_$stamp.png")
        file.outputStream().use { output ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) error("图片写入失败")
        }
        pruneShareCache(dir, keepNewest = 12)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri("阿Z工具", uri)
        }
        val chooser = Intent.createChooser(intent, chooserTitle)
        if (context !is android.app.Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun pruneShareCache(dir: File, keepNewest: Int) {
        val files = dir.listFiles()?.filter { it.isFile && it.extension.equals("png", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        files.drop(keepNewest).forEach { it.delete() }
    }
}
