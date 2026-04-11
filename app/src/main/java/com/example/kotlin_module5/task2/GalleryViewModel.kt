package com.example.kotlin_module5.task2

import android.content.Context
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryViewModel : ViewModel() {
    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos

    fun loadPhotos(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val files = dir
                ?.listFiles { f -> f.name.endsWith(".jpg", ignoreCase = true) }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
            _photos.value = files
        }
    }

    fun addPhoto(file: File) {
        _photos.value = listOf(file) + _photos.value
    }

    fun createPhotoFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File(dir, "IMG_${timeStamp}.jpg")
    }
}