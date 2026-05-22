package com.example.videohosting.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.data.entity.CommentEntity
import com.example.videohosting.data.entity.LikeEntity
import com.example.videohosting.data.model.VideoListItem
import com.example.videohosting.model.UserRole
import com.example.videohosting.ui.adapter.CommentAdapter
import com.example.videohosting.util.DateFormatter
import kotlinx.coroutines.launch

class VideoDetailsActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private var player: ExoPlayer? = null
    private var currentVideoUri: String? = null
    private var videoId: Long = 0L
    private var currentUserId: Long = 0L
    private var currentRole: UserRole = UserRole.VIEWER
    private lateinit var commentAdapter: CommentAdapter
    private var currentVideo: VideoListItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_details)

        val backButton: Button? = findViewById(R.id.backButton)
        backButton?.setOnClickListener { finish() }

        videoId = intent.getLongExtra(EXTRA_VIDEO_ID, 0L)
        currentUserId = SessionManager.getCurrentUserId(this)

        commentAdapter = CommentAdapter(currentUserId, currentRole) { commentId ->
            deleteComment(commentId)
        }

        findViewById<RecyclerView>(R.id.commentRecyclerView).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.commentRecyclerView).adapter = commentAdapter

        findViewById<Button>(R.id.likeButton).setOnClickListener { toggleLike() }
        findViewById<Button>(R.id.shareButton).setOnClickListener { openShareScreen() }
        findViewById<Button>(R.id.sendCommentButton).setOnClickListener { addComment() }
    }

    override fun onStart() {
        super.onStart()
        loadVideo()
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
    }

    private fun loadVideo() {
        if (videoId == 0L || currentUserId == 0L) {
            Toast.makeText(this, "Помилка відкриття відео", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val user = dao.getUserById(currentUserId)
            if (user == null) {
                finish()
                return@launch
            }

            currentRole = UserRole.valueOf(user.role)
            commentAdapter = CommentAdapter(currentUserId, currentRole) { commentId ->
                deleteComment(commentId)
            }
            findViewById<RecyclerView>(R.id.commentRecyclerView).adapter = commentAdapter

            refreshContent()
        }
    }

    private suspend fun refreshContent() {
        val video = dao.getVideoDetails(videoId)
        if (video == null) {
            Toast.makeText(this, "Відео не знайдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        currentVideo = video

        findViewById<TextView>(R.id.videoTitleTextView).text = video.title
        findViewById<TextView>(R.id.metaTextView).text =
            "Канал: ${video.channelTitle} • Автор: ${video.authorName} • ${DateFormatter.format(video.createdAt)}"
        findViewById<TextView>(R.id.descriptionTextView).text = video.description

        val isLiked = dao.countLike(videoId, currentUserId) > 0
        findViewById<Button>(R.id.likeButton).text = if (isLiked) {
            "❤️ Вподобано (${video.likesCount})"
        } else {
            "🤍 Лайк (${video.likesCount})"
        }

        val comments = dao.getCommentsForVideo(videoId)
        commentAdapter.submitList(comments)

        preparePlayerIfNeeded(video.videoUri)
    }

    private fun preparePlayerIfNeeded(videoUri: String) {
        if (currentVideoUri == videoUri && player != null) return

        currentVideoUri = videoUri
        releasePlayer()

        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
            findViewById<PlayerView>(R.id.playerView).player = exoPlayer
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(videoUri)))
            exoPlayer.prepare()
        }
    }

    private fun releasePlayer() {
        findViewById<PlayerView>(R.id.playerView).player = null
        player?.release()
        player = null
    }

    private fun toggleLike() {
        lifecycleScope.launch {
            val liked = dao.countLike(videoId, currentUserId) > 0

            if (liked) {
                dao.deleteLike(videoId, currentUserId)
            } else {
                dao.insertLike(
                    LikeEntity(
                        videoId = videoId,
                        userId = currentUserId,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }

            refreshContent()
        }
    }

    private fun addComment() {
        val editText = findViewById<EditText>(R.id.commentEditText)
        val text = editText.text.toString().trim()

        if (text.isBlank()) {
            Toast.makeText(this, "Введіть текст коментаря", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            dao.insertComment(
                CommentEntity(
                    videoId = videoId,
                    userId = currentUserId,
                    text = text,
                    createdAt = System.currentTimeMillis()
                )
            )

            editText.text.clear()
            refreshContent()
        }
    }

    private fun deleteComment(commentId: Long) {
        lifecycleScope.launch {
            dao.deleteComment(commentId)
            refreshContent()
        }
    }

    private fun openShareScreen() {
        val video = currentVideo ?: return

        val intent = Intent(this, ShareVideoActivity::class.java)
        intent.putExtra(ShareVideoActivity.EXTRA_VIDEO_ID, video.id)
        startActivity(intent)
    }

    companion object {
        const val EXTRA_VIDEO_ID = "extra_video_id"
    }
}