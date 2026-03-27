package com.example.kotlin_module5.task2

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.kotlin_module5.ui.theme.Kotlin_module5Theme
import java.io.File

/**
 * Задание 2 — Галерея фото.
 *
 * Методичка, Задание 2, «Требования к UI»:
 *  - Главный экран — сетка фото (LazyVerticalGrid, 3 колонки)
 *  - Пустой экран — «У вас пока нет фото» + кнопка «Сделать первое фото»
 *  - FAB — кнопка «Сделать фото» (открывает камеру)
 *  - После экспорта — Snackbar «Фото добавлено в галерею»
 *
 * Методичка, Задание 2, «Функционал»:
 *  - Кнопка «Сделать фото» → системная камера → сохраняет в
 *    getExternalFilesDir(Environment.DIRECTORY_PICTURES)
 *  - Приложение запрашивает CAMERA (и WRITE_EXTERNAL_STORAGE если нужно)
 */
class GalleryActivity : ComponentActivity() {

    private val viewModel: GalleryViewModel by viewModels()

    // URI файла, который передаётся в камеру (нужен для FileProvider)
    private var currentPhotoUri: Uri? = null
    private var currentPhotoFile: File? = null

    // --- Контракт для запроса разрешения на камеру ---
    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Разрешение на камеру не выдано", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Контракт для съёмки фото (TakePicture возвращает true если фото сохранено) ---
    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Методичка, Задание 2: «Список фото — сканирование папки при добавлении нового фото»
            viewModel.scanPhotos()
        } else {
            currentPhotoFile?.delete() // удаляем пустой файл если съёмка отменена
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Kotlin_module5Theme() {
                val photos by viewModel.photos.collectAsState()
                val exportResult by viewModel.exportResult.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                // Методичка: «После экспорта — показывать Snackbar "Фото добавлено в галерею"»
                LaunchedEffect(exportResult) {
                    when (exportResult) {
                        is ExportResult.Success -> {
                            snackbarHostState.showSnackbar("Фото добавлено в галерею")
                            viewModel.clearExportResult()
                        }
                        is ExportResult.Error -> {
                            snackbarHostState.showSnackbar("Ошибка: ${(exportResult as ExportResult.Error).message}")
                            viewModel.clearExportResult()
                        }
                        null -> {}
                    }
                }

                GalleryScreen(
                    photos = photos,
                    snackbarHostState = snackbarHostState,
                    onTakePhoto = { checkCameraAndShoot() },
                    onExportToGallery = { photo -> viewModel.exportToGallery(photo) },
                    onBack = { finish() }
                )
            }
        }
    }

    /**
     * Проверяем разрешение камеры и запускаем съёмку.
     * Методичка, Задание 2: «Приложение запрашивает CAMERA»
     */
    private fun checkCameraAndShoot() {
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> launchCamera()

            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    /**
     * Создаём файл и передаём URI в системную камеру через FileProvider.
     *
     * Методичка, Задание 2:
     *  - Имя файла: IMG_${SimpleDateFormat("yyyyMMdd_HHmmss")}.jpg
     *  - Сохраняется в getExternalFilesDir(Environment.DIRECTORY_PICTURES)
     *  - FileProvider нужен на Android 7+ для безопасной передачи URI
     */
    private fun launchCamera() {
        val photoFile = viewModel.createPhotoFile()
        currentPhotoFile = photoFile

        // Методичка, Часть I, п.3: передаём URI через FileProvider
        // (file_paths.xml описывает путь external-files-path / Pictures/)
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            photoFile
        )
        currentPhotoUri = uri
        takePicture.launch(uri)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GalleryScreen(
    photos: List<File>,
    snackbarHostState: SnackbarHostState,
    onTakePhoto: () -> Unit,
    onExportToGallery: (File) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Моя галерея") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            // Методичка: «Кнопка "Сделать фото"» — FAB
            FloatingActionButton(onClick = onTakePhoto) {
                Icon(Icons.Default.Add, contentDescription = "Сделать фото")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        if (photos.isEmpty()) {
            // Методичка: «Пустой экран — текст "У вас пока нет фото" +
            // кнопка "Сделать первое фото"»
            EmptyGalleryScreen(
                onTakePhoto = onTakePhoto,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            // Методичка: «Главный экран — сетка фото (LazyVerticalGrid, 3 колонки)»
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(
                    items = photos,
                    key = { it.absolutePath }
                ) { photo ->
                    PhotoItem(
                        photo = photo,
                        onExport = { onExportToGallery(photo) }
                    )
                }
            }
        }
    }
}

/**
 * Один элемент сетки — превью фото с контекстным меню экспорта.
 * При долгом нажатии появляется опция «Экспорт в галерею».
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoItem(photo: File, onExport: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .combinedClickable(
                onClick = {},
                onLongClick = { showMenu = true }
            )
    ) {
        AsyncImage(
            model = photo,
            contentDescription = photo.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Экспорт в галерею") },
                onClick = {
                    showMenu = false
                    onExport()
                }
            )
        }
    }
}

@Composable
fun EmptyGalleryScreen(onTakePhoto: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Методичка: «Пустой экран — текст "У вас пока нет фото"»
        Text(
            text = "У вас пока нет фото",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Сделайте первое!",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        // Методичка: кнопка «Сделать первое фото» на пустом экране
        Button(onClick = onTakePhoto) {
            Text("Сделать первое фото")
        }
    }
}
