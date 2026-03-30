package com.example.kotlin_module5.task1

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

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