package com.example.kotlin_module5.task2

import android.app.Application
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel для Задания 2 — Фотогалерея.
 *
 * Методичка, Задание 2, «Требования к файлам»:
 *  - Имя файла: IMG_${SimpleDateFormat("yyyyMMdd_HHmmss")}.jpg
 *  - Фото сохраняются в getExternalFilesDir(Environment.DIRECTORY_PICTURES)
 *    (External App-specific storage — Часть I, п.3 методички)
 *  - Список фото — сканирование папки при запуске и при добавлении нового фото
 *
 * Методичка, Часть I, п.3 — External App-specific storage:
 *  val picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
 *  Приватно, не требует разрешений, удаляется при удалении приложения.
 *
 * Экспорт в галерею — Методичка, Часть II, «Способ 1 — Через MediaStore»:
 *  ContentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
 *  Не требует разрешений (Android 10+), файл сразу виден в галерее.
 */
class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val context get() = getApplication<Application>()

    // Методичка, п.3: папка для хранения фото — External App-specific Storage
    private val picturesDir: File
        get() = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!

    // Список файлов фото
    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos

    // Состояние результата экспорта в галерею
    private val _exportResult = MutableStateFlow<ExportResult?>(null)
    val exportResult: StateFlow<ExportResult?> = _exportResult

    init {
        // Методичка: «сканирование папки при запуске»
        scanPhotos()
    }

    /**
     * Сканирует папку с фото.
     * Вызывается при запуске и после добавления нового фото (методичка, Задание 2).
     */
    fun scanPhotos() {
        val files = picturesDir
            .listFiles { file -> file.extension == "jpg" }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
        _photos.value = files
    }

    /**
     * Создаёт файл для сохранения фото из камеры.
     *
     * Методичка, Задание 2:
     *  Имя файла: IMG_${SimpleDateFormat("yyyyMMdd_HHmmss")}.jpg
     *  Сохраняется в getExternalFilesDir(Environment.DIRECTORY_PICTURES)
     */
    fun createPhotoFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date())
        val fileName = "IMG_${timestamp}.jpg"
        return File(picturesDir, fileName)
    }

    /**
     * Экспорт фото в общую галерею через MediaStore.
     *
     * Методичка, Часть II, «Способ 1 — Через MediaStore»:
     *  - Не нужно разрешений (Android 10+)
     *  - Файл сразу виден в стандартной галерее
     *  - IS_PENDING = 1 при записи → IS_PENDING = 0 после завершения
     *
     * Путь: Pictures/DiaryGallery/ в общем хранилище.
     */
    fun exportToGallery(photo: File) {
        try {
            // Методичка, Часть II, п.3, Способ 1 — заполняем ContentValues
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, photo.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                // RELATIVE_PATH — путь в общем хранилище (Pictures/DiaryGallery/)
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/DiaryGallery"
                )
                // IS_PENDING = 1: файл "в процессе записи", не отображается в галерее
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            // Вставляем запись в MediaStore — получаем URI
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            ) ?: run {
                _exportResult.value = ExportResult.Error("Не удалось создать запись в MediaStore")
                return
            }

            // Копируем байты из приватного файла в MediaStore URI
            context.contentResolver.openOutputStream(uri).use { output ->
                photo.inputStream().use { input ->
                    input.copyTo(output!!)
                }
            }

            // IS_PENDING = 0: запись завершена, файл появляется в галерее
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, contentValues, null, null)

            _exportResult.value = ExportResult.Success
        } catch (e: Exception) {
            Log.e("GalleryVM", "Ошибка экспорта", e)
            _exportResult.value = ExportResult.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    fun clearExportResult() {
        _exportResult.value = null
    }
}

sealed class ExportResult {
    object Success : ExportResult()
    data class Error(val message: String) : ExportResult()
}
