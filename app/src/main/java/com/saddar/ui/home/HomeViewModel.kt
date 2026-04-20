package com.saddar.ui.home

import androidx.lifecycle.ViewModel
import com.saddar.data.model.Video
import com.saddar.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: VideoRepository
) : ViewModel() {

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos.asStateFlow()

    private val _featuredVideo = MutableStateFlow<Video?>(null)
    val featuredVideo: StateFlow<Video?> = _featuredVideo.asStateFlow()

    init {
        loadVideos()
    }

    private fun loadVideos() {
        val all = repository.getVideos()
        _featuredVideo.value = repository.getFeaturedVideo()
        _videos.value = all.drop(1)
    }
}
