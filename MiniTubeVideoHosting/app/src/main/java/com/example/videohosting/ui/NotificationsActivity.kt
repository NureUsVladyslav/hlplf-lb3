package com.example.videohosting.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.ui.adapter.NotificationAdapter
import kotlinx.coroutines.launch

class NotificationsActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private var currentUserId: Long = 0L
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        currentUserId = SessionManager.getCurrentUserId(this)
        adapter = NotificationAdapter { notificationId -> markRead(notificationId) }

        findViewById<RecyclerView>(R.id.notificationRecyclerView).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.notificationRecyclerView).adapter = adapter
        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        lifecycleScope.launch {
            val notifications = dao.getNotifications(currentUserId)
            adapter.submitList(notifications)
            findViewById<TextView>(R.id.emptyTextView).visibility = if (notifications.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun markRead(notificationId: Long) {
        lifecycleScope.launch {
            dao.markNotificationRead(notificationId)
            loadNotifications()
        }
    }
}
