package com.picke.presentation.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemFailedToPlayToEndTimeNotification
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.playImmediatelyAtRate
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.darwin.NSObjectProtocol

private const val SEEK_TIMESCALE = 1000

@OptIn(ExperimentalForeignApi::class)
class AvAudioPlayer : AudioPlayer {

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _hasPlaybackError = MutableStateFlow(false)
    override val hasPlaybackError: StateFlow<Boolean> = _hasPlaybackError.asStateFlow()

    private val player = AVPlayer()
    private var playbackSpeed = 1.0f
    private var endObserver: NSObjectProtocol? = null
    private var failObserver: NSObjectProtocol? = null

    override val currentPosition: Long
        get() = secondsToMs(CMTimeGetSeconds(player.currentTime()))

    override val duration: Long
        get() {
            val item = player.currentItem ?: return 0L
            return secondsToMs(CMTimeGetSeconds(item.duration))
        }

    override var onPlaybackEnded: (() -> Unit)? = null

    init {
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
    }

    override fun loadAudio(url: String, seekToMs: Long) {
        removeObservers()
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl == null) {
            _hasPlaybackError.value = true
            return
        }

        val item = AVPlayerItem(uRL = nsUrl)
        endObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = item,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            _isPlaying.value = false
            onPlaybackEnded?.invoke()
        }
        failObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemFailedToPlayToEndTimeNotification,
            `object` = item,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            _isPlaying.value = false
            _hasPlaybackError.value = true
        }
        player.replaceCurrentItemWithPlayerItem(item)
        if (seekToMs > 0) seekTo(seekToMs)
    }

    override fun play() {
        if (player.currentItem == null) return
        player.playImmediatelyAtRate(playbackSpeed)
        _isPlaying.value = true
        _hasPlaybackError.value = false
    }

    override fun pause() {
        player.pause()
        _isPlaying.value = false
    }

    override fun seekTo(positionMs: Long) {
        val zero = CMTimeMake(value = 0, timescale = 1)
        player.seekToTime(
            time = CMTimeMakeWithSeconds(
                positionMs / MS_PER_SECOND,
                preferredTimescale = SEEK_TIMESCALE
            ),
            toleranceBefore = zero,
            toleranceAfter = zero
        )
    }

    override fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed
        if (_isPlaying.value) player.rate = speed
    }

    override fun release() {
        onPlaybackEnded = null
        player.pause()
        _isPlaying.value = false
        removeObservers()
        player.replaceCurrentItemWithPlayerItem(null)
    }

    private fun removeObservers() {
        endObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        failObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        endObserver = null
        failObserver = null
    }

    private fun secondsToMs(seconds: Double): Long =
        if (seconds.isNaN() || seconds.isInfinite()) 0L else (seconds * MS_PER_SECOND).toLong()
}

@Composable
actual fun rememberAudioPlayerFactory(): () -> AudioPlayer = remember { { AvAudioPlayer() } }