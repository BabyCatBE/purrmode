package com.babycatbe.purrmode

import com.babycatbe.purrmode.data.AudioAction
import com.babycatbe.purrmode.update.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataRulesTest {

    @Test
    fun versionComparisonIsNumeric() {
        assertTrue(Updater.isNewer("1.0.1", "1.0.0"))
        assertTrue(Updater.isNewer("1.10.0", "1.9.9"))
        assertTrue(Updater.isNewer("2.0.0", "1.99.99"))
        assertFalse(Updater.isNewer("1.0.0", "1.0.0"))
        assertFalse(Updater.isNewer("1.0.0", "1.0.1"))
        assertFalse(Updater.isNewer("", "1.0.0"))
    }

    @Test
    fun actionsSurviveJsonRoundTrip() {
        val original = listOf(
            AudioAction(id = "a", name = "Chuva", uri = "content://x/1", volume = 0.35f, repeat = true, timerMinutes = 30),
            AudioAction(id = "b", name = "Foco", uri = null, volume = 1f, repeat = false, timerMinutes = null),
        )
        val restored = AudioAction.listFromJson(AudioAction.listToJson(original))
        assertEquals(original, restored)
    }

    @Test
    fun brokenJsonYieldsEmptyListInsteadOfCrashing() {
        assertEquals(emptyList<AudioAction>(), AudioAction.listFromJson("not json"))
        assertEquals(emptyList<AudioAction>(), AudioAction.listFromJson(null))
    }

    @Test
    fun shortcutIdsDeriveFromTheActionIdOnly() {
        val action = AudioAction(id = "1234", name = "Um", uri = null)
        assertEquals("play-1234", action.playShortcutId)
        assertEquals("stop-1234", action.stopShortcutId)
        // Renaming must not move the shortcuts: Samsung keeps the id it already stored.
        val renamed = action.copy(name = "Dois")
        assertEquals(action.playShortcutId, renamed.playShortcutId)
        assertEquals(action.stopShortcutId, renamed.stopShortcutId)
    }

    @Test
    fun volumeIsClampedOnRead() {
        val restored = AudioAction.listFromJson(
            """[{"id":"a","name":"x","uri":null,"volume":4.0,"repeat":true,"timer":0}]""",
        )
        assertEquals(1f, restored.first().volume)
        assertEquals(null, restored.first().timerMinutes)
    }
}
