package com.example.kotlin_module5.task1

/**
 * Модель одной записи дневника.
 *
 * [fileName]  — имя файла в context.filesDir, формат: timestamp_[заголовок].txt
 *               Методичка, Задание 1: «Имя файла — timestamp_[опционально_заголовок].txt»
 * [title]     — заголовок (опционально, может быть пустым)
 * [preview]   — первые 30–40 символов текста для отображения в списке
 * [date]      — дата создания (из имени файла / метаданных)
 */
data class DiaryEntry(
    val fileName: String,
    val title: String,
    val preview: String,
    val date: String
)
