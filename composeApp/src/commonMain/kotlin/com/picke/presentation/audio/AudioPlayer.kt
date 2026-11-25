package com.picke.presentation.audio

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

internal const val MS_PER_SECOND = 1000.0

interface AudioPlayer {

    val isPlaying: StateFlow<Boolean>
    val hasPlaybackError: StateFlow<Boolean>
    val currentPosition: Long
    val duration: Long
    var onPlaybackEnded: (() -> Unit)?

    fun loadAudio(url: String, seekToMs: Long = 0)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun setPlaybackSpeed(speed: Float)
    fun release()
}

@Composable
expect fun rememberAudioPlayerFactory(): () -> AudioPlayer