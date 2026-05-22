package com.example.videohosting.ui

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SessionManager
import com.example.videohosting.data.entity.SubscriptionEntity
import com.example.videohosting.data.model.ChannelListItem
import com.example.videohosting.ui.adapter.ChannelAdapter
import kotlinx.coroutines.launch

class ChannelsActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }
    private var currentUserId: Long = 0L
    private lateinit var adapter: ChannelAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_channels)

        currentUserId = SessionManager.getCurrentUserId(this)
        adapter = ChannelAdapter { channel -> toggleSubscription(channel) }

        findViewById<RecyclerView>(R.id.channelRecyclerView).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.channelRecyclerView).adapter = adapter
        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadChannels()
    }

    private fun loadChannels() {
        lifecycleScope.launch {
            val channels = dao.getChannelListItems(currentUserId)
            adapter.submitList(channels)
        }
    }

    private fun toggleSubscription(channel: ChannelListItem) {
        lifecycleScope.launch {
            if (channel.isSubscribed) {
                dao.deleteSubscription(channel.id, currentUserId)
                Toast.makeText(this@ChannelsActivity, "Ви відписалися від каналу", Toast.LENGTH_SHORT).show()
            } else {
                dao.insertSubscription(
                    SubscriptionEntity(
                        channelId = channel.id,
                        userId = currentUserId,
                        createdAt = System.currentTimeMillis()
                    )
                )
                Toast.makeText(this@ChannelsActivity, "Ви підписалися на канал", Toast.LENGTH_SHORT).show()
            }
            loadChannels()
        }
    }
}
