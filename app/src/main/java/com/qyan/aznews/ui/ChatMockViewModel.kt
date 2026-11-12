package com.qyan.aznews.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qyan.aznews.chatmock.ChatPerson
import com.qyan.aznews.chatmock.SingleChatMessage
import com.qyan.aznews.chatmock.SingleChatRenderer
import com.qyan.aznews.chatmock.SingleChatScene
import com.qyan.aznews.data.ImageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class ChatMockEditorState(
    val peerName: String = "张三",
    val messages: List<SingleChatMessage> = emptyList(),
)

data class ChatMockUiState(
    val editor: ChatMockEditorState = ChatMockEditorState(),
    val bitmap: Bitmap? = null,
    val generating: Boolean = false,
    val saving: Boolean = false,
)

class ChatMockViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(ChatMockUiState())
    val state: StateFlow<ChatMockUiState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        resetToDefault()
    }

    fun resetToDefault() {
        val sample = SingleChatScene.default()
        _state.update {
            it.copy(
                editor = ChatMockEditorState(
                    peerName = sample.peerName,
                    messages = sample.messages,
                ),
                bitmap = null,
            )
        }
    }

    fun setPeerName(name: String) {
        _state.update { it.copy(editor = it.editor.copy(peerName = name)) }
    }

    fun updateMessageText(id: String, text: String) {
        _state.update { state ->
            state.copy(
                editor = state.editor.copy(
                    messages = state.editor.messages.map { msg ->
                        if (msg.id == id) msg.copy(text = text) else msg
                    },
                ),
            )
        }
    }

    fun updateMessageTimeDivider(id: String, timeDivider: String) {
        _state.update { state ->
            state.copy(
                editor = state.editor.copy(
                    messages = state.editor.messages.map { msg ->
                        if (msg.id == id) msg.copy(timeDivider = timeDivider.ifBlank { null }) else msg
                    },
                ),
            )
        }
    }

    fun toggleMessageSide(id: String) {
        _state.update { state ->
            state.copy(
                editor = state.editor.copy(
                    messages = state.editor.messages.map { msg ->
                        if (msg.id == id) msg.copy(fromSelf = !msg.fromSelf) else msg
                    },
                ),
            )
        }
    }

    fun addMessage(fromSelf: Boolean = false) {
        _state.update { state ->
            state.copy(
                editor = state.editor.copy(
                    messages = state.editor.messages + SingleChatMessage(
                        id = UUID.randomUUID().toString(),
                        fromSelf = fromSelf,
                        text = "",
                    ),
                ),
            )
        }
    }

    fun removeMessage(id: String) {
        _state.update { state ->
            state.copy(
                editor = state.editor.copy(
                    messages = state.editor.messages.filterNot { it.id == id },
                ),
            )
        }
    }

    fun moveMessageUp(id: String) {
        _state.update { state ->
            val list = state.editor.messages.toMutableList()
            val index = list.indexOfFirst { it.id == id }
            if (index <= 0) return@update state
            list.add(index - 1, list.removeAt(index))
            state.copy(editor = state.editor.copy(messages = list))
        }
    }

    fun moveMessageDown(id: String) {
        _state.update { state ->
            val list = state.editor.messages.toMutableList()
            val index = list.indexOfFirst { it.id == id }
            if (index < 0 || index >= list.lastIndex) return@update state
            list.add(index + 1, list.removeAt(index))
            state.copy(editor = state.editor.copy(messages = list))
        }
    }

    fun generate() {
        if (_state.value.generating) return
        viewModelScope.launch {
            _state.update { it.copy(generating = true) }
            val scene = buildScene(_state.value.editor)
            val result = runCatching {
                withContext(Dispatchers.Default) {
                    SingleChatRenderer.render(scene)
                }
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
                ImageStore.saveToGallery(getApplication(), bitmap, "阿Z聊天模拟")
            }
            _state.update { it.copy(saving = false) }
            result.onSuccess { name -> say("已保存到相册：$name") }
                .onFailure { say(it.message ?: "保存失败") }
        }
    }

    fun share(context: android.content.Context) {
        val bitmap = _state.value.bitmap ?: return
        runCatching {
            ImageStore.share(context, bitmap, chooserTitle = "分享聊天模拟图", fileNamePrefix = "chatmock")
        }
            .onFailure { say(it.message ?: "分享失败") }
    }

    fun notify(message: String) = say(message)

    private fun buildScene(editor: ChatMockEditorState): SingleChatScene {
        val peerName = editor.peerName.trim().ifBlank { "对方" }
        val letter = peerName.take(1)
        return SingleChatScene(
            peerName = peerName,
            peer = ChatPerson(
                nickname = peerName,
                avatarColor = Color.parseColor("#5B8FF9"),
                avatarLetter = letter,
            ),
            self = ChatPerson(
                nickname = "我",
                avatarColor = Color.parseColor("#5AD8A6"),
                avatarLetter = "我",
            ),
            messages = editor.messages.filter { it.text.isNotBlank() }.ifEmpty {
                listOf(
                    SingleChatMessage(fromSelf = false, text = "…"),
                )
            },
        )
    }

    private fun say(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }
}
