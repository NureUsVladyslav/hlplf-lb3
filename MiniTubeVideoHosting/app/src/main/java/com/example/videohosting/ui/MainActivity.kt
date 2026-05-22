package com.example.videohosting.ui

import android.content.Intent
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
import com.example.videohosting.model.UserRole
import com.example.videohosting.ui.adapter.VideoAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private lateinit var adapter: VideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adapter = VideoAdapter { videoId ->
            val intent = Intent(this, VideoDetailsActivity::class.java)
            intent.putExtra(VideoDetailsActivity.EXTRA_VIDEO_ID, videoId)
            startActivity(intent)
        }

        findViewById<RecyclerView>(R.id.videoRecyclerView).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.videoRecyclerView).adapter = adapter

        findViewById<Button>(R.id.uploadButton).setOnClickListener {
            startActivity(Intent(this, UploadVideoActivity::class.java))
        }

        findViewById<Button>(R.id.channelsButton).setOnClickListener {
            startActivity(Intent(this, ChannelsActivity::class.java))
        }

        findViewById<Button>(R.id.notificationsButton).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        findViewById<Button>(R.id.adminPanelButton).setOnClickListener {
            startActivity(Intent(this, AdminPanelActivity::class.java))
        }

        findViewById<Button>(R.id.logoutButton).setOnClickListener {
            SessionManager.clear(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val userId = SessionManager.getCurrentUserId(this)
        if (userId == 0L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        lifecycleScope.launch {
            val user = dao.getUserById(userId)
            if (user == null) {
                SessionManager.clear(this@MainActivity)
                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                finish()
                return@launch
            }

            val role = UserRole.valueOf(user.role)
            findViewById<TextView>(R.id.userInfoTextView).text =
                "Поточний користувач: ${user.username} • роль: ${role.name}"

            findViewById<Button>(R.id.uploadButton).apply {
                isEnabled = role.canUploadVideo()
                alpha = if (role.canUploadVideo()) 1.0f else 0.55f
                text = if (role.canUploadVideo()) "Додати відео" else "Додавання недоступне"
            }

            findViewById<Button>(R.id.adminPanelButton).visibility =
                if (role == UserRole.ADMIN) View.VISIBLE else View.GONE

            val videos = dao.getVideoListItems()
            adapter.submitList(videos)
            findViewById<TextView>(R.id.emptyTextView).visibility =
                if (videos.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}