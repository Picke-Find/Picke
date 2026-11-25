@file:OptIn(ExperimentalWasmJsInterop::class)

package com.picke.presentation.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.js.Promise

private const val ATTRIBUTE_SRC = "src"

private object AudioEvent {
    const val LOADED_METADATA = "loadedmetadata"
    const val PLAY = "play"
    const val PAUSE = "pause"
    const val ENDED = "ended"
    const val ERROR = "error"
}

private external class Audio : JsAny {
    var src: String
    var currentTime: Double
    var playbackRate: Double
    var defaultPlaybackRate: Double
    val duration: Double

    fun load()
    fun play(): Promise<JsAny?>
    fun pause()
    fun removeAttribute(name: String)
    fun addEventListener(type: String, listener: (JsAny) -> Unit)
}

class BrowserAudioPlayer : AudioPlayer {

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _hasPlaybackError = MutableStateFlow(false)
    override val hasPlaybackError: StateFlow<Boolean> = _hasPlaybackError.asStateFlow()

    private val audio = Audio()
    private var pendingSeekMs: Long? = null
    private var isReleased = false

    override val currentPosition: Long
        get() = pendingSeekMs ?: (audio.currentTime * MS_PER_SECOND).toLong()

    override val duration: Long
        get() {
            val seconds = audio.duration
            return if (seconds.isNaN() || seconds.isInfinite()) 0L else (seconds * MS_PER_SECOND).toLong()
        }

    override var onPlaybackEnded: (() -> Unit)? = null

    init {
        audio.addEventListener(AudioEvent.LOADED_METADATA) { applyPendingSeek() }
        audio.addEventListener(AudioEvent.PLAY) {
            _isPlaying.value = true
            _hasPlaybackError.value = false
        }
        audio.addEventListener(AudioEvent.PAUSE) { _isPlaying.value = false }
        audio.addEventListener(AudioEvent.ENDED) {
            _isPlaying.value = false
            onPlaybackEnded?.invoke()
        }
        audio.addEventListener(AudioEvent.ERROR) {
            if (!isReleased) {
                _isPlaying.value = false
                _hasPlaybackError.value = true
            }
        }
    }

    override fun loadAudio(url: String, seekToMs: Long) {
        pendingSeekMs = if (seekToMs > 0) seekToMs else null
        audio.src = url
        audio.load()
    }

    override fun play() {
        audio.play().catch { null }
    }

    override fun pause() {
        audio.pause()
    }

    override fun seekTo(positionMs: Long) {
        pendingSeekMs = null
        audio.currentTime = positionMs / MS_PER_SECOND
    }

    override fun setPlaybackSpeed(speed: Float) {
        audio.defaultPlaybackRate = speed.toDouble()
        audio.playbackRate = speed.toDouble()
    }

    override fun release() {
        isReleased = true
        onPlaybackEnded = null
        audio.pause()
        audio.removeAttribute(ATTRIBUTE_SRC)
        audio.load()
    }

    private fun applyPendingSeek() {
        val seekMs = pendingSeekMs ?: return
        pendingSeekMs = null
        audio.currentTime = seekMs / MS_PER_SECOND
    }
}

@Composable
actual fun rememberAudioPlayerFactory(): () -> AudioPlayer = remember { { BrowserAudioPlayer() } }