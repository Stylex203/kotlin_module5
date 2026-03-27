package com.example.kotlin_module5.task1

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel для Задания 1 — Дневник.
 *
 * Методичка, Задание 1, «Требования к хранению»:
 *  - Каждая запись сохраняется в отдельный файл в context.filesDir
 *  - Имя файла — timestamp_[опционально_заголовок].txt
 *  - НЕ перегружать весь список при добавлении и удалении записи:
 *      • При сохранении новой записи — добавлять вручную в НАЧАЛО списка
 *      • При удалении — удалять из списка по fileName (без пересканирования)
 *      • Полное сканирование папки — только ОДИН РАЗ при запуске (в init{})
 *
 * Методичка, Часть I, п.2 — Internal Storage:
 *  context.openFileOutput("name.txt", Context.MODE_PRIVATE) — запись
 *  context.openFileInput("name.txt")                        — чтение
 *  context.filesDir                                          — путь /data/data/<pkg>/files/
 */
class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val context get() = getApplication<Application>()

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
    private val fileNameDateFormatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    // Список записей — MutableStateFlow для реактивного обновления UI
    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries

    init {
        // Методичка: «Полное сканирование папки и загрузка всех записей делается
        // только один раз — при запуске приложения (в init ViewModel)»
        loadAllEntries()
    }

    /**
     * Единственное место полного сканирования — вызывается только в init{}.
     * Читаем все .txt файлы из context.filesDir, сортируем по дате (новые первыми).
     */
    private fun loadAllEntries() {
        val files = context.filesDir
            .listFiles { file -> file.extension == "txt" }
            ?: emptyArray()

        val loaded = files
            .sortedByDescending { it.lastModified() }
            .mapNotNull { file -> parseEntryFromFile(file) }

        _entries.value = loaded
    }

    /**
     * Читает файл и создаёт DiaryEntry с превью.
     */
    private fun parseEntryFromFile(file: File): DiaryEntry? {
        return try {
            // Методичка, п.2: context.openFileInput — чтение файла
            val content = context.openFileInput(file.name).use {
                String(it.readBytes())
            }
            val lines = content.lines()
            val title = lines.firstOrNull() ?: ""
            val body = lines.drop(1).joinToString("\n").trim()
            val preview = body.take(40).let { if (body.length > 40) "$it…" else it }
            val date = dateFormatter.format(Date(file.lastModified()))

            DiaryEntry(
                fileName = file.name,
                title = title,
                preview = preview,
                date = date
            )
        } catch (e: Exception) {
            Log.e("DiaryVM", "Ошибка чтения файла ${file.name}", e)
            null
        }
    }

    /**
     * Сохранение новой записи или обновление существующей.
     *
     * Методичка:
     *  - Имя файла: timestamp_[опционально_заголовок].txt
     *  - При сохранении новой записи — добавлять её вручную в НАЧАЛО списка
     *    (без повторного сканирования всей папки)
     *
     * Методичка, п.2: context.openFileOutput(name, MODE_PRIVATE).use { it.write(...) }
     */
    fun saveEntry(title: String, body: String, existingFileName: String? = null): Boolean {
        return try {
            val timestamp = System.currentTimeMillis()

            // Если редактируем существующую запись — используем её имя файла,
            // иначе генерируем новое: timestamp_[заголовок].txt
            val fileName = existingFileName ?: run {
                val safeTitle = title
                    .trim()
                    .replace(Regex("[^а-яА-ЯёЁa-zA-Z0-9_]"), "_")
                    .take(30)
                val ts = fileNameDateFormatter.format(Date(timestamp))
                if (safeTitle.isBlank()) "${ts}.txt" else "${ts}_${safeTitle}.txt"
            }

            // Содержимое: первая строка — заголовок, остальное — тело
            val content = "${title.trim()}\n${body.trim()}"

            // Методичка, п.2: запись через openFileOutput с MODE_PRIVATE
            context.openFileOutput(fileName, Context.MODE_PRIVATE).use {
                it.write(content.toByteArray())
            }

            val file = File(context.filesDir, fileName)
            val preview = body.take(40).let { if (body.length > 40) "$it…" else it }
            val dateStr = dateFormatter.format(Date(file.lastModified()))

            val newEntry = DiaryEntry(
                fileName = fileName,
                title = title.trim(),
                preview = preview,
                date = dateStr
            )

            if (existingFileName != null) {
                // Обновляем существующую запись в списке (без пересканирования)
                _entries.value = _entries.value.map {
                    if (it.fileName == existingFileName) newEntry else it
                }
            } else {
                // Методичка: «добавлять вручную в НАЧАЛО списка»
                _entries.value = listOf(newEntry) + _entries.value
            }
            true
        } catch (e: Exception) {
            Log.e("DiaryVM", "Ошибка сохранения", e)
            false
        }
    }

    /**
     * Удаление записи.
     *
     * Методичка: «При удалении записи — удалять её из текущего списка по имени файла
     * (без пересканирования)»
     */
    fun deleteEntry(fileName: String) {
        try {
            // Удаляем физический файл из internal storage
            context.deleteFile(fileName)
            // Методичка: убираем из списка по fileName — без пересканирования папки
            _entries.value = _entries.value.filter { it.fileName != fileName }
        } catch (e: Exception) {
            Log.e("DiaryVM", "Ошибка удаления $fileName", e)
        }
    }

    /**
     * Читает полное содержимое записи для экрана редактирования.
     * Возвращает Pair(title, body).
     */
    fun readEntry(fileName: String): Pair<String, String> {
        return try {
            val content = context.openFileInput(fileName).use {
                String(it.readBytes())
            }
            val lines = content.lines()
            val title = lines.firstOrNull() ?: ""
            val body = lines.drop(1).joinToString("\n").trim()
            Pair(title, body)
        } catch (e: Exception) {
            Log.e("DiaryVM", "Ошибка чтения $fileName", e)
            Pair("", "")
        }
    }
}
