package com.saddar.ui.categories

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.saddar.data.model.Video
import com.saddar.databinding.FragmentCategoriesBinding
import com.saddar.ui.favorites.FavoritesViewModel
import com.saddar.ui.home.VideoAdapter
import com.saddar.ui.player.PlayerActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoriesViewModel by viewModels()
    private val favViewModel: FavoritesViewModel by activityViewModels()
    private lateinit var adapter: VideoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupGenreChips()
        observeViewModels()
    }

    private fun setupRecyclerView() {
        adapter = VideoAdapter(
            onVideoClick = { video -> navigateToPlayer(video) },
            onFavoriteClick = { video -> favViewModel.toggleFavorite(video.id) }
        )
        binding.rvCategoryVideos.adapter = adapter
    }

    private fun setupGenreChips() {
        viewModel.allGenres.forEach { genre ->
            val chip = Chip(requireContext()).apply {
                text = genre
                isCheckable = true
                isChecked = genre == viewModel.selectedGenre.value
                setOnClickListener { viewModel.selectGenre(genre) }
            }
            binding.chipGroup.addView(chip)
        }
    }

    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.filteredVideos.collectLatest { videos ->
                adapter.submitList(videos)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedGenre.collectLatest { selected ->
                for (i in 0 until binding.chipGroup.childCount) {
                    val chip = binding.chipGroup.getChildAt(i) as? Chip ?: continue
                    chip.isChecked = chip.text == selected
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            favViewModel.favoriteIds.collectLatest { ids ->
                adapter.favoriteIds = ids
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
