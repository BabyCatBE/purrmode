package com.babycatbe.purrmode.shortcuts

import android.app.Activity
import android.app.KeyguardManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.babycatbe.purrmode.data.ActionsRepository
import com.babycatbe.purrmode.data.AudioAction
import com.babycatbe.purrmode.data.AudioStore
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.playback.PlaybackService
import com.babycatbe.purrmode.playback.PlaybackStatus
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Invisible screen behind every shortcut: the only entry point Samsung can call.
 * It must stay alive until playback has started, because Android only lets a visible app start audio.
 *
 * A second intent can arrive while this screen is still alive (Android delivers it to the running
 * instance), so [onNewIntent] is handled as well: without it, switching modes inside the grace
 * period would be silently dropped.
 */
class ShortcutActivity : Activity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var future: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var finishing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        finishing = false
        handle(intent)
    }

    private fun handle(intent: Intent) {
        val play = intent.action == ACTION_PLAY
        val actionId = intent.getStringExtra(EXTRA_ACTION_ID)
        val locked = getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val screenOn = getSystemService(PowerManager::class.java).isInteractive
        EventLog.add(
            this,
            "ATALHO ${if (play) "Tocar" else "Parar"} [${intent.getStringExtra(EXTRA_SOURCE) ?: "estático"}] " +
                "origem=${referrer?.host ?: "?"} bloqueado=$locked tela=${if (screenOn) "acesa" else "apagada"} " +
                "ação=${actionId ?: "-"}",
        )
        if (play) playAction(actionId) else stopAll()
    }

    private fun stopAll() {
        val service = PlaybackService.instance
        if (service == null) {
            EventLog.add(this, "nada tocando; nada a parar")
            PlaybackStatus.clearError()
        } else {
            service.stopNow("atalho Parar")
        }
        finishOnce()
    }

    private fun playAction(actionId: String?) {
        if (actionId == null) {
            fail("atalho sem ação")
            return
        }
        val state = PlaybackStatus.state.value
        if (state.playing && state.actionId == actionId) {
            EventLog.add(this, "já estava tocando; nada muda")
            finishOnce()
            return
        }
        scope.launch {
            val action = withContext(Dispatchers.IO) {
                ActionsRepository.get(this@ShortcutActivity).find(actionId)
            }
            if (action == null) {
                fail("ação não encontrada")
                return@launch
            }
            val uri = AudioStore.uriOf(action)
            if (!AudioStore.isReadable(this@ShortcutActivity, uri)) {
                fail("arquivo indisponível: ${action.name}")
                return@launch
            }
            startPlayback(action, uri!!)
        }
    }

    private fun startPlayback(action: AudioAction, uri: Uri) {
        // A switch of actions while this screen is still alive replaces the media item on the same
        // session, so there is never a second player.
        val ready = controller
        if (ready != null) {
            ready.startAction(action, uri)
            return
        }
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val pending = MediaController.Builder(this, token).buildAsync()
        future = pending
        pending.addListener(
            {
                try {
                    val built = pending.get()
                    controller = built
                    built.startAction(action, uri)
                } catch (e: Exception) {
                    fail("erro ao iniciar: ${e.javaClass.simpleName}")
                }
            },
            mainExecutor,
        )
        handler.postDelayed(
            {
                if (controller == null) fail("o áudio não começou em ${TIMEOUT_MS / 1000}s")
            },
            TIMEOUT_MS,
        )
    }

    private fun MediaController.startAction(action: AudioAction, uri: Uri) {
        addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // Small grace period, so the service reaches the foreground before this screen closes.
                if (isPlaying) handler.postDelayed({ finishOnce() }, GRACE_MS)
            }
        })
        setMediaItem(buildItem(action, uri))
        prepare()
        play()
    }

    private fun buildItem(action: AudioAction, uri: Uri): MediaItem = MediaItem.Builder()
        .setMediaId(action.id)
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(action.name)
                .setExtras(
                    Bundle().apply {
                        putString(PlaybackService.EXTRA_NAME, action.name)
                        putFloat(PlaybackService.EXTRA_VOLUME, action.volume)
                        putBoolean(PlaybackService.EXTRA_REPEAT, action.repeat)
                        putInt(PlaybackService.EXTRA_TIMER, action.timerMinutes ?: 0)
                    },
                )
                .build(),
        )
        .build()

    private fun fail(message: String) {
        EventLog.add(this, "ERRO: $message")
        PlaybackStatus.failed(null, null, message)
        finishOnce()
    }

    private fun finishOnce() {
        if (finishing) return
        finishing = true
        handler.removeCallbacksAndMessages(null)
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        future?.let { MediaController.releaseFuture(it) }
        controller = null
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.babycatbe.purrmode.PLAY"
        const val ACTION_STOP = "com.babycatbe.purrmode.STOP"
        const val ACTION_STOP_ALL = "com.babycatbe.purrmode.STOP_ALL"
        const val EXTRA_SOURCE = "source"
        const val EXTRA_ACTION_ID = "action"
        private const val GRACE_MS = 1_500L
        private const val TIMEOUT_MS = 8_000L
    }
}
