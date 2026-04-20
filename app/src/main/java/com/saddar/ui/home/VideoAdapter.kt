package com.saddar.ui.home

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.saddar.R
import com.saddar.data.model.Video
import com.saddar.databinding.ItemVideoBinding

class VideoAdapter(
    private val onVideoClick: (Video) -> Unit,
    private val onFavoriteClick: ((Video) -> Unit)? = null
) : ListAdapter<Video, VideoAdapter.VideoViewHolder>(VideoDiffCallback()) {

    var favoriteIds: Set<String> = emptySet()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VideoViewHolder(
        private val binding: ItemVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(video: Video) {
            val isFav = favoriteIds.contains(video.id)
            binding.apply {
                tvVideoTitle.text = video.title
                tvVideoGenre.text = video.genre
                tvVideoViews.text = video.views
                tvDuration.text = video.duration
                tvQualityBadge.text = video.quality

                ivThumbnail.load(video.thumbnailUrl) {
                    crossfade(true)
                    placeholder(ColorDrawable(Color.parseColor("#1C1C2E")))
                    error(ColorDrawable(Color.parseColor("#1C1C2E")))
                }

                if (onFavoriteClick != null) {
                    btnFavorite.visibility = View.VISIBLE
                    btnFavorite.setImageResource(
                        if (isFav) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
                    )
                    btnFavorite.setOnClickListener { onFavoriteClick.invoke(video) }
                } else {
                    btnFavorite.visibility = View.GONE
                }

                root.setOnClickListener { onVideoClick(video) }
            }
        }
    }

    class VideoDiffCallback : DiffUtil.ItemCallback<Video>() {
        override fun areItemsTheSame(oldItem: Video, newItem: Video) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Video, newItem: Video) = oldItem == newItem
    }
}
