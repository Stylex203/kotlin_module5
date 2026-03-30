package com.example.kotlin_module5.task1

data class DiaryEntry(
    val fileName: String,
    val title: String,
    val preview: String,
    val dateFormatted: String
)

open class DiaryScreen {
    object List : DiaryScreen()
    data class Edit(val fileName: String? = null) : DiaryScreen()
}