package com.babycatbe.purrmode

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.babycatbe.purrmode.data.AudioAction
import com.babycatbe.purrmode.playback.PlaybackStatus
import com.babycatbe.purrmode.ui.EditorScreen
import com.babycatbe.purrmode.ui.HomeScreen
import com.babycatbe.purrmode.ui.IntegrationScreen
import com.babycatbe.purrmode.ui.PurrModeTheme
import com.babycatbe.purrmode.ui.SettingsScreen
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real screens on the JVM, so the interface can be reviewed without a phone.
 * Screenshots are build output, never committed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val actions = listOf(
        AudioAction(id = "1", name = "Chuva para dormir", uri = "content://demo/rain.m4a", volume = 0.6f, repeat = true),
        AudioAction(id = "2", name = "Ruído marrom", uri = "content://demo/brown.m4a", volume = 0.4f, repeat = true, timerMinutes = 30),
        AudioAction(id = "3", name = "Foco", uri = "content://demo/focus.m4a", volume = 0.8f, repeat = false),
    )

    private fun shot(name: String, dark: Boolean, content: @Composable () -> Unit) {
        compose.setContent { PurrModeTheme(dark = dark) { content() } }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test
    fun homeDark() = shot("home-dark", dark = true) {
        HomeScreen(
            actions = actions,
            status = PlaybackStatus.State(actionId = "1", actionName = "Chuva para dormir", playing = true),
            onEdit = {},
            onNew = {},
            onStopAll = {},
            onSettings = {},
        )
    }

    @Test
    fun homeLight() = shot("home-light", dark = false) {
        HomeScreen(
            actions = actions,
            status = PlaybackStatus.State(),
            onEdit = {},
            onNew = {},
            onStopAll = {},
            onSettings = {},
        )
    }

    @Test
    fun homeEmpty() = shot("home-empty", dark = true) {
        HomeScreen(
            actions = emptyList(),
            status = PlaybackStatus.State(),
            onEdit = {},
            onNew = {},
            onStopAll = {},
            onSettings = {},
        )
    }

    @Test
    fun editorDark() = shot("editor-dark", dark = true) {
        EditorScreen(
            existing = actions[1],
            newId = "new",
            playingId = null,
            onSave = {},
            onDelete = {},
            onTest = {},
            onStop = {},
            onBack = {},
        )
    }

    @Test
    fun settingsDark() = shot("settings-dark", dark = true) {
        SettingsScreen(version = "1.0.0", onBack = {}, onIntegration = {}, onLog = {})
    }

    @Test
    fun integrationDark() = shot("integration-dark", dark = true) {
        IntegrationScreen(onBack = {})
    }
}
