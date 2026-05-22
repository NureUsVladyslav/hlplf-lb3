package com.example.videohosting.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.data.model.VideoListItem
import com.example.videohosting.model.UserRole
import com.example.videohosting.ui.adapter.AdminVideoAdapter
import kotlinx.coroutines.launch

class AdminPanelActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private lateinit var adapter: AdminVideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_panel)

        adapter = AdminVideoAdapter { video ->
            confirmDeleteVideo(video)
        }

        findViewById<RecyclerView>(R.id.adminVideoRecyclerView).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.adminVideoRecyclerView).adapter = adapter

        findViewById<Button>(R.id.backButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        checkAccessAndLoadVideos()
    }

    private fun checkAccessAndLoadVideos() {
        val currentUserId = SessionManager.getCurrentUserId(this)
        if (currentUserId == 0L) {
            finish()
            return
        }

        lifecycleScope.launch {
            val user = dao.getUserById(currentUserId)
            val role = user?.role?.let { UserRole.valueOf(it) }

            if (user == null || role != UserRole.ADMIN) {
                Toast.makeText(
                    this@AdminPanelActivity,
                    "Доступ дозволено тільки адміністратору",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }

            findViewById<TextView>(R.id.adminUserTextView).text =
                "Адміністратор: ${user.username}"

            loadVideos()
        }
    }

    private suspend fun loadVideos() {
        val videos = dao.getVideoListItems()
        adapter.submitList(videos)
        findViewById<TextView>(R.id.emptyAdminTextView).visibility =
            if (videos.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmDeleteVideo(video: VideoListItem) {
        AlertDialog.Builder(this)
            .setTitle("Видалення відео")
            .setMessage("Видалити відео \"${video.title}\" разом із лайками та коментарями?")
            .setPositiveButton("Видалити") { _, _ ->
                deleteVideo(video.id)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun deleteVideo(videoId: Long) {
        lifecycleScope.launch {
            dao.deleteCommentsForVideo(videoId)
            dao.deleteLikesForVideo(videoId)
            dao.deleteVideoById(videoId)
            Toast.makeText(this@AdminPanelActivity, "Відео видалено", Toast.LENGTH_SHORT).show()
            loadVideos()
        }
    }
}