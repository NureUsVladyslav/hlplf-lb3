package com.example.videohosting.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.videohosting.R
import com.example.videohosting.data.AppDatabase
import com.example.videohosting.data.SeedData
import com.example.videohosting.data.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private val dao by lazy { AppDatabase.getInstance(this).appDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        lifecycleScope.launch {
            SeedData.ensureSeeded(this@LoginActivity, dao)
        }

        findViewById<Button>(R.id.viewerButton).setOnClickListener { login(1L) }
        findViewById<Button>(R.id.authorButton).setOnClickListener { login(2L) }
        findViewById<Button>(R.id.adminButton).setOnClickListener { login(3L) }
    }

    private fun login(userId: Long) {
        lifecycleScope.launch {
            SeedData.ensureSeeded(this@LoginActivity, dao)
            val user = dao.getUserById(userId)
            if (user == null) {
                Toast.makeText(this@LoginActivity, "Користувача не знайдено", Toast.LENGTH_SHORT).show()
                return@launch
            }
            SessionManager.setCurrentUserId(this@LoginActivity, user.id)
            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
            finish()
        }
    }
}
