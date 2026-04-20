package com.saddar.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.saddar.data.model.Video
import com.saddar.databinding.FragmentFavoritesBinding
import com.saddar.ui.home.VideoAdapter
import com.saddar.ui.player.PlayerActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val favViewModel: FavoritesViewModel by activityViewModels()
    private lateinit var adapter: VideoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeFavorites()
    }

    private fun setupRecyclerView() {
        adapter = VideoAdapter(
            onVideoClick = { video -> navigateToPlayer(video) },
            onFavoriteClick = { video -> favViewModel.toggleFavorite(video.id) }
        )
        binding.rvFavorites.adapter = adapter
    }

    private fun observeFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            favViewModel.favoriteIds.collectLatest { ids ->
                val videos = favViewModel.getFavoriteVideos()
                adapter.submitList(videos)
                adapter.favoriteIds = ids
                binding.layoutEmpty.visibility = if (videos.isEmpty()) View.VISIBLE else View.GONE
                binding.rvFavorites.visibility = if (videos.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    private fun navigateToPlayer(video: Video) {
        startActivity(Intent(requireActivity(), PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_VIDEO_ID, video.id)
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
