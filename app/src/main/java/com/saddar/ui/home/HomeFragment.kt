package com.saddar.ui.home

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import com.saddar.data.model.Video
import com.saddar.databinding.FragmentHomeBinding
import com.saddar.ui.favorites.FavoritesViewModel
import com.saddar.ui.player.PlayerActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels()
    private val favViewModel: FavoritesViewModel by activityViewModels()
    private lateinit var adapter: VideoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFeaturedAspectRatio()
        observeViewModels()
    }

    private fun setupFeaturedAspectRatio() {
        binding.ivFeaturedThumbnail.post {
            val w = binding.ivFeaturedThumbnail.width
            if (w > 0) {
                binding.ivFeaturedThumbnail.layoutParams =
                    binding.ivFeaturedThumbnail.layoutParams.also { it.height = (w * 9f / 16f).toInt() }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = VideoAdapter(
            onVideoClick = { video -> navigateToPlayer(video) },
            onFavoriteClick = { video -> favViewModel.toggleFavorite(video.id) }
        )
        binding.rvVideos.adapter = adapter
        binding.rvVideos.isNestedScrollingEnabled = false
    }

    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.featuredVideo.collectLatest { video ->
                video?.let { bindFeatured(it) }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.videos.collectLatest { videos ->
                adapter.submitList(videos)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            favViewModel.favoriteIds.collectLatest { ids ->
                adapter.favoriteIds = ids
            }
        }
    }

    private fun bindFeatured(video: Video) {
        binding.ivFeaturedThumbnail.load(video.thumbnailUrl) {
            crossfade(true)
            placeholder(ColorDrawable(Color.parseColor("#1C1C2E")))
        }
        binding.tvFeaturedTitle.text = video.title
        binding.tvFeaturedGenre.text = video.genre
        binding.btnPlayFeatured.setOnClickListener { navigateToPlayer(video) }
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
