package com.saddar.ui.player

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.Player
import com.saddar.R
import com.saddar.databinding.ActivityPlayerBinding
import com.saddar.ui.home.VideoAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PlayerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_VIDEO_ID = "extra_video_id"
    }

    private lateinit var binding: ActivityPlayerBinding
    private val viewModel: PlayerViewModel by viewModels()
    private lateinit var relatedAdapter: VideoAdapter
    private var isFullscreen = false

    private var playPauseBtn: ImageButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.playerManager.attachToLifecycle(lifecycle)
        binding.playerView.player = viewModel.playerManager.player

        val videoId = intent.getStringExtra(EXTRA_VIDEO_ID) ?: run { finish(); return }
        viewModel.loadVideo(videoId)

        attachPlayerListeners()
        setupButtons()
        setupRelatedVideos()
        observeViewModel()
        wireControllerButtons()
    }

    private fun attachPlayerListeners() {
        viewModel.playerManager.addListener(object : Player.Listener {

            override fun onPlaybackStateChanged(state: Int) {
                binding.progressBar.visibility =
                    if (state == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playPauseBtn?.setImageResource(
                    if (isPlaying) R.drawable.ic_exo_icon_pause else R.drawable.ic_play_arrow
                )
            }
        })
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRelatedVideos() {
        relatedAdapter = VideoAdapter(
            onVideoClick = { video ->
                viewModel.switchToVideo(video)
                binding.scrollContent.scrollTo(0, 0)
            }
        )
        binding.rvRelated.adapter = relatedAdapter
        binding.rvRelated.isNestedScrollingEnabled = false
    }

    private fun wireControllerButtons() {
        binding.playerView.post {
            playPauseBtn = binding.playerView.findViewById(R.id.btn_play_pause)
            playPauseBtn?.setOnClickListener {
                if (viewModel.playerManager.isPlaying) {
                    viewModel.playerManager.pause()
                } else {
                    viewModel.playerManager.resume()
                }
            }

            binding.playerView.findViewById<ImageButton>(R.id.btn_fullscreen_toggle)
                ?.setOnClickListener { toggleFullscreen() }

            binding.playerView.findViewById<ImageButton>(R.id.exo_rew)
                ?.setOnClickListener { viewModel.playerManager.seekBackward() }

            binding.playerView.findViewById<ImageButton>(R.id.exo_ffwd)
                ?.setOnClickListener { viewModel.playerManager.seekForward() }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.currentVideo.collectLatest { video ->
                video ?: return@collectLatest
                binding.tvVideoTitle.text = video.title
                binding.tvVideoDescription.text = video.description
                binding.tvVideoMeta.text = "${video.genre}  •  ${video.views}"
                binding.tvQuality.text = video.quality
                binding.playerView.findViewById<TextView>(R.id.tvPlayerTitle)?.text = video.title
                relatedAdapter.submitList(viewModel.getRelatedVideos())
            }
        }
    }

    private fun toggleFullscreen() {
        isFullscreen = !isFullscreen
        if (isFullscreen) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            hideSystemBars()
            binding.scrollContent.visibility = View.GONE
            binding.btnBack.visibility = View.GONE
            applyFullscreenConstraints()
        } else {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            showSystemBars()
            binding.scrollContent.visibility = View.VISIBLE
            binding.btnBack.visibility = View.VISIBLE
            applyPortraitConstraints()
        }
        binding.playerView.findViewById<ImageButton>(R.id.btn_fullscreen_toggle)
            ?.setImageResource(
                if (isFullscreen) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen
            )
    }

    private fun applyFullscreenConstraints() {
        ConstraintSet().apply {
            clone(binding.rootLayout)
            connect(R.id.playerContainer, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
            setDimensionRatio(R.id.playerContainer, null)
            applyTo(binding.rootLayout)
        }
    }

    private fun applyPortraitConstraints() {
        ConstraintSet().apply {
            clone(binding.rootLayout)
            clear(R.id.playerContainer, ConstraintSet.BOTTOM)
            setDimensionRatio(R.id.playerContainer, "H,16:9")
            applyTo(binding.rootLayout)
        }
    }

    private fun hideSystemBars() {
        val c = WindowInsetsControllerCompat(window, window.decorView)
        c.hide(WindowInsetsCompat.Type.systemBars())
        c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
    }
}
