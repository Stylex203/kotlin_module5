package com.example.kotlin_module5.task1

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlin_module5.ui.theme.Kotlin_module5Theme

/**
 * Задание 1 — Главный экран дневника.
 *
 * Методичка, Задание 1, «Требования к UI»:
 *  - Главный экран: список записей (LazyColumn) + FAB-кнопка «+ Новая запись»
 *  - При долгом нажатии на запись — контекстное меню с пунктом «Удалить»
 *  - Пустой экран: текст «У вас пока нет записей» + подсказка «Нажмите +, чтобы создать первую»
 */
class DiaryListActivity : ComponentActivity() {

    // Методичка: список загружается автоматически при запуске —
    // это происходит в init{} DiaryViewModel (единственное полное сканирование)
    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Kotlin_module5Theme() {
                val entries by viewModel.entries.collectAsState()
                DiaryListScreen(
                    entries = entries,
                    onNewEntry = {
                        // Открываем экран создания новой записи
                        startActivity(Intent(this, DiaryEntryActivity::class.java))
                    },
                    onEntryClick = { entry ->
                        // Открываем экран редактирования — передаём имя файла
                        val intent = Intent(this, DiaryEntryActivity::class.java).apply {
                            putExtra(DiaryEntryActivity.EXTRA_FILE_NAME, entry.fileName)
                        }
                        startActivity(intent)
                    },
                    onDeleteEntry = { entry ->
                        // Методичка: удаление по fileName без пересканирования
                        viewModel.deleteEntry(entry.fileName)
                    },
                    onBackClick = { finish() }
                )
            }
        }
    }

    // При возврате на экран список уже актуален (ViewModel хранит состояние)
    override fun onResume() {
        super.onResume()
        // Пересканирование НЕ делаем — список обновляется внутри ViewModel
        // при saveEntry/deleteEntry (методичка: без повторного сканирования)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DiaryListScreen(
    entries: List<DiaryEntry>,
    onNewEntry: () -> Unit,
    onEntryClick: (DiaryEntry) -> Unit,
    onDeleteEntry: (DiaryEntry) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мой дневник") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            // Методичка: «FAB-кнопка "+ Новая запись"»
            FloatingActionButton(onClick = onNewEntry) {
                Icon(Icons.Default.Add, contentDescription = "Новая запись")
            }
        }
    ) { paddingValues ->

        if (entries.isEmpty()) {
            // Методичка: «Пустой экран: текст "У вас пока нет записей" +
            // подсказка "Нажмите +, чтобы создать первую"»
            EmptyDiaryScreen(modifier = Modifier.padding(paddingValues))
        } else {
            // Методичка: «Список всех сохранённых записей в LazyColumn
            // (с датой и первыми 30–40 символами текста)»
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = entries,
                    key = { it.fileName } // стабильный ключ для эффективного recomposition
                ) { entry ->
                    DiaryEntryCard(
                        entry = entry,
                        onClick = { onEntryClick(entry) },
                        onDelete = { onDeleteEntry(entry) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiaryEntryCard(
    entry: DiaryEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    // Методичка: «При долгом нажатии на запись — контекстное меню с пунктом "Удалить"»
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Заголовок (опционально)
                if (entry.title.isNotBlank()) {
                    Text(
                        text = entry.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                // Методичка: «первые 30–40 символов текста»
                if (entry.preview.isNotBlank()) {
                    Text(
                        text = entry.preview,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                // Методичка: «с датой»
                Text(
                    text = entry.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                }
                // Методичка: «контекстное меню с пунктом "Удалить"»
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "Удалить",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyDiaryScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "У вас пока нет записей",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Нажмите +, чтобы создать первую",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
