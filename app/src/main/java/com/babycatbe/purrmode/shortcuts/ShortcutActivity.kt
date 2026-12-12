package com.babycatbe.purrmode.shortcuts

import android.app.Activity
import android.app.KeyguardManager
import android.content.ComponentName
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.playback.PlaybackService
import com.google.common.util.concurrent.ListenableFuture

/**
 * Invisible screen behind every shortcut. It must stay alive until playback has started,
 * because Android only lets a visible app start audio.
 */
class ShortcutActivity : Activity() {

    private var future: ListenableFuture<MediaController>? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val play = intent.action == ACTION_PLAY
        val locked = getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val screenOn = getSystemService(PowerManager::class.java).isInteractive
        EventLog.add(
            this,
            "ATALHO ${if (play) "Tocar" else "Parar"} [${intent.getStringExtra(EXTRA_SOURCE) ?: "estático"}] " +
                "origem=${referrer?.host ?: "?"} bloqueado=$locked tela=${if (screenOn) "acesa" else "apagada"}",
        )
        if (play) play() else {
            val service = PlaybackService.instance
            if (service == null) EventLog.add(this, "nada tocando; nada a parar") else service.stopNow("atalho Parar")
            finish()
        }
    }

    private fun play() {
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val pending = MediaController.Builder(this, token).buildAsync()
        future = pending
        pending.addListener({
            try {
                start(pending.get())
            } catch (e: Exception) {
                EventLog.add(this, "ERRO ao iniciar: ${e.javaClass.simpleName}")
                finish()
            }
        }, mainExecutor)
        handler.postDelayed({
            EventLog.add(this, "ERRO: o áudio não começou em ${TIMEOUT_MS / 1000}s")
            finish()
        }, TIMEOUT_MS)
    }

    private fun start(controller: MediaController) {
        if (controller.isPlaying) {
            EventLog.add(this, "já estava tocando; nada muda")
            finish()
            return
        }
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // Short grace period so the service is in the foreground before we disappear.
                if (isPlaying) handler.postDelayed({ finish() }, GRACE_MS)
            }
        })
        controller.setMediaItem(MediaItem.Builder().setMediaId("diagnostic").build())
        controller.prepare()
        controller.play()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        future?.let(MediaController::releaseFuture)
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.babycatbe.purrmode.PLAY"
        const val ACTION_STOP = "com.babycatbe.purrmode.STOP"
        const val EXTRA_SOURCE = "source"
        private const val GRACE_MS = 1_500L
        private const val TIMEOUT_MS = 8_000L
    }
}
