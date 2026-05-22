package com.example.videohosting.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.data.entity.ChannelEntity
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.data.entity.VideoEntity
import com.example.videohosting.model.UserRole
import kotlinx.coroutines.launch

class UploadVideoActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private var currentUserId: Long = 0L
    private var selectedVideoUri: Uri? = null
    private var channels: List<ChannelEntity> = emptyList()

    private val openVideoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some file providers do not give persistable permission. The selected URI still works during the current session.
            }
            selectedVideoUri = uri
            findViewById<TextView>(R.id.selectedVideoTextView).text = "Обрано файл: $uri"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_video)

        currentUserId = SessionManager.getCurrentUserId(this)

        findViewById<Button>(R.id.chooseVideoButton).setOnClickListener {
            openVideoPicker.launch(arrayOf("video/*"))
        }

        findViewById<Button>(R.id.saveVideoButton).setOnClickListener {
            saveVideo()
        }

        findViewById<Button>(R.id.backButton).setOnClickListener {
            finish()
        }

        loadUserAndChannels()
    }

    private fun loadUserAndChannels() {
        lifecycleScope.launch {
            val user = dao.getUserById(currentUserId)
            if (user == null) {
                finish()
                return@launch
            }

            val role = UserRole.valueOf(user.role)
            if (!role.canUploadVideo()) {
                Toast.makeText(this@UploadVideoActivity, "У вас немає прав для додавання відео", Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }

            channels = dao.getChannelsForUpload(currentUserId, if (role == UserRole.ADMIN) 1 else 0)
            if (channels.isEmpty()) {
                Toast.makeText(this@UploadVideoActivity, "Немає доступних каналів", Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }

            val titles = channels.map { it.title }
            val adapter = ArrayAdapter(this@UploadVideoActivity, android.R.layout.simple_spinner_item, titles)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            findViewById<Spinner>(R.id.channelSpinner).adapter = adapter
        }
    }

    private fun saveVideo() {
        val title = findViewById<EditText>(R.id.videoTitleEditText).text.toString().trim()
        val description = findViewById<EditText>(R.id.videoDescriptionEditText).text.toString().trim()
        val selectedChannelPosition = findViewById<Spinner>(R.id.channelSpinner).selectedItemPosition

        if (title.isBlank()) {
            Toast.makeText(this, "Введіть назву відео", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.isBlank()) {
            Toast.makeText(this, "Введіть опис відео", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedChannelPosition !in channels.indices) {
            Toast.makeText(this, "Оберіть канал", Toast.LENGTH_SHORT).show()
            return
        }

        val channel = channels[selectedChannelPosition]
        val videoUri = selectedVideoUri?.toString() ?: "android.resource://${packageName}/${R.raw.sample_video}"
        val now = System.currentTimeMillis()

        lifecycleScope.launch {
            val videoId = dao.insertVideo(
                VideoEntity(
                    title = title,
                    description = description,
                    videoUri = videoUri,
                    channelId = channel.id,
                    authorUserId = currentUserId,
                    createdAt = now
                )
            )

            val subscriberIds = dao.getSubscriberIdsForChannel(channel.id, excludeUserId = currentUserId)
            subscriberIds.forEach { subscriberId ->
                dao.insertNotification(
                    NotificationEntity(
                        userId = subscriberId,
                        message = "На каналі ${channel.title} з'явилося нове відео: $title",
                        isRead = false,
                        createdAt = now
                    )
                )
            }

            Toast.makeText(this@UploadVideoActivity, "Відео додано. ID: $videoId", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
