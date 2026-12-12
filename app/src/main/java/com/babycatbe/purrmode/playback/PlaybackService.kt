package com.babycatbe.purrmode.playback

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.ui.MainActivity

/**
 * The only player of the app. It exists only while something is playing, and every stop path goes
 * through [stopNow], so player, session, wake lock and notification all disappear together.
 *
 * The configuration of the action (name, volume, repeat, timer) travels inside the media item extras,
 * which keeps the service free of storage reads while it is starting audio.
 */
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null
    private var player: ExoPlayer? = null
    private val dndRule = DndStopRule()
    private val handler = Handler(Looper.getMainLooper())
    private var currentId: String? = null
    private var currentName: String? = null
    private var timer: Runnable? = null

    private val dndReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = checkDnd()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val exo = ExoPlayer.Builder(this)
            .setAudioAttributes(attributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                log("player: ${if (isPlaying) "tocando" else "parado/pausado"}")
                if (isPlaying) PlaybackStatus.playing(currentId.orEmpty(), currentName.orEmpty())
            }

            override fun onPlaybackSuppressionReasonChanged(reason: Int) {
                if (reason != Player.PLAYBACK_SUPPRESSION_REASON_NONE) log("player: suprimido pelo sistema ($reason)")
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (mediaItem != null) applyConfiguration(mediaItem)
            }

            override fun onPlaybackStateChanged(state: Int) {
                // Single play: the file ended, nothing is left to do.
                if (state == Player.STATE_ENDED) stopNow("fim do áudio")
            }

            override fun onPlayerError(error: PlaybackException) {
                val message = error.errorCodeName
                log("ERRO no player: $message")
                PlaybackStatus.failed(currentId, currentName, message)
                stopNow("erro: $message")
            }
        })
        player = exo
        session = MediaSession.Builder(this, exo).setCallback(Callback()).build()
        registerReceiver(dndReceiver, IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED))
        checkDnd()
        log("serviço criado")
    }

    /** Applies the configuration that came with the current media item. */
    private fun applyConfiguration(item: MediaItem) {
        val extras = item.mediaMetadata.extras
        currentId = item.mediaId
        currentName = extras?.getString(EXTRA_NAME)
        val volume = (extras?.getFloat(EXTRA_VOLUME, 1f) ?: 1f).coerceIn(0f, 1f)
        val repeat = extras?.getBoolean(EXTRA_REPEAT, true) ?: true
        player?.let { exo ->
            exo.volume = volume
            exo.repeatMode = if (repeat) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        }
        timer?.let(handler::removeCallbacks)
        timer = null
        val minutes = extras?.getInt(EXTRA_TIMER, 0) ?: 0
        if (minutes > 0) {
            val stop = Runnable { stopNow("timer de $minutes min") }
            timer = stop
            handler.postDelayed(stop, minutes * 60_000L)
        }
        log("configuração: volume=$volume repetir=$repeat timer=$minutes")
    }

    private fun checkDnd() {
        val filter = getSystemService(NotificationManager::class.java).currentInterruptionFilter
        val on = filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
            filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        log("Não Perturbe: ${if (on) "ligado" else "desligado"}")
        if (dndRule.shouldStop(on)) stopNow("Não Perturbe desligou")
    }

    fun stopNow(reason: String) {
        log("parando: $reason")
        timer?.let(handler::removeCallbacks)
        timer = null
        player?.run {
            stop()
            clearMediaItems()
        }
        PlaybackStatus.stopped()
        stopSelf()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        val trusted = controllerInfo.isTrusted || controllerInfo.packageName == packageName
        return if (trusted) session else null
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (player?.isPlaying != true) stopSelf()
    }

    override fun onDestroy() {
        unregisterReceiver(dndReceiver)
        timer?.let(handler::removeCallbacks)
        session?.run {
            player.release()
            release()
        }
        session = null
        player = null
        instance = null
        PlaybackStatus.stopped()
        log("serviço encerrado e recursos liberados")
        super.onDestroy()
    }

    private fun log(message: String) = EventLog.add(this, message)

    private inner class Callback : MediaSession.Callback

    companion object {
        /** Same-process handle: lets "stop" be a no-op, without starting anything, when idle. */
        var instance: PlaybackService? = null
            private set

        const val EXTRA_NAME = "purrmode.name"
        const val EXTRA_VOLUME = "purrmode.volume"
        const val EXTRA_REPEAT = "purrmode.repeat"
        const val EXTRA_TIMER = "purrmode.timer"

        fun openApp(context: Context): PendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
