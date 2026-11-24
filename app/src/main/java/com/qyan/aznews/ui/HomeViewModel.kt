package com.qyan.aznews.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qyan.aznews.data.FeedCache
import com.qyan.aznews.data.ImageStore
import com.qyan.aznews.data.Selection
import com.qyan.aznews.data.SelectionStore
import com.qyan.aznews.poster.PosterAssets
import com.qyan.aznews.poster.PosterComposer
import com.qyan.aznews.poster.PosterDefaults
import com.qyan.aznews.poster.PosterDisclaimerVariant
import com.qyan.aznews.poster.PosterFontScale
import com.qyan.aznews.poster.PosterHeaderStyle
import com.qyan.aznews.poster.PosterPalette
import com.qyan.aznews.poster.PosterPalettes
import com.qyan.aznews.poster.PosterRenderer
import java.time.DayOfWeek
import com.qyan.aznews.section.InfoSection
import com.qyan.aznews.section.ManualNews
import com.qyan.aznews.section.NewsCacheInfo
import com.qyan.aznews.section.NewsSection
import com.qyan.aznews.section.SectionRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

data class PreviewState(
    val bitmap: Bitmap,
    val warnings: List<String>,
    val saving: Boolean = false,
)

data class PalettePreviewItem(
    val palette: PosterPalette,
    val weekdayZh: String,
    val bitmap: Bitmap,
)

data class PalettePreviewState(
    val loading: Boolean = false,
    val items: List<PalettePreviewItem> = emptyList(),
)

data class UiState(
    val selection: Selection,
    val generating: Boolean = false,
    val refreshingNews: Boolean = false,
    val historyOpen: Boolean = false,
    val newsInfo: NewsCacheInfo = NewsCacheInfo("正在查看本地要闻…", emptyList()),
    val manualNewsEditor: ManualNewsEditorUi? = null,
    val preview: PreviewState? = null,
    val palettePreview: PalettePreviewState? = null,
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SelectionStore(app)
    private val _state = MutableStateFlow(UiState(selection = store.load()))
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val sections: List<InfoSection> = SectionRegistry.all

    init {
        FeedCache.init(app)
        refreshNewsInfo()
    }

    fun toggleSection(id: String) = updateSelection { current ->
        val enabled = if (id in current.enabled) current.enabled - id else current.enabled + id
        current.copy(enabled = enabled)
    }

    fun toggleOption(sectionId: String, optionId: String) = updateSelection { current ->
        val section = sections.first { it.id == sectionId }
        val selected = current.optionsOf(section)
        val next = when {
            section.singleChoice -> setOf(optionId)
            optionId in selected -> selected - optionId
            else -> selected + optionId
        }
        current.copy(options = current.options + (sectionId to next))
    }

    fun setOptions(sectionId: String, optionIds: Set<String>) = updateSelection { current ->
        current.copy(options = current.options + (sectionId to optionIds))
    }

    fun setPosterFontScale(scale: PosterFontScale) = updateSelection { current ->
        current.copy(posterFontScale = scale)
    }

    fun setPosterHeaderStyle(style: PosterHeaderStyle) = updateSelection { current ->
        current.copy(posterHeaderStyle = style)
    }

    fun setPosterBanner(value: String) = updateSelection { current ->
        current.copy(posterBanner = value.take(PosterDefaults.MAX_BANNER_LENGTH))
    }

    fun setPosterDisclaimerEnabled(enabled: Boolean) = updateSelection { current ->
        if (enabled) {
            current.copy(
                posterDisclaimerEnabled = true,
                posterDisclaimerVariant = PosterDisclaimerVariant.B,
            )
        } else {
            current.copy(posterDisclaimerEnabled = false)
        }
    }

    fun setPosterDisclaimerVariant(variant: PosterDisclaimerVariant) = updateSelection { current ->
        current.copy(
            posterDisclaimerEnabled = true,
            posterDisclaimerVariant = variant,
        )
    }

    fun openHistory() = _state.update { it.copy(historyOpen = true) }

    fun closeHistory() = _state.update { it.copy(historyOpen = false) }

    fun openManualNews() {
        viewModelScope.launch(Dispatchers.IO) {
            val draft = NewsSection.loadDraft()
            _state.update {
                it.copy(
                    manualNewsEditor = ManualNewsEditorUi(
                        date = draft.date,
                        quote = draft.quote,
                        body = ManualNews.linesToText(draft.lines),
                        hasManual = NewsSection.hasManualFor(draft.date),
                        saving = false,
                    ),
                )
            }
        }
    }

    fun closeManualNews() = _state.update { it.copy(manualNewsEditor = null) }

    fun setManualNewsQuote(quote: String) {
        _state.update { state ->
            val editor = state.manualNewsEditor ?: return@update state
            state.copy(manualNewsEditor = editor.copy(quote = quote))
        }
    }

    fun setManualNewsBody(body: String) {
        _state.update { state ->
            val editor = state.manualNewsEditor ?: return@update state
            state.copy(manualNewsEditor = editor.copy(body = body))
        }
    }

    fun reloadManualDraftFromCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val editor = _state.value.manualNewsEditor ?: return@launch
            val draft = NewsSection.loadFromApiCache(editor.date)
            if (draft == null) {
                say("今天还没有接口缓存，可先点「重新获取」")
                return@launch
            }
            _state.update { state ->
                state.copy(
                    manualNewsEditor = editor.copy(
                        quote = draft.quote,
                        body = ManualNews.linesToText(draft.lines),
                    ),
                )
            }
            say("已填入接口缓存，记得点保存才会变成手动要闻")
        }
    }

    fun saveManualNews() {
        val editor = _state.value.manualNewsEditor ?: return
        if (editor.saving) return
        val lines = ManualNews.parseLines(editor.body)
        if (lines.isEmpty()) {
            say("至少写一条要闻")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(manualNewsEditor = editor.copy(saving = true)) }
            val result = runCatching {
                NewsSection.saveManual(editor.date, lines, editor.quote)
            }
            refreshNewsInfo()
            _state.update {
                it.copy(
                    manualNewsEditor = null,
                )
            }
            result.onSuccess { say("已保存手动要闻，共 ${lines.size} 条") }
                .onFailure { error ->
                    _state.update { state ->
                        state.copy(manualNewsEditor = editor.copy(saving = false))
                    }
                    say(friendly(error))
                }
        }
    }

    fun clearManualNews() {
        val editor = _state.value.manualNewsEditor ?: return
        viewModelScope.launch(Dispatchers.IO) {
            NewsSection.clearManual(editor.date)
            refreshNewsInfo()
            val draft = NewsSection.loadDraft()
            _state.update { state ->
                state.copy(
                    manualNewsEditor = editor.copy(
                        quote = draft.quote,
                        body = ManualNews.linesToText(draft.lines),
                        hasManual = false,
                    ),
                )
            }
            say("已清除今天的手动要闻")
        }
    }

    fun openPalettePreview() {
        if (_state.value.palettePreview != null) return
        _state.update { it.copy(palettePreview = PalettePreviewState(loading = true)) }
        val headerStyle = _state.value.selection.posterHeaderStyle
        val banner = PosterDefaults.resolveBanner(_state.value.selection.posterBanner)
        viewModelScope.launch {
            val items = withContext(Dispatchers.IO) {
                DayOfWeek.entries.map { day ->
                    val palette = PosterPalettes.forDayOfWeek(day)
                    val poster = PosterPalettes.demoPoster(day).copy(banner = banner)
                    val bitmap = PosterRenderer.render(poster, palette = palette, headerStyle = headerStyle)
                    PalettePreviewItem(palette, palette.weekdayZh, bitmap)
                }
            }
            _state.update { it.copy(palettePreview = PalettePreviewState(loading = false, items = items)) }
        }
    }

    fun closePalettePreview() {
        _state.update { state ->
            state.palettePreview?.items?.forEach { item -> item.bitmap.recycle() }
            state.copy(palettePreview = null)
        }
    }

    fun refreshNews() {
        if (_state.value.generating || _state.value.refreshingNews) return
        viewModelScope.launch {
            _state.update { it.copy(refreshingNews = true) }
            val result = runCatching { NewsSection.load(force = true) }
            _state.update { it.copy(refreshingNews = false) }
            refreshNewsInfo()
            result.onSuccess { payload ->
                val manual = _state.value.newsInfo.todayIsManual
                if (manual) {
                    say("接口已更新到本地（${payload.news.size} 条），但今天仍用手动要闻")
                } else {
                    say("已重新获取要闻，共 ${payload.news.size} 条")
                }
            }.onFailure { say(friendly(it)) }
        }
    }

    fun generate() {
        if (_state.value.generating || _state.value.refreshingNews) return
        val selection = _state.value.selection
        val enabled = sections.filter { it.id in selection.enabled }
        if (enabled.isEmpty()) {
            say("先勾选至少一个板块")
            return
        }
        val missing = enabled.mapNotNull { section ->
            if (section.options.isNotEmpty() && selection.optionsOf(section).isEmpty()) section.title else null
        }
        if (missing.isNotEmpty()) {
            say("${missing.joinToString("、")}还没勾选内容")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(generating = true) }
            val results = withContext(Dispatchers.IO) {
                coroutineScope {
                    enabled.map { section ->
                        async {
                            section to runCatching { section.load(selection.optionsOf(section)) }
                        }
                    }.awaitAll()
                }
            }
            val ok = results.mapNotNull { (section, result) ->
                result.getOrNull()?.let { section to it }
            }
            val warnings = results.mapNotNull { (section, result) ->
                result.exceptionOrNull()?.let { "${section.title}：${friendly(it)}" }
            }
            refreshNewsInfo()
            if (ok.isEmpty()) {
                _state.update { it.copy(generating = false) }
                say(warnings.firstOrNull() ?: "没有取到资讯")
                return@launch
            }
            val fontScale = selection.posterFontScale
            val disclaimer = if (selection.posterDisclaimerEnabled) {
                selection.posterDisclaimerVariant.text
            } else {
                null
            }
            val bitmap = runCatching {
                val poster = PosterComposer.compose(
                    ok.map { it.second },
                    disclaimer = disclaimer,
                    bannerCustom = selection.posterBanner,
                )
                val toolIcon = PosterAssets.loadToolIcon(getApplication())
                PosterRenderer.render(
                    poster,
                    fontScale,
                    toolIcon,
                    PosterPalettes.forToday(),
                    selection.posterHeaderStyle,
                )
            }
            bitmap.onSuccess { image ->
                _state.update {
                    it.copy(generating = false, preview = PreviewState(image, warnings))
                }
            }.onFailure { error ->
                _state.update { it.copy(generating = false) }
                say(friendly(error))
            }
        }
    }

    fun closePreview() {
        _state.update { it.copy(preview = null) }
    }

    fun save() {
        val preview = _state.value.preview ?: return
        if (preview.saving) return
        viewModelScope.launch {
            _state.update { state -> state.copy(preview = state.preview?.copy(saving = true)) }
            val result = runCatching { ImageStore.saveToGallery(getApplication(), preview.bitmap) }
            _state.update { state -> state.copy(preview = state.preview?.copy(saving = false)) }
            result.onSuccess { name -> say("已保存到相册：$name") }
                .onFailure { say(friendly(it)) }
        }
    }

    fun share(context: android.content.Context) {
        val bitmap = _state.value.preview?.bitmap ?: return
        runCatching {
            ImageStore.share(context, bitmap, chooserTitle = "分享阿Z早报", fileNamePrefix = "news")
        }
            .onFailure { say(friendly(it)) }
    }

    fun notify(message: String) = say(message)

    private fun updateSelection(block: (Selection) -> Selection) {
        _state.update { state ->
            val next = block(state.selection)
            store.save(next)
            state.copy(selection = next)
        }
    }

    private fun refreshNewsInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            val info = runCatching { NewsSection.inspect() }.getOrElse {
                NewsCacheInfo("要闻会按日期存在手机上。", emptyList())
            }
            _state.update { it.copy(newsInfo = info) }
        }
    }

    private fun say(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }

    private fun friendly(error: Throwable): String = when (error) {
        is UnknownHostException -> "没有网络"
        is SocketTimeoutException -> "请求超时，再试一次"
        is SSLException -> "安全连接失败"
        is JSONException -> "返回的数据认不出来"
        is IOException -> error.message?.take(40) ?: "网络出错了"
        else -> error.message?.lineSequence()?.firstOrNull()?.take(48) ?: "出错了"
    }
}
