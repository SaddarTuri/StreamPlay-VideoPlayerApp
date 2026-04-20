package com.saddar.ui.favorites

import androidx.lifecycle.ViewModel
import com.saddar.data.model.Video
import com.saddar.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: VideoRepository
) : ViewModel() {

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun toggleFavorite(videoId: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(videoId)) current.remove(videoId) else current.add(videoId)
        _favoriteIds.value = current
    }

    fun isFavorite(videoId: String): Boolean = _favoriteIds.value.contains(videoId)

    fun getFavoriteVideos(): List<Video> =
        repository.getVideos().filter { _favoriteIds.value.contains(it.id) }
}
