package com.example.videohosting.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.data.entity.UserEntity
import kotlinx.coroutines.launch

class ShareVideoActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private var videoId: Long = 0L
    private var currentUserId: Long = 0L
    private var usersForShare: List<UserEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_share_video)

        videoId = intent.getLongExtra(EXTRA_VIDEO_ID, 0L)
        currentUserId = SessionManager.getCurrentUserId(this)

        findViewById<Button>(R.id.backButton).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.sendShareButton).setOnClickListener {
            sendVideoToSelectedUser()
        }

        loadData()
    }

    private fun loadData() {
        if (videoId == 0L || currentUserId == 0L) {
            Toast.makeText(this, "Помилка відкриття поширення", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val video = dao.getVideoDetails(videoId)
            val sender = dao.getUserById(currentUserId)
            usersForShare = dao.getUsersExcept(currentUserId)

            if (video == null || sender == null) {
                Toast.makeText(this@ShareVideoActivity, "Дані не знайдено", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            findViewById<TextView>(R.id.shareVideoTitleTextView).text =
                "Відео: ${video.title}"

            findViewById<TextView>(R.id.senderTextView).text =
                "Відправник: ${sender.username}"

            val spinnerAdapter = ArrayAdapter(
                this@ShareVideoActivity,
                android.R.layout.simple_spinner_item,
                usersForShare.map { "${it.username} • ${it.role}" }
            )

            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            findViewById<Spinner>(R.id.usersSpinner).adapter = spinnerAdapter

            findViewById<Button>(R.id.sendShareButton).isEnabled = usersForShare.isNotEmpty()
        }
    }

    private fun sendVideoToSelectedUser() {
        val spinner = findViewById<Spinner>(R.id.usersSpinner)
        val selectedPosition = spinner.selectedItemPosition

        if (selectedPosition < 0 || selectedPosition >= usersForShare.size) {
            Toast.makeText(this, "Оберіть користувача", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val video = dao.getVideoDetails(videoId)
            val sender = dao.getUserById(currentUserId)
            val receiver = usersForShare[selectedPosition]

            if (video == null || sender == null) {
                Toast.makeText(
                    this@ShareVideoActivity,
                    "Неможливо надіслати відео",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            dao.insertNotification(
                NotificationEntity(
                    userId = receiver.id,
                    message = "${sender.username} поділився з вами відео: ${video.title}",
                    isRead = false,
                    createdAt = System.currentTimeMillis()
                )
            )

            Toast.makeText(
                this@ShareVideoActivity,
                "Відео надіслано користувачу ${receiver.username}",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    companion object {
        const val EXTRA_VIDEO_ID = "extra_video_id"
    }
}