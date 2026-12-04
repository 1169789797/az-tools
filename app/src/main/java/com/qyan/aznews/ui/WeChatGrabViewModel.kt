package com.qyan.aznews.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qyan.aznews.wechat.WeChatImageGrabber
import com.qyan.aznews.wechat.WeChatPreviewItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WeChatPreviewUiItem(
    val item: WeChatPreviewItem,
    val selected: Boolean,
)

data class WeChatGrabUiState(
    val running: Boolean = false,
    val saving: Boolean = false,
    val previewItems: List<WeChatPreviewUiItem> = emptyList(),
    val saveAlbumPath: String? = null,
    val status: String = "",
    val logs: List<String> = emptyList(),
    val lastSummary: String? = null,
)

class WeChatGrabViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(WeChatGrabUiState())
    val state: StateFlow<WeChatGrabUiState> = _state.asStateFlow()

    private var job: Job? = null

    fun fetchPreview(urlText: String) {
        if (_state.value.running || _state.value.saving) return
        job?.cancel()
        val albumPath = WeChatImageGrabber.albumSubPathForToday()
        _state.value = WeChatGrabUiState(
            running = true,
            status = "正在解析文章…",
            logs = listOf("开始获取预览…"),
            saveAlbumPath = albumPath,
        )
        val app = getApplication<Application>()
        job = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val grabber = WeChatImageGrabber(app) { line ->
                    _state.update { it.copy(logs = it.logs + line, status = line) }
                }
                grabber.fetchForPreview(urlText) { item ->
                    _state.update { st ->
                        st.copy(
                            previewItems = st.previewItems + WeChatPreviewUiItem(item, selected = true),
                            status = "已加载 ${st.previewItems.size + 1} 张",
                        )
                    }
                }
            }
            _state.update {
                val adjusted = unselectLastTwo(it.previewItems)
                val count = adjusted.size
                val selected = adjusted.count { row -> row.selected }
                it.copy(
                    running = false,
                    previewItems = adjusted,
                    status = when {
                        count == 0 -> "没有可预览的图片，请展开过程详情看原因"
                        else -> "已加载 $count 张（默认不选最后 2 张，已选 $selected）"
                    },
                    logs = it.logs + if (result.notes.isNotEmpty()) {
                        "备注：${result.notes.take(3).joinToString("；")}"
                    } else {
                        "预览完成（默认不选最后 2 张）"
                    },
                )
            }
        }
    }

    fun saveSelected() {
        val selected = _state.value.previewItems.filter { it.selected }.map { it.item }
        if (selected.isEmpty() || _state.value.saving || _state.value.running) return
        job?.cancel()
        val app = getApplication<Application>()
        val albumPath = WeChatImageGrabber.albumSubPathForToday()
        _state.update {
            it.copy(
                saving = true,
                status = "正在保存 ${selected.size} 张…",
                logs = it.logs + "开始保存 ${selected.size} 张…",
                saveAlbumPath = albumPath,
            )
        }
        job = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val grabber = WeChatImageGrabber(app) { line ->
                    _state.update { st -> st.copy(logs = st.logs + line, status = line) }
                }
                grabber.saveSelected(selected, albumPath)
            }
            val summary = buildString {
                append("已保存 ${result.saved} 张到相册")
                if (result.failed > 0) append("，失败 ${result.failed} 张")
            }
            _state.update {
                it.copy(
                    saving = false,
                    lastSummary = summary,
                    status = summary,
                    logs = it.logs + "$summary · Pictures/${result.albumSubPath}",
                )
            }
        }
    }

    fun setSelected(id: String, selected: Boolean) {
        _state.update { st ->
            st.copy(
                previewItems = st.previewItems.map {
                    if (it.item.id == id) it.copy(selected = selected) else it
                },
            )
        }
    }

    fun toggleSelect(id: String) {
        _state.update { st ->
            st.copy(
                previewItems = st.previewItems.map {
                    if (it.item.id == id) it.copy(selected = !it.selected) else it
                },
            )
        }
    }

    fun setAllSelected(selected: Boolean) {
        _state.update { st ->
            st.copy(previewItems = st.previewItems.map { it.copy(selected = selected) })
        }
    }

    fun clearPreview() {
        if (_state.value.running || _state.value.saving) return
        WeChatImageGrabber(getApplication()) { }.clearPreviewCache()
        _state.update {
            it.copy(
                previewItems = emptyList(),
                lastSummary = null,
                status = "",
            )
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        _state.update {
            it.copy(
                running = false,
                saving = false,
                status = "已取消",
                logs = it.logs + "已取消",
            )
        }
    }

    fun clearLogs() {
        _state.update { it.copy(logs = emptyList(), lastSummary = null) }
    }

    companion object {
        /** 公众号文末常有二维码 / 引导图，默认不勾选最后两张。 */
        private fun unselectLastTwo(items: List<WeChatPreviewUiItem>): List<WeChatPreviewUiItem> {
            if (items.isEmpty()) return items
            val cutoff = (items.size - 2).coerceAtLeast(0)
            return items.mapIndexed { index, row ->
                if (index >= cutoff) row.copy(selected = false) else row
            }
        }
    }
}