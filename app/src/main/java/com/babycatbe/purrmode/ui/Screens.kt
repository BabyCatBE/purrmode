package com.babycatbe.purrmode.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babycatbe.purrmode.R
import com.babycatbe.purrmode.data.AudioAction
import com.babycatbe.purrmode.data.AudioStore
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.playback.PlaybackStatus
import com.babycatbe.purrmode.update.Updater
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/* ---------------------------------------------------------------- shared pieces */

@Composable
private fun ScreenTitle(text: String, onBack: (() -> Unit)? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null)
            }
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { content() }
    }
}

/* ---------------------------------------------------------------- home */

@Composable
fun HomeScreen(
    actions: List<AudioAction>,
    status: PlaybackStatus.State,
    onEdit: (AudioAction) -> Unit,
    onNew: () -> Unit,
    onStopAll: () -> Unit,
    onSettings: () -> Unit,
) {
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 1 || listState.firstVisibleItemScrollOffset > 48
        }
    }
    // Translucent chrome over the content, One UI style: the title shrinks into a floating bar
    // instead of pushing the list down. Opacity only, so scrolling never animates layout.
    val barAlpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = Motion.Gentle,
        label = "top-bar",
    )
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ScreenTitle("PurrMode", trailing = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                    }
                })
            }
            item {
                Text(
                    stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item { PlaybackBar(status, onStopAll) }
            if (actions.isEmpty()) {
                item { EmptyState() }
            } else {
                items(actions, key = { it.id }) { action ->
                    ActionCard(action, playing = status.playing && status.actionId == action.id, onClick = { onEdit(action) })
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onNew,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.action_new)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp).navigationBarsPadding(),
        )
        if (barAlpha > 0.02f) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .graphicsLayer { alpha = barAlpha },
            ) {
                Row(
                    Modifier.statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "PurrMode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackBar(status: PlaybackStatus.State, onStopAll: () -> Unit) {
    val text = when {
        status.error != null -> stringResource(R.string.state_error, status.error)
        status.playing -> stringResource(R.string.state_playing, status.actionName.orEmpty())
        else -> stringResource(R.string.state_idle)
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (status.error != null) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status.playing) {
                PlayingBars(color = MaterialTheme.colorScheme.primary)
            } else {
                Text(
                    "○",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                color = if (status.error != null) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            if (status.playing) {
                TextButton(onClick = onStopAll) { Text(stringResource(R.string.stop_all)) }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    SectionCard {
        Text(stringResource(R.string.home_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ActionCard(action: AudioAction, playing: Boolean, onClick: () -> Unit) {
    val (press, interaction) = rememberPressFeedback()
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (playing) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(press)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                action.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.2).sp,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Badge(
                    if (action.repeat) stringResource(R.string.repeat_badge) else stringResource(R.string.once_badge),
                )
                action.timerMinutes?.let { Badge(stringResource(R.string.timer_badge, it)) }
                Badge("${(action.volume * 100).roundToInt()}%")
                if (playing) {
                    Spacer(Modifier.weight(1f))
                    PlayingBars(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/* ---------------------------------------------------------------- editor */

@Composable
fun EditorScreen(
    existing: AudioAction?,
    newId: String,
    playingId: String?,
    onSave: (AudioAction) -> Unit,
    onDelete: (AudioAction) -> Unit,
    onTest: (AudioAction) -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var uri by remember { mutableStateOf(existing?.uri) }
    var volume by remember { mutableStateOf(existing?.volume ?: 1f) }
    var repeat by remember { mutableStateOf(existing?.repeat ?: true) }
    var timer by remember { mutableStateOf(existing?.timerMinutes) }
    var confirmDelete by remember { mutableStateOf(false) }
    val fileName = remember(uri) { AudioStore.displayName(context, uri?.let(Uri::parse)) }
    val readable = remember(uri) { AudioStore.isReadable(context, uri?.let(Uri::parse)) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) {
            AudioStore.takePersistentAccess(context, picked)
            uri = picked.toString()
        }
    }

    val current = {
        AudioAction(
            id = existing?.id ?: newId,
            name = name.trim(),
            uri = uri,
            volume = volume,
            repeat = repeat,
            timerMinutes = timer,
        )
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        ScreenTitle(stringResource(R.string.action_edit), onBack = onBack)
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(stringResource(R.string.field_name), style = MaterialTheme.typography.labelLarge)
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.field_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Text(stringResource(R.string.field_file), style = MaterialTheme.typography.labelLarge)
            Text(
                fileName ?: stringResource(R.string.field_file_none),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (uri != null && !readable) {
                Text(
                    stringResource(R.string.field_file_missing),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) {
                Text(stringResource(R.string.file_choose))
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.field_volume), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Text("${(volume * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
            }
            Slider(value = volume, onValueChange = { volume = it })
            Text(
                stringResource(R.string.field_volume_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_repeat), style = MaterialTheme.typography.labelLarge)
                    Text(
                        stringResource(if (repeat) R.string.field_repeat_hint_on else R.string.field_repeat_hint_off),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = repeat, onCheckedChange = { repeat = it })
            }
            HorizontalDivider()
            Text(stringResource(R.string.field_timer), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    ChoiceChip(stringResource(R.string.timer_none), timer == null) { timer = null }
                }
                items(listOf(5, 15, 30, 60, 120)) { minutes ->
                    ChoiceChip(stringResource(R.string.timer_badge, minutes), timer == minutes) { timer = minutes }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isPlaying = playingId != null && playingId == (existing?.id ?: newId)
            if (isPlaying) {
                OutlinedButton(onClick = onStop) { Text(stringResource(R.string.stop)) }
            } else {
                OutlinedButton(
                    onClick = { onTest(current()) },
                    enabled = name.isNotBlank() && uri != null && readable,
                ) { Text(stringResource(R.string.test)) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onSave(current()) },
            enabled = name.isNotBlank() && uri != null && readable,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.save)) }
        if (existing != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.delete))
            }
        }
        Spacer(Modifier.height(40.dp))
    }

    if (confirmDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_body, existing.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete(existing)
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

/* ---------------------------------------------------------------- settings */

@Composable
fun SettingsScreen(version: String, onBack: () -> Unit, onIntegration: () -> Unit, onLog: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notifications by remember { mutableStateOf(hasNotifications(context)) }
    var checking by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<Updater.Release?>(null) }
    var upToDate by remember { mutableStateOf(false) }
    var downloadState by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        ScreenTitle(stringResource(R.string.settings), onBack = onBack)
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.notifications), style = MaterialTheme.typography.labelLarge)
                    Text(
                        stringResource(if (notifications) R.string.notifications_granted else R.string.notifications_needed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!notifications) {
                    TextButton(onClick = { openNotificationSettings(context) }) {
                        Text(stringResource(R.string.permission_allow))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            TextButton(onClick = onIntegration, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.integration))
            }
            HorizontalDivider()
            TextButton(onClick = onLog, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.log))
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Text(stringResource(R.string.version, version), style = MaterialTheme.typography.labelLarge)
            when {
                release != null -> Text(
                    stringResource(R.string.update_found, release!!.version),
                    style = MaterialTheme.typography.bodyLarge,
                )
                upToDate -> Text(stringResource(R.string.update_up_to_date), style = MaterialTheme.typography.bodyMedium)
            }
            if (release?.notes != null) {
                Text(stringResource(R.string.update_notes), style = MaterialTheme.typography.labelMedium)
                Text(
                    release!!.notes.orEmpty().take(400),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (downloadState.isNotEmpty()) {
                Text(downloadState, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (release == null) {
                    OutlinedButton(
                        onClick = {
                            checking = true
                            downloadState = ""
                            scope.launch {
                                val found = runCatching { Updater.check(context) }.getOrNull()
                                release = found
                                upToDate = found == null
                                checking = false
                            }
                        },
                        enabled = !checking,
                    ) {
                        Text(stringResource(if (checking) R.string.update_checking else R.string.check_update))
                    }
                } else {
                    Button(
                        onClick = {
                            val target = release ?: return@Button
                            downloadState = context.getString(R.string.update_downloading)
                            scope.launch {
                                val file = runCatching { Updater.download(context, target) }.getOrNull()
                                downloadState = when {
                                    file == null -> context.getString(R.string.update_checksum_failed)
                                    else -> {
                                        Updater.install(context, file)
                                        context.getString(R.string.update_ready)
                                    }
                                }
                            }
                        },
                    ) { Text(stringResource(R.string.update_download)) }
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

private fun hasNotifications(context: android.content.Context): Boolean =
    if (android.os.Build.VERSION.SDK_INT >= 33) {
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun openNotificationSettings(context: android.content.Context) {
    val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

/* ---------------------------------------------------------------- integration + log */

@Composable
fun IntegrationScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        ScreenTitle(stringResource(R.string.integration), onBack = onBack)
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                stringResource(R.string.integration_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Step(1, stringResource(R.string.integration_step_1))
            Step(2, stringResource(R.string.integration_step_2))
            Step(3, stringResource(R.string.integration_step_3))
            Step(4, stringResource(R.string.integration_step_4))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.integration_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = MaterialTheme.shapes.extraSmall, color = MaterialTheme.colorScheme.primary) {
            Text(
                number.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
fun LogScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var lines by remember { mutableStateOf(EventLog.read(context).asReversed()) }
    LaunchedEffect(Unit) {
        while (true) {
            lines = EventLog.read(context).asReversed()
            delay(1_000)
        }
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
        ScreenTitle(stringResource(R.string.log), onBack = onBack)
        TextButton(onClick = { EventLog.clear(context) }) { Text(stringResource(R.string.log_clear)) }
        LazyColumn(Modifier.fillMaxSize()) {
            items(lines) { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (line.contains("ERRO")) Color(0xFFE57373) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }
        }
    }
}
