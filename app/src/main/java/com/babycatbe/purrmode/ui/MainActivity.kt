package com.babycatbe.purrmode.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.babycatbe.purrmode.data.ActionsRepository
import com.babycatbe.purrmode.playback.PlaybackStatus
import com.babycatbe.purrmode.shortcuts.DynamicShortcuts
import com.babycatbe.purrmode.shortcuts.ShortcutActivity
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
    }

    @Composable
    private fun App() {
        PurrModeTheme {
            // The app paints its own background: without this, the window background shows through and
            // light text lands on white in dark mode.
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AppContent()
            }
        }
    }

    @Composable
    private fun AppContent() {
            val context = LocalContext.current
            val repo = remember { ActionsRepository.get(context) }
            val actions by repo.actions.collectAsState(initial = emptyList())
            val status by PlaybackStatus.state.collectAsState()
            val scope = rememberCoroutineScope()
            var route by remember { mutableStateOf<Route>(Route.Home) }
            var draftId by remember { mutableStateOf("") }

            // Shortcuts mirror the actions: every change republishes them with the owner's names.
            LaunchedEffect(actions) { DynamicShortcuts.publish(context, actions) }

            val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= 33 &&
                    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            BackHandler(enabled = route != Route.Home) { route = Route.Home }

            val reduced = rememberReducedMotion()
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    val enter =
                        if (reduced) {
                            fadeIn(tween(1))
                        } else {
                            fadeIn(tween(Motion.SCREEN_IN_MS, easing = LinearOutSlowInEasing)) +
                                slideInVertically(tween(Motion.SCREEN_IN_MS, easing = LinearOutSlowInEasing)) { it / 40 }
                        }
                    val exit =
                        if (reduced) {
                            fadeOut(tween(1))
                        } else {
                            fadeOut(tween(Motion.SCREEN_OUT_MS)) +
                                slideOutVertically(tween(Motion.SCREEN_OUT_MS)) { -it / 60 }
                        }
                    enter togetherWith exit
                },
                // Screens are lists: never animate their size, only opacity and a short offset.
                label = "route",
            ) { current ->
                when (current) {
                Route.Home -> HomeScreen(
                    actions = actions,
                    status = status,
                    onEdit = { route = Route.Editor(it.id) },
                    onNew = {
                        draftId = UUID.randomUUID().toString()
                        route = Route.Editor(null)
                    },
                    onStopAll = { stopAll(context) },
                    onSettings = { route = Route.Settings },
                )

                is Route.Editor -> {
                    val existing = actions.firstOrNull { it.id == current.id }
                    EditorScreen(
                        existing = existing,
                        newId = draftId,
                        playingId = status.actionId?.takeIf { status.playing },
                        onSave = { action ->
                            scope.launch { repo.save(action) }
                            route = Route.Home
                        },
                        onDelete = { action ->
                            scope.launch { repo.delete(action.id) }
                            route = Route.Home
                        },
                        onTest = { action ->
                            scope.launch { repo.save(action) }
                            play(context, action.id)
                        },
                        onStop = { stopAll(context) },
                        onBack = { route = Route.Home },
                    )
                }

                Route.Settings -> SettingsScreen(
                    version = versionName(context),
                    onBack = { route = Route.Home },
                    onIntegration = { route = Route.Integration },
                    onLog = { route = Route.Log },
                )

                Route.Integration -> IntegrationScreen(onBack = { route = Route.Settings })
                Route.Log -> LogScreen(onBack = { route = Route.Settings })
                }
            }
    }

    private fun play(context: Context, actionId: String) {
        context.startActivity(
            Intent(context, ShortcutActivity::class.java)
                .setAction(ShortcutActivity.ACTION_PLAY)
                .putExtra(ShortcutActivity.EXTRA_ACTION_ID, actionId)
                .putExtra(ShortcutActivity.EXTRA_SOURCE, "app")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun stopAll(context: Context) {
        context.startActivity(
            Intent(context, ShortcutActivity::class.java)
                .setAction(ShortcutActivity.ACTION_STOP_ALL)
                .putExtra(ShortcutActivity.EXTRA_SOURCE, "app")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun versionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }.getOrDefault("")

    private sealed interface Route {
        data object Home : Route
        data class Editor(val id: String?) : Route
        data object Settings : Route
        data object Integration : Route
        data object Log : Route
    }
}
