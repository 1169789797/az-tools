package com.qyan.aznews.poster

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object PosterAssets {
    @Volatile
    private var toolIcon: Bitmap? = null

    fun loadToolIcon(context: Context): Bitmap? {
        toolIcon?.let { return it }
        val decoded = runCatching {
            context.applicationContext.assets.open("poster_tool_icon.jpg").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull() ?: return null
        toolIcon = decoded
        return decoded
    }
}
