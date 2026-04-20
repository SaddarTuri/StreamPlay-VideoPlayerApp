package com.saddar.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private var _player: ExoPlayer? = null

    val player: ExoPlayer
        get() = _player ?: createPlayer().also { _player = it }

    val isPlaying: Boolean
        get() = _player?.isPlaying == true

    val currentPosition: Long
        get() = _player?.currentPosition ?: 0L

    val duration: Long
        get() = _player?.duration ?: 0L

    fun prepare(url: String, startPosition: Long = 0L) {
        player.apply {
            setMediaItem(MediaItem.fromUri(url))
            seekTo(startPosition)
            playWhenReady = true
            prepare()
        }
    }

    fun play() { _player?.play() }

    fun pause() { _player?.pause() }

    fun resume() { _player?.play() }

    fun stop() { _player?.stop() }

    fun seekTo(positionMs: Long) { _player?.seekTo(positionMs) }

    fun seekForward(byMs: Long = 10_000L) {
        _player?.run { seekTo((currentPosition + byMs).coerceAtMost(duration)) }
    }

    fun seekBackward(byMs: Long = 10_000L) {
        _player?.run { seekTo((currentPosition - byMs).coerceAtLeast(0L)) }
    }

    fun addListener(listener: Player.Listener) { _player?.addListener(listener) }

    fun removeListener(listener: Player.Listener) { _player?.removeListener(listener) }

    /**
     * Registers lifecycle callbacks on [lifecycle]:
     * - onPause  → pause, remember whether we were playing
     * - onResume → resume only if playback was active before the pause
     * - onDestroy → release (called only on genuine finish, not on rotation, because
     *   the Activity declares configChanges in the Manifest)
     */
    fun attachToLifecycle(lifecycle: Lifecycle) {
        lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                private var wasPlaying = false

                override fun onPause(owner: LifecycleOwner) {
                    wasPlaying = isPlaying
                    pause()
                }

                override fun onResume(owner: LifecycleOwner) {
                    if (wasPlaying) resume()
                }

                override fun onDestroy(owner: LifecycleOwner) = release()
            },
        )
    }

    fun release() {
        _player?.release()
        _player = null
    }

    @OptIn(UnstableApi::class)
    private fun createPlayer(): ExoPlayer {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(30_000)
            .setReadTimeoutMs(30_000)
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(
                mapOf(
                    "User-Agent" to "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 " +
                            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36",
                ),
            )
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(context).setDataSourceFactory(dataSourceFactory),
            )
            .build()
    }
}
