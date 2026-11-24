package com.qyan.aznews.data

import android.content.Context
import com.qyan.aznews.section.FxSection
import com.qyan.aznews.section.GoldSection
import com.qyan.aznews.section.InfoSection
import com.qyan.aznews.section.NewsSection
import com.qyan.aznews.section.OilSection
import com.qyan.aznews.section.SectionRegistry
import com.qyan.aznews.section.StockSection
import com.qyan.aznews.section.WeatherSection
import com.qyan.aznews.poster.PosterDisclaimerVariant
import com.qyan.aznews.poster.PosterFontScale
import com.qyan.aznews.poster.PosterHeaderStyle

data class Selection(
    val enabled: Set<String>,
    val options: Map<String, Set<String>>,
    val posterFontScale: PosterFontScale = PosterFontScale.Small,
    val posterHeaderStyle: PosterHeaderStyle = PosterHeaderStyle.Band,
    val posterDisclaimerEnabled: Boolean = false,
    val posterDisclaimerVariant: PosterDisclaimerVariant = PosterDisclaimerVariant.B,
    /** 顶区标题；空白时生成图用 [com.qyan.aznews.poster.PosterDefaults.BANNER]。 */
    val posterBanner: String = "",
) {
    fun optionsOf(section: InfoSection): Set<String> = options[section.id] ?: section.defaultOptionIds

    companion object {
        val Default = Selection(
            enabled = setOf("news", "gold", "fx", "weather"),
            options = SectionRegistry.all.associate { it.id to it.defaultOptionIds },
            posterFontScale = PosterFontScale.Small,
            posterHeaderStyle = PosterHeaderStyle.Band,
            posterDisclaimerEnabled = false,
            posterDisclaimerVariant = PosterDisclaimerVariant.B,
            posterBanner = "",
        )
    }
}

class SelectionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("aznews", Context.MODE_PRIVATE)

    fun load(): Selection {
        if (!prefs.getBoolean(KEY_READY, false)) {
            return Selection.Default.also { save(it) }
        }
        var selection = read()
        val savedRevision = prefs.getInt(KEY_REV, 1)
        if (savedRevision < DEFAULTS_REVISION) {
            if (savedRevision < 2) {
                selection = selection.copy(
                    options = selection.options + mapOf(
                        OilSection.id to OilSection.defaultOptionIds,
                        WeatherSection.id to WeatherSection.defaultOptionIds,
                    ),
                )
            }
            var enabled = selection.enabled
            if (savedRevision < 3) enabled = enabled - OilSection.id
            if (savedRevision < 4) enabled = enabled - StockSection.id
            if (savedRevision < 6) enabled = enabled + GoldSection.id
            selection = selection.copy(enabled = enabled)
            if (savedRevision < 5) {
                val picked = selection.options[NewsSection.id].orEmpty()
                val allowed = NewsSection.options.map { it.id }.toSet()
                if (picked.singleOrNull() !in allowed) {
                    selection = selection.copy(
                        options = selection.options + (NewsSection.id to NewsSection.defaultOptionIds),
                    )
                }
            }
            if (savedRevision < 7) {
                val weather = (selection.options[WeatherSection.id] ?: WeatherSection.defaultOptionIds) -
                    setOf("zhuhai", "zj-chikan")
                selection = selection.copy(
                    options = selection.options + (
                        WeatherSection.id to weather.ifEmpty { WeatherSection.defaultOptionIds }
                        ),
                )
            }
            if (savedRevision < 8) {
                selection = selection.copy(enabled = selection.enabled + FxSection.id)
            }
            if (savedRevision < 9 && FxSection.id !in selection.enabled) {
                selection = selection.copy(enabled = selection.enabled + FxSection.id)
            }
            if (savedRevision < 10) {
                selection = selection.copy(
                    enabled = selection.enabled + WeatherSection.id,
                    options = selection.options + (WeatherSection.id to WeatherSection.defaultOptionIds),
                )
            }
            save(selection)
        }
        return selection
    }

    private fun read(): Selection {
        val enabled = prefs.getString(KEY_ENABLED, "").orEmpty().split(",").filter { it.isNotBlank() }.toSet()
        val options = SectionRegistry.all.associate { section ->
            val saved = prefs.getString(optionKey(section.id), null)
            section.id to (
                saved?.split(",")?.filter { it.isNotBlank() }?.toSet()
                    ?: section.defaultOptionIds
                )
        }
        val fontScale = PosterFontScale.fromOrdinal(prefs.getInt(KEY_FONT_SCALE, PosterFontScale.Small.ordinal))
        val disclaimerEnabled = prefs.getBoolean(KEY_DISCLAIMER_ENABLED, false)
        val disclaimerVariant = PosterDisclaimerVariant.fromOrdinal(
            prefs.getInt(KEY_DISCLAIMER_VARIANT, PosterDisclaimerVariant.B.ordinal),
        )
        val headerStyle = PosterHeaderStyle.fromOrdinal(
            prefs.getInt(KEY_HEADER_STYLE, PosterHeaderStyle.Band.ordinal),
        )
        val posterBanner = prefs.getString(KEY_POSTER_BANNER, "").orEmpty()
        return Selection(
            enabled,
            options,
            fontScale,
            headerStyle,
            disclaimerEnabled,
            disclaimerVariant,
            posterBanner,
        )
    }

    fun save(selection: Selection) {
        prefs.edit().apply {
            putBoolean(KEY_READY, true)
            putInt(KEY_REV, DEFAULTS_REVISION)
            putInt(KEY_FONT_SCALE, selection.posterFontScale.ordinal)
            putInt(KEY_HEADER_STYLE, selection.posterHeaderStyle.ordinal)
            putBoolean(KEY_DISCLAIMER_ENABLED, selection.posterDisclaimerEnabled)
            putInt(KEY_DISCLAIMER_VARIANT, selection.posterDisclaimerVariant.ordinal)
            putString(KEY_POSTER_BANNER, selection.posterBanner)
            putString(KEY_ENABLED, selection.enabled.joinToString(","))
            SectionRegistry.all.forEach { section ->
                putString(optionKey(section.id), selection.optionsOf(section).joinToString(","))
            }
            apply()
        }
    }

    private fun optionKey(id: String) = "opt_$id"

    private companion object {
        const val KEY_READY = "ready"
        const val KEY_ENABLED = "enabled"
        const val KEY_REV = "defaults_revision"
        const val KEY_FONT_SCALE = "poster_font_scale"
        const val KEY_HEADER_STYLE = "poster_header_style"
        const val KEY_DISCLAIMER_ENABLED = "poster_disclaimer_enabled"
        const val KEY_DISCLAIMER_VARIANT = "poster_disclaimer_variant"
        const val KEY_POSTER_BANNER = "poster_banner"
        const val DEFAULTS_REVISION = 11
    }
}
