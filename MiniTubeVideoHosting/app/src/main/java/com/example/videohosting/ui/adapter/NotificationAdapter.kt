package com.example.videohosting.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.util.DateFormatter

class NotificationAdapter(
    private val onMarkRead: (Long) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    private val items = mutableListOf<NotificationEntity>()

    fun submitList(newItems: List<NotificationEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageTextView: TextView = itemView.findViewById(R.id.messageTextView)
        private val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        private val markReadButton: Button = itemView.findViewById(R.id.markReadButton)

        fun bind(item: NotificationEntity) {
            val prefix = if (item.isRead) "✅" else "🔔"
            messageTextView.text = "$prefix ${item.message}"
            dateTextView.text = DateFormatter.format(item.createdAt)
            markReadButton.visibility = if (item.isRead) View.GONE else View.VISIBLE
            markReadButton.setOnClickListener { onMarkRead(item.id) }
        }
    }
}
