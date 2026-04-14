package com.example.kotlin_module5.task1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class RecordsViewModel(application: Application) : AndroidViewModel(application) {
    val filesDir: File = application.filesDir
    private val _records = MutableStateFlow<List<Record>>(emptyList())
    val records: StateFlow<List<Record>> = _records.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val files = filesDir.listFiles { file -> file.extension == "txt" }
                ?: emptyArray()

            val loaded = files
                .sortedByDescending { it.name }
                .mapNotNull { parseFile(it) }

            _records.value = loaded
        }
    }

    fun saveRecord(title: String, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val timestamp = System.currentTimeMillis()

            val safeTitle = title.trim()
                .replace(Regex("[^a-zA-Zа-яА-Я0-9_\\-]"), "_")
                .take(50)

            val fileName = if (safeTitle.isNotEmpty()) {
                "${timestamp}_${safeTitle}.txt"
            } else {
                "${timestamp}.txt"
            }

            val file = File(filesDir, fileName)
            file.writeText("${title.trim()}\n${text.trim()}", Charsets.UTF_8)

            val newRecord = Record(
                fileName = fileName,
                title = title.trim(),
                text = text.trim(),
                timestamp = timestamp
            )

            _records.value = listOf(newRecord) + _records.value
        }
    }

    fun updateRecord(record: Record, newTitle: String, newText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(filesDir, record.fileName)
            file.writeText("${newTitle.trim()}\n${newText.trim()}", Charsets.UTF_8)

            val updated = record.copy(title = newTitle.trim(), text = newText.trim())
            _records.value = _records.value.map {
                if (it.fileName == record.fileName) updated else it
            }
        }
    }

    fun deleteRecord(record: Record) {
        viewModelScope.launch(Dispatchers.IO) {
            File(filesDir, record.fileName).delete()
            _records.value = _records.value.filter { it.fileName != record.fileName }
        }
    }

    private fun parseFile(file: File): Record? {
        return try {
            val lines = file.readLines(Charsets.UTF_8)
            val title = lines.firstOrNull().orEmpty()
            val text = lines.drop(1).joinToString("\n")
            val timestamp = file.name.substringBefore("_").toLongOrNull()
                ?: file.lastModified()
            Record(
                fileName = file.name,
                title = title,
                text = text,
                timestamp = timestamp
            )
        } catch (e: Exception) {
            null
        }
    }
}