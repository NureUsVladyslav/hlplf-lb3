package com.example.videohosting.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.model.CommentListItem
import com.example.videohosting.model.UserRole
import com.example.videohosting.util.DateFormatter

class CommentAdapter(
    private val currentUserId: Long,
    private val currentRole: UserRole,
    private val onDeleteComment: (Long) -> Unit
) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    private val items = mutableListOf<CommentListItem>()

    fun submitList(newItems: List<CommentListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val authorTextView: TextView = itemView.findViewById(R.id.authorTextView)
        private val commentTextView: TextView = itemView.findViewById(R.id.commentTextView)
        private val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        private val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        fun bind(item: CommentListItem) {
            authorTextView.text = item.username
            commentTextView.text = item.text
            dateTextView.text = DateFormatter.format(item.createdAt)
            val canDelete = currentRole.canModerate() || item.userId == currentUserId
            deleteButton.visibility = if (canDelete) View.VISIBLE else View.GONE
            deleteButton.setOnClickListener { onDeleteComment(item.id) }
        }
    }
}
