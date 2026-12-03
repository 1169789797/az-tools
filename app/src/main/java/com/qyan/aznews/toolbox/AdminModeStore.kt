package com.qyan.aznews.toolbox

import android.content.Context

object AdminModeStore {
    private const val PREFS = "aznews"
    private const val KEY_ADMIN = "admin_mode"

    fun isAdmin(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ADMIN, false)

    fun setAdmin(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ADMIN, enabled)
            .apply()
    }
}