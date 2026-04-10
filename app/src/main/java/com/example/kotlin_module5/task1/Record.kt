package com.example.kotlin_module5.task1

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Record(
    val fileName: String,
    val title: String,
    val text: String,
    val timestamp: Long
) {
    val preview: String
        get() = text.take(40).replace('\n', ' ')

    val dateFormatted: String
        get() = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(timestamp))
}