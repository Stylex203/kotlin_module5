package com.example.kotlin_module5.task2

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable

// ── Цвета ────────────────────────────────────────────────────────────────────

private val Purple400 = Color(0xFF7F77DD)
private val Purple100 = Color(0xFFEEEDFE)
private val BgScreen  = Color(0xFFF3F2FF)
private val SubText   = Color(0xFF9E9E9E)


// ── Точка входа ──────────────────────────────────────────────────────────────

@Composable
fun Task2Screen() {
    val context = LocalContext.current
    val vm: GalleryViewModel = viewModel()
    val photos by vm.photos.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Файл куда камера запишет фото
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(Unit) { vm.loadPhotos(context) }

    // Лаунчер камеры
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingPhotoFile?.let { vm.addPhoto(it) }
        }
        pendingPhotoFile = null
    }

    // Лаунчер разрешения камеры
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = vm.createPhotoFile(context)
            pendingPhotoFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            cameraLauncher.launch(uri)
        }
    }

    GalleryScreen(
        photos = photos,
        snackbarHostState = snackbarHostState,
        onTakePhoto = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onExportPhoto = { file ->
            scope.launch {
                val ok = vm.exportToGallery(context, file)
                if (ok) snackbarHostState.showSnackbar("Фото добавлено в галерею")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    photos: List<File>,
    snackbarHostState: SnackbarHostState,
    onTakePhoto: () -> Unit,
    onExportPhoto: (File) -> Unit
) {
    Scaffold(
        containerColor = BgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Моя галерея",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1B1F)
                        )
                        if (photos.isNotEmpty()) {
                            Text(
                                text = "${photos.size}",
                                fontSize = 12.sp,
                                color = SubText
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgScreen
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTakePhoto,
                containerColor = Purple400,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Сделать фото")
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Purple400,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { padding ->

        if (photos.isEmpty()) {
            // ── Пустой экран ─────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Purple100),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "📷", fontSize = 32.sp)
                    }
                    Text(
                        text = "У вас пока нет фото",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1C1B1F)
                    )
                    Text(
                        text     = "Сделайте первое!",
                        fontSize = 13.sp,
                        color    = SubText
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onTakePhoto,
                        colors  = ButtonDefaults.buttonColors(containerColor = Purple400),
                        shape   = RoundedCornerShape(12.dp)
                    ) {
                        Text("Сделать первое фото", color = Color.White)
                    }
                }
            }
        } else {
            // ── Сетка фото 3 колонки ─────────────────────────────────────────
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(photos, key = { it.absolutePath }) { file ->
                    PhotoItem(
                        file     = file,
                        onExport = { onExportPhoto(file) }
                    )
                }
            }
        }
    }
}

// ── Элемент сетки ─────────────────────────────────────────────────────────────

//@Composable
//fun PhotoItem(
//    file: File,
//    onExport: () -> Unit
//) {
//    Box(
//        modifier = Modifier
//            .aspectRatio(1f)
//            .clip(RoundedCornerShape(12.dp))
//    ) {
//        // Само фото
//        Image(
//            painter = rememberAsyncImagePainter(model = file),
//            contentDescription = file.name,
//            contentScale = ContentScale.Crop,
//            modifier = Modifier.fillMaxSize()
//        )
//
//        // Кнопка экспорта — поверх фото снизу справа
//        Box(
//            modifier = Modifier
//                .align(Alignment.BottomEnd)
//                .padding(5.dp)
//                .clip(RoundedCornerShape(8.dp))
//                .background(Purple400.copy(alpha = 0.88f))
//                .clickable(
//                    onClick = onExport,
//                    indication = null,
//                    interactionSource = remember { MutableInteractionSource() }
//                )
//                .padding(horizontal = 7.dp, vertical = 4.dp),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(
//                text       = "↑",
//                fontSize   = 13.sp,
//                color      = Color.White,
//                fontWeight = FontWeight.Bold
//            )
//        }
//    }
//}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoItem(
    file: File,
    onExport: () -> Unit
) {
    var showExport by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = { showExport = false },
                onLongClick = { showExport = true }
            )
    ) {
        // Само фото
        Image(
            painter = rememberAsyncImagePainter(model = file),
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Затемнение фона при показе кнопки
        if (showExport) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )

            // Кнопка экспорта по центру
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Purple400)
                    .clickable(
                        onClick = {
                            onExport()
                            showExport = false
                        },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Экспорт",
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}