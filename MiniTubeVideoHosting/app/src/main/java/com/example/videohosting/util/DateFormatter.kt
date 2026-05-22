package com.example.videohosting.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("uk", "UA"))

    fun format(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }
}
