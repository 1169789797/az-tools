package com.qyan.aznews.chatmock

import java.util.UUID

data class ChatPerson(
    val nickname: String,
    val avatarColor: Int,
    val avatarLetter: String,
)

data class SingleChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromSelf: Boolean,
    val text: String,
    val timeDivider: String? = null,
)

data class SingleChatScene(
    val peerName: String,
    val peer: ChatPerson,
    val self: ChatPerson,
    val messages: List<SingleChatMessage>,
) {
    companion object {
        fun default(): SingleChatScene {
            val peerName = "张三"
            return SingleChatScene(
                peerName = peerName,
                peer = ChatPerson(
                    nickname = peerName,
                    avatarColor = 0xFF5B8FF9.toInt(),
                    avatarLetter = peerName.take(1).ifEmpty { "?" },
                ),
                self = ChatPerson(
                    nickname = "我",
                    avatarColor = 0xFF5AD8A6.toInt(),
                    avatarLetter = "我",
                ),
                messages = listOf(
                    SingleChatMessage(fromSelf = false, text = "在吗"),
                    SingleChatMessage(fromSelf = true, text = "在的，怎么了"),
                ),
            )
        }
    }
}
