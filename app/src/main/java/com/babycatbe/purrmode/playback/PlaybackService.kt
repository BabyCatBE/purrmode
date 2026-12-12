package com.babycatbe.purrmode.playback

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.babycatbe.purrmode.data.EventLog
import com.babycatbe.purrmode.data.TestSound
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/** The only player of the app. It exists only while something is playing. */
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null
    private val dndRule = DndStopRule()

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
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(attributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                log("player: ${if (isPlaying) "tocando" else "parado/pausado"}")
            }

            override fun onPlaybackSuppressionReasonChanged(reason: Int) {
                if (reason != Player.PLAYBACK_SUPPRESSION_REASON_NONE) log("player: suprimido pelo sistema ($reason)")
            }

            override fun onPlayerError(error: PlaybackException) {
                log("ERRO no player: ${error.errorCodeName}")
                stopNow("erro")
            }
        })
        session = MediaSession.Builder(this, player).setCallback(Callback()).build()
        registerReceiver(dndReceiver, IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED))
        checkDnd()
        log("serviço criado")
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
        session?.player?.run {
            stop()
            clearMediaItems()
        }
        stopSelf()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        val trusted = controllerInfo.isTrusted || controllerInfo.packageName == packageName
        return if (trusted) session else null
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (session?.player?.isPlaying != true) stopSelf()
    }

    override fun onDestroy() {
        unregisterReceiver(dndReceiver)
        session?.run {
            player.release()
            release()
        }
        session = null
        instance = null
        log("serviço encerrado e recursos liberados")
        super.onDestroy()
    }

    private fun log(message: String) = EventLog.add(this, message)

    private inner class Callback : MediaSession.Callback {
        /** Controllers send only an id; the audio location is always resolved here. */
        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
        ): ListenableFuture<MutableList<MediaItem>> = Futures.immediateFuture(
            mediaItems.map { item ->
                MediaItem.Builder()
                    .setMediaId(item.mediaId)
                    .setUri(TestSound.current(this@PlaybackService))
                    .setMediaMetadata(MediaMetadata.Builder().setTitle("PurrMode").build())
                    .build()
            }.toMutableList(),
        )
    }

    companion object {
        /** Same-process handle: lets "stop" be a no-op, without starting anything, when idle. */
        var instance: PlaybackService? = null
            private set
    }
}
