package com.saddar.ui.player

import androidx.lifecycle.ViewModel
import com.saddar.data.model.Video
import com.saddar.data.repository.VideoRepository
import com.saddar.player.PlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * Owns video-metadata state and holds a reference to [PlayerManager].
 *
 * The Activity/Fragment never accesses [VideoRepository] directly — all
 * data flows through this ViewModel.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repository: VideoRepository,
    val playerManager: PlayerManager
) : ViewModel() {

    private val _currentVideo = MutableStateFlow<Video?>(null)
    val currentVideo: StateFlow<Video?> = _currentVideo.asStateFlow()

    /**
     * Looks up [videoId] in the repository, updates [currentVideo], and
     * tells [PlayerManager] to start playback.
     */
    fun loadVideo(videoId: String) {
        val video = repository.getVideoById(videoId) ?: return
        _currentVideo.value = video
        playerManager.prepare(video.videoUrl)
    }

    /**
     * Switches playback to [video] without a new Activity launch (e.g. from
     * the related-videos list).
     */
    fun switchToVideo(video: Video) {
        _currentVideo.value = video
        playerManager.prepare(video.videoUrl)
    }

    fun getRelatedVideos(): List<Video> =
        _currentVideo.value?.let { repository.getRelatedVideos(it.id) }
            ?: repository.getVideos()
}
