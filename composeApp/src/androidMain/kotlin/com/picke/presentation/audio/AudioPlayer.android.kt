package com.picke.presentation.audio

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class Media3AudioPlayer(private val context: Context) : AudioPlayer {

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _hasPlaybackError = MutableStateFlow(false)
    override val hasPlaybackError: StateFlow<Boolean> = _hasPlaybackError.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            _isPlaying.value = player.playWhenReady &&
                    player.playbackState != Player.STATE_IDLE &&
                    player.playbackState != Player.STATE_ENDED &&
                    player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE
            if (_isPlaying.value) _hasPlaybackError.value = false
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                onPlaybackEnded?.invoke()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _hasPlaybackError.value = true
        }
    }

    private val player: ExoPlayer = createPlayer()

    override val currentPosition: Long
        get() = player.currentPosition

    override val duration: Long
        get() = if (player.duration < 0) 0L else player.duration

    override var onPlaybackEnded: (() -> Unit)? = null

    override fun loadAudio(url: String, seekToMs: Long) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        if (seekToMs > 0) player.seekTo(seekToMs)
    }

    override fun play() {
        if (player.playbackState == Player.STATE_IDLE) player.prepare()
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    override fun setPlaybackSpeed(speed: Float) {
        player.setPlaybackSpeed(speed)
    }

    override fun release() {
        onPlaybackEnded = null
        player.removeListener(playerListener)
        player.release()
    }

    private fun createPlayer(): ExoPlayer {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        return ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply { addListener(playerListener) }
    }
}

@Composable
actual fun rememberAudioPlayerFactory(): () -> AudioPlayer {
    val context = LocalContext.current.applicationContext

    return remember(context) { { Media3AudioPlayer(context) } }
}