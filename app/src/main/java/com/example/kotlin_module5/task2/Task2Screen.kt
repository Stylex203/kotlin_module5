package com.example.kotlin_module5.task2

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import java.io.File

@Composable
fun Task2Screen(viewModel: GalleryViewModel = viewModel()) {
    val context = LocalContext.current
    val photos by viewModel.photos.collectAsState()

    //выполняется один раз при создании
    LaunchedEffect(Unit) {
        viewModel.loadPhotos(context)
    }

    // Файл, который передали камере — ждём результата съёмки
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }

    // Шаг 2: Камера сделала фото — добавляем в список
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingPhotoFile?.let { viewModel.addPhoto(it) }
        }
        pendingPhotoFile = null
    }

    // Шаг 1: Получили разрешение — создаём файл и открываем камеру
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = viewModel.createPhotoFile(context)
            pendingPhotoFile = file
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.provider", file
            )
            cameraLauncher.launch(uri)
        }
    }

    GalleryScreen(
        photos = photos,
        onTakePhoto = { permissionLauncher.launch(Manifest.permission.CAMERA) }
    )
}

@Composable
fun GalleryScreen(
    photos: List<File>,
    onTakePhoto: () -> Unit
) {
    Scaffold(
        containerColor = Color.LightGray,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTakePhoto,
                containerColor = Color.Blue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Сделать фото")
            }
        }
    ) { padding ->
        if (photos.isEmpty()) {
            EmptyGalleryState(
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(photos, key = { it.absolutePath }) { file ->
                    PhotoItem(file = file)
                }
            }
        }
    }
}

@Composable
fun EmptyGalleryState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "У вас пока нет фото",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1C1B1F)
            )
            Text(
                text = "Сделайте первое!",
                fontSize = 18.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
fun PhotoItem(file: File) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = file),
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}