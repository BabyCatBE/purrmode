package com.babycatbe.purrmode.ui

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.data.TestSound
import com.babycatbe.purrmode.shortcuts.DynamicShortcuts
import com.babycatbe.purrmode.shortcuts.ShortcutActivity
import kotlinx.coroutines.delay

/** Diagnostic screen only; the real interface comes after the Samsung integration is proven. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DynamicShortcuts.publish(this)
        setContent {
            val dark = isSystemInDarkTheme()
            val context = LocalContext.current
            val colors = when {
                android.os.Build.VERSION.SDK_INT >= 31 ->
                    if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                dark -> darkColorScheme()
                else -> lightColorScheme()
            }
            MaterialTheme(colorScheme = colors) { Surface(Modifier.fillMaxSize()) { Diagnostic() } }
        }
    }

    @Composable
    private fun Diagnostic() {
        var lines by remember { mutableStateOf(emptyList<String>()) }
        var fileName by remember { mutableStateOf(TestSound.picked(this)?.lastPathSegment) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                TestSound.pick(this, uri)
                fileName = uri.lastPathSegment
                EventLog.add(this, "áudio escolhido")
            }
        }
        val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) {
            if (android.os.Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            while (true) {
                lines = EventLog.read(this@MainActivity).asReversed()
                delay(1_000)
            }
        }
        Column(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PurrMode · diagnóstico", style = MaterialTheme.typography.headlineMedium)
            Text("Áudio: ${fileName ?: "toque de teste embutido"}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { run(ShortcutActivity.ACTION_PLAY) }) { Text("Tocar") }
                Button(onClick = { run(ShortcutActivity.ACTION_STOP) }) { Text("Parar") }
                OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) { Text("Escolher áudio") }
            }
            OutlinedButton(onClick = { EventLog.clear(this@MainActivity) }) { Text("Limpar registro") }
            LazyColumn(Modifier.fillMaxSize()) {
                items(lines) { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }

    private fun run(action: String) {
        startActivity(
            Intent(this, ShortcutActivity::class.java).setAction(action).putExtra(ShortcutActivity.EXTRA_SOURCE, "app"),
        )
    }
}
