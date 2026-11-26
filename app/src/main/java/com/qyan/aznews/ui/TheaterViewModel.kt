package com.qyan.aznews.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qyan.aznews.data.ImageStore
import com.qyan.aznews.poster.PosterAssets
import com.qyan.aznews.poster.PosterRenderer
import com.qyan.aznews.theater.TheaterCatalog
import com.qyan.aznews.theater.TheaterPoster
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TheaterUiState(
    val selectedCategoryIds: Set<String> = TheaterCatalog.categories.map { it.id }.toSet(),
    val bitmap: Bitmap? = null,
    val generating: Boolean = false,
    val saving: Boolean = false,
)

class TheaterViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(TheaterUiState())
    val state: StateFlow<TheaterUiState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun toggleCategory(id: String) {
        _state.update { current ->
            val next = if (id in current.selectedCategoryIds) {
                current.selectedCategoryIds - id
            } else {
                current.selectedCategoryIds + id
            }
            current.copy(selectedCategoryIds = next.ifEmpty { setOf(id) })
        }
    }

    fun selectAllCategories() {
        _state.update {
            it.copy(selectedCategoryIds = TheaterCatalog.categories.map { cat -> cat.id }.toSet())
        }
    }

    fun generate() {
        if (_state.value.generating) return
        if (_state.value.selectedCategoryIds.isEmpty()) {
            say("请至少勾选一个分类")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(generating = true) }
            val selection = _state.value.selectedCategoryIds
            val result = runCatching {
                val poster = TheaterPoster.compose(selectedCategoryIds = selection)
                val icon = PosterAssets.loadToolIcon(getApplication())
                PosterRenderer.render(poster, toolIcon = icon)
            }
            result.onSuccess { image ->
                _state.update { it.copy(generating = false, bitmap = image) }
            }.onFailure { error ->
                _state.update { it.copy(generating = false) }
                say(error.message ?: "图片没生成")
            }
        }
    }

    fun closePreview() {
        _state.update { it.copy(bitmap = null, saving = false) }
    }

    fun save() {
        val bitmap = _state.value.bitmap ?: return
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = runCatching {
                ImageStore.saveToGallery(getApplication(), bitmap, "阿Z热门剧场")
            }
            _state.update { it.copy(saving = false) }
            result.onSuccess { name -> say("已保存到相册：$name") }
                .onFailure { say(it.message ?: "保存失败") }
        }
    }

    fun share(context: android.content.Context) {
        val bitmap = _state.value.bitmap ?: return
        runCatching {
            ImageStore.share(
                context,
                bitmap,
                chooserTitle = "分享热门剧场",
                fileNamePrefix = "theater",
            )
        }.onFailure { say(it.message ?: "分享失败") }
    }

    private fun say(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }
}