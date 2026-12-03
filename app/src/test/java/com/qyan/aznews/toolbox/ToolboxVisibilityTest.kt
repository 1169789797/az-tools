package com.qyan.aznews.toolbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolboxVisibilityTest {

    @Test
    fun defaultHidesThreeModules() {
        val visible = Toolbox.visibleTools(adminMode = false)
        val ids = visible.map { it.id }.toSet()
        assertFalse(ids.contains("wellness"))
        assertFalse(ids.contains("commune"))
        assertFalse(ids.contains("dev-ai"))
        assertTrue(ids.contains("news"))
        assertTrue(ids.contains("wechat-grab"))
        assertEquals(Toolbox.tools.size - 3, visible.size)
    }

    @Test
    fun adminShowsAll() {
        assertEquals(Toolbox.tools.size, Toolbox.visibleTools(adminMode = true).size)
    }
}