package com.qyan.aznews.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qyan.aznews.wechat.WeChatImageGrabber
import com.qyan.aznews.wechat.WeChatPreviewItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeChatPreviewUiItem(
    val item: WeChatPreviewItem,
    val selected: Boolean,
)

data class WeChatGrabUiState(
    val running: Boolean = false,
    val saving: Boolean = false,
    val previewItems: List<WeChatPreviewUiItem> = emptyList(),
    val saveAlbumPath: String? = null,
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
        _state.value = WeChatGrabUiState(
            running = true,
            logs = listOf("开始抓取预览…"),
            saveAlbumPath = WeChatImageGrabber.albumSubPathForToday(),
        )
        val app = getApplication<Application>()
        job = viewModelScope.launch {
            val grabber = WeChatImageGrabber(app) { line ->
                _state.update { it.copy(logs = it.logs + line) }
            }
            val result = grabber.fetchForPreview(urlText)
            val preview = result.items.map { WeChatPreviewUiItem(it, selected = true) }
            _state.update {
                it.copy(
                    running = false,
                    previewItems = preview,
                    logs = it.logs + if (preview.isEmpty()) {
                        "未找到可预览的图片"
                    } else {
                        "共 ${preview.size} 张，默认全选，可取消勾选后再保存"
                    },
                )
            }
        }
    }

    fun saveSelected() {
        val selected = _state.value.previewItems.filter { it.selected }.map { it.item }
        if (selected.isEmpty() || _state.value.saving) return
        job?.cancel()
        val app = getApplication<Application>()
        val albumPath = WeChatImageGrabber.albumSubPathForToday()
        _state.update {
            it.copy(
                saving = true,
                logs = it.logs + "开始保存 ${selected.size} 张…",
                saveAlbumPath = albumPath,
            )
        }
        job = viewModelScope.launch {
            val grabber = WeChatImageGrabber(app) { line ->
                _state.update { st -> st.copy(logs = st.logs + line) }
            }
            val result = grabber.saveSelected(selected, albumPath)
            val summary = buildString {
                append("已保存 ${result.saved} 张")
                if (result.failed > 0) append("，失败 ${result.failed} 张")
                append("。相册：Pictures/${result.albumSubPath}")
            }
            _state.update {
                it.copy(
                    saving = false,
                    lastSummary = summary,
                    logs = it.logs + summary,
                )
            }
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
        _state.update {
            it.copy(previewItems = emptyList(), lastSummary = null)
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        _state.update {
            it.copy(running = false, saving = false, logs = it.logs + "已取消")
        }
    }

    fun clearLogs() {
        _state.update { it.copy(logs = emptyList(), lastSummary = null) }
    }
}