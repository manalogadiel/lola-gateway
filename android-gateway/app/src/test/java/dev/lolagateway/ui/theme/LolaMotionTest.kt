package dev.lolagateway.ui.theme

import dev.lolagateway.ui.components.GatewayTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LolaMotionTest {
    @Test
    fun dockSlotIndexMapsTabsCorrectly() {
        assertEquals(0, LolaMotion.dockSlotIndex(GatewayTab.HOME))
        assertEquals(0, LolaMotion.dockSlotIndex(GatewayTab.CHAT))
        assertEquals(1, LolaMotion.dockSlotIndex(GatewayTab.PEOPLE))
        assertEquals(2, LolaMotion.dockSlotIndex(GatewayTab.SETTINGS))
    }

    @Test
    fun tabDirectionMatchesSpatialOrder() {
        assertEquals(1, LolaMotion.tabDirection(GatewayTab.HOME, GatewayTab.PEOPLE))
        assertEquals(1, LolaMotion.tabDirection(GatewayTab.PEOPLE, GatewayTab.SETTINGS))
        assertEquals(-1, LolaMotion.tabDirection(GatewayTab.SETTINGS, GatewayTab.HOME))
        assertEquals(-1, LolaMotion.tabDirection(GatewayTab.SETTINGS, GatewayTab.PEOPLE))
        assertEquals(0, LolaMotion.tabDirection(GatewayTab.HOME, GatewayTab.HOME))
    }

    @Test
    fun themeSlotIndexMapsModesCorrectly() {
        assertEquals(0, LolaMotion.themeSlotIndex("SYSTEM"))
        assertEquals(1, LolaMotion.themeSlotIndex("LIGHT"))
        assertEquals(2, LolaMotion.themeSlotIndex("DARK"))
        assertEquals(0, LolaMotion.themeSlotIndex("UNKNOWN"))
    }

    @Test
    fun reducedMotionDetectsZeroAnimatorScale() {
        assertTrue(LolaMotion.isReducedMotion(0f))
        assertFalse(LolaMotion.isReducedMotion(1f))
        assertFalse(LolaMotion.isReducedMotion(0.5f))
    }

    @Test
    fun uiDurationsStayWithinEmilSub300msBudget() {
        assertTrue(LolaMotion.PressMs in 100..160)
        assertTrue(LolaMotion.ColorMs in 140..200)
        assertTrue(LolaMotion.TabMs <= 250)
        assertTrue(LolaMotion.PushMs < 300)
        assertTrue(LolaMotion.PopMs <= LolaMotion.PushMs)
        assertTrue(LolaMotion.RevealMs <= 250)
    }
}
