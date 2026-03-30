package com.example.kotlin_module5.task1

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiaryViewModel : ViewModel() {

    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries

    private val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())

    /** Полное сканирование папки — только один раз при запуске */
    fun loadEntries(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val files = context.filesDir
                .listFiles { f -> f.name.endsWith(".txt") }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
            _entries.value = files.map { parseFile(it) }
        }
    }

    /** Сохранить новую или обновить существующую запись */
    fun saveEntry(context: Context, fileName: String?, title: String, body: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val timestamp = System.currentTimeMillis()
            val safeTitle = title.trim()
                .replace(Regex("[^a-zA-Zа-яА-Я0-9_\\-]"), "")
                .take(30)
            val name = fileName
                ?: if (safeTitle.isNotEmpty()) "${timestamp}_${safeTitle}.txt"
                else "${timestamp}.txt"

            val file = File(context.filesDir, name)
            file.writeText("${title.trim()}\n${body}", Charsets.UTF_8)

            val entry = parseFile(file)
            val current = _entries.value.toMutableList()
            val existingIndex = current.indexOfFirst { it.fileName == name }
            if (existingIndex >= 0) {
                // обновляем на месте без пересканирования
                current[existingIndex] = entry
            } else {
                // добавляем в начало без пересканирования
                current.add(0, entry)
            }
            _entries.value = current
        }
    }

    /** Удалить запись без пересканирования */
    fun deleteEntry(context: Context, fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            File(context.filesDir, fileName).delete()
            _entries.value = _entries.value.filter { it.fileName != fileName }
        }
    }

    /** Прочитать полный текст записи для экрана редактирования */
    suspend fun readEntry(context: Context, fileName: String): Pair<String, String> =
        withContext(Dispatchers.IO) {
            val text = File(context.filesDir, fileName)
                .readText(Charsets.UTF_8)
            val newlineIndex = text.indexOf('\n')
            if (newlineIndex == -1) {
                Pair(text, "")
            } else {
                Pair(text.substring(0, newlineIndex), text.substring(newlineIndex + 1))
            }
        }

    private fun parseFile(file: File): DiaryEntry {
        val text = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
        val newlineIndex = text.indexOf('\n')
        val title = if (newlineIndex == -1) text else text.substring(0, newlineIndex)
        val body = if (newlineIndex == -1) "" else text.substring(newlineIndex + 1)
        val preview = body.take(40).ifEmpty { title.take(40) }
        val date = dateFormat.format(Date(file.lastModified()))
        return DiaryEntry(
            fileName = file.name,
            title = title,
            preview = preview,
            dateFormatted = date
        )
    }
}