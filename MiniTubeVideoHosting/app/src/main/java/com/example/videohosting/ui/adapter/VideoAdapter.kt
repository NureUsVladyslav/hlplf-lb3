package com.example.videohosting.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.model.VideoListItem
import com.example.videohosting.util.DateFormatter

class VideoAdapter(
    private val onOpenVideo: (Long) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    private val items = mutableListOf<VideoListItem>()

    fun submitList(newItems: List<VideoListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        private val metaTextView: TextView = itemView.findViewById(R.id.metaTextView)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val statsTextView: TextView = itemView.findViewById(R.id.statsTextView)
        private val openButton: Button = itemView.findViewById(R.id.openButton)

        fun bind(item: VideoListItem) {
            titleTextView.text = item.title
            metaTextView.text = "Канал: ${item.channelTitle} • Автор: ${item.authorName} • ${DateFormatter.format(item.createdAt)}"
            descriptionTextView.text = item.description
            statsTextView.text = "❤️ ${item.likesCount}    💬 ${item.commentsCount}"
            openButton.setOnClickListener { onOpenVideo(item.id) }
            itemView.setOnClickListener { onOpenVideo(item.id) }
        }
    }
}
