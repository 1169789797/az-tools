package com.qyan.aznews.chatmock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SingleChatSceneTest {
    @Test
    fun defaultScene_hasPeerAndMessages() {
        val scene = SingleChatScene.default()
        assertEquals("张三", scene.peerName)
        assertTrue(scene.messages.size >= 2)
        assertTrue(scene.messages.any { !it.fromSelf })
        assertTrue(scene.messages.any { it.fromSelf })
    }
}
