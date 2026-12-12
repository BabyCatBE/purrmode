package com.babycatbe.purrmode

import com.babycatbe.purrmode.playback.DndStopRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DndStopRuleTest {
    @Test
    fun neverStopsWhenDndWasNeverOn() {
        val rule = DndStopRule()
        assertFalse(rule.shouldStop(false))
        assertFalse(rule.shouldStop(false))
    }

    @Test
    fun stopsWhenDndTurnsOffAfterBeingOn() {
        val rule = DndStopRule()
        assertFalse(rule.shouldStop(false))
        assertFalse(rule.shouldStop(true))
        assertTrue(rule.shouldStop(false))
    }
}
