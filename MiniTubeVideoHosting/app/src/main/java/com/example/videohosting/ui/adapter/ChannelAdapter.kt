package com.example.videohosting.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.model.ChannelListItem

class ChannelAdapter(
    private val onToggleSubscription: (ChannelListItem) -> Unit
) : RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder>() {

    private val items = mutableListOf<ChannelListItem>()

    fun submitList(newItems: List<ChannelListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ChannelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val statsTextView: TextView = itemView.findViewById(R.id.statsTextView)
        private val subscribeButton: Button = itemView.findViewById(R.id.subscribeButton)

        fun bind(item: ChannelListItem) {
            titleTextView.text = item.title
            descriptionTextView.text = "${item.description}\nВласник: ${item.ownerName}"
            statsTextView.text = "Відео: ${item.videosCount} • Підписників: ${item.subscribersCount}"
            subscribeButton.text = if (item.isSubscribed) "Відписатися" else "Підписатися"
            subscribeButton.setOnClickListener { onToggleSubscription(item) }
        }
    }
}
