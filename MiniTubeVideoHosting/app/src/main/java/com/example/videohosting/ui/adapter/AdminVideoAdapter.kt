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

class AdminVideoAdapter(
    private val onDeleteClick: (VideoListItem) -> Unit
) : RecyclerView.Adapter<AdminVideoAdapter.AdminVideoViewHolder>() {

    private val items = mutableListOf<VideoListItem>()

    fun submitList(newItems: List<VideoListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminVideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_video, parent, false)
        return AdminVideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminVideoViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class AdminVideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.adminVideoTitleTextView)
        private val metaTextView: TextView = itemView.findViewById(R.id.adminVideoMetaTextView)
        private val statsTextView: TextView = itemView.findViewById(R.id.adminVideoStatsTextView)
        private val deleteButton: Button = itemView.findViewById(R.id.deleteVideoButton)

        fun bind(video: VideoListItem) {
            titleTextView.text = video.title
            metaTextView.text = "Канал: ${video.channelTitle} • Автор: ${video.authorName} • ${DateFormatter.format(video.createdAt)}"
            statsTextView.text = "Лайки: ${video.likesCount} • Коментарі: ${video.commentsCount}"
            deleteButton.setOnClickListener {
                onDeleteClick(video)
            }
        }
    }
}