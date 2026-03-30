package com.example.kotlin_module5.task1

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.WhitePoint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// ── Модель ───────────────────────────────────────────────────────────────────

data class DiaryEntry(
    val fileName: String,
    val title: String,
    val preview: String,
    val dateFormatted: String
)

// ── ViewModel ────────────────────────────────────────────────────────────────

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

// ── Навигация ────────────────────────────────────────────────────────────────

private sealed class DiaryScreen {
    object List : DiaryScreen()
    data class Edit(val fileName: String? = null) : DiaryScreen()
}

// ── Точка входа ──────────────────────────────────────────────────────────────

@Composable
fun Task1Screen() {
    val context = LocalContext.current
    val vm: DiaryViewModel = viewModel()
    var screen by remember { mutableStateOf<DiaryScreen>(DiaryScreen.List) }

    LaunchedEffect(Unit) {
        vm.loadEntries(context)
    }

    when (val s = screen) {
        is DiaryScreen.List -> DiaryListScreen(
            vm = vm,
            onNewEntry = { screen = DiaryScreen.Edit() },
            onOpenEntry = { fileName -> screen = DiaryScreen.Edit(fileName) }
        )
        is DiaryScreen.Edit -> DiaryEditScreen(
            vm = vm,
            fileName = s.fileName,
            onBack = { screen = DiaryScreen.List }
        )
    }
}

// ── Экран списка ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DiaryListScreen(
    vm: DiaryViewModel,
    onNewEntry: () -> Unit,
    onOpenEntry: (String) -> Unit
) {
    val context = LocalContext.current
    val entries by vm.entries.collectAsState()
    var menuFor by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Мой дневник") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewEntry) {
                Icon(Icons.Default.Add, contentDescription = "Новая запись")
            }
        }
    ) { padding ->

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "У вас пока нет записей",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Нажмите +, чтобы создать первую",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(entries, key = { it.fileName }) { entry ->
                    Box {
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = entry.title.ifEmpty { entry.fileName },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            supportingContent = {
                                Column {
                                    Text(
                                        text = entry.preview,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = entry.dateFormatted,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(onClick = { menuFor = entry.fileName }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                                }
                            },
                            modifier = Modifier.combinedClickable(
                                onClick = { onOpenEntry(entry.fileName) },
                                onLongClick = { menuFor = entry.fileName }
                            )
                        )
                        HorizontalDivider()

                        DropdownMenu(
                            expanded = menuFor == entry.fileName,
                            onDismissRequest = { menuFor = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    vm.deleteEntry(context, entry.fileName)
                                    menuFor = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Экран создания / редактирования ──────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEditScreen(
    vm: DiaryViewModel,
    fileName: String?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val isNew = fileName == null

    LaunchedEffect(fileName) {
        if (fileName != null) {
            val (t, b) = vm.readEntry(context, fileName)
            title = t
            body = b
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Новая запись" else "Редактировать") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (body.isNotBlank() || title.isNotBlank()) {
                                vm.saveEntry(context, fileName, title, body)
                                onBack()
                            }
                        }
                    ) {
                        Text(
                            text = "✓",
                            color = Color.Green,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок (опционально)", color = Color.Green) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Ваша запись...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                maxLines = Int.MAX_VALUE
            )
        }
    }
}