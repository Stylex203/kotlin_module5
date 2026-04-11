package com.example.kotlin_module5.task1

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object NavStates {
    const val RECORD_LIST = "record_list"
    const val NEW_RECORD = "new_record"
    const val EDIT_RECORD = "edit_record/{fileName}"

    fun editEntry(fileName: String) = "edit_record/$fileName"
}

@Composable
fun Task1Screen(viewModel: RecordsViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavStates.RECORD_LIST) {
        composable(NavStates.RECORD_LIST) {
            RecordScreen(
                viewModel = viewModel,
                onNewEntry = { navController.navigate(NavStates.NEW_RECORD) },
                onOpenEntry = { record -> navController.navigate(NavStates.editEntry(record.fileName))
                }
            )
        }
        composable(NavStates.NEW_RECORD) {
            RecordEditScreen(
                record = null,
                onSave = { title, text ->
                    viewModel.saveRecord(title, text)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavStates.EDIT_RECORD) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: return@composable
            val entries by viewModel.records.collectAsState()
            val entry = entries.find { it.fileName == fileName }

            if (entry != null) {
                RecordEditScreen(
                    record = entry,
                    onSave = { title, text ->
                        viewModel.updateRecord(entry, title, text)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun RecordScreen(
    viewModel: RecordsViewModel,
    onNewEntry: () -> Unit,
    onOpenEntry: (Record) -> Unit
) {
    val records by viewModel.records.collectAsState()
    var menuOpenFor by remember { mutableStateOf<String?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNewEntry) {
                Icon(Icons.Default.Add, contentDescription = "Новая запись")
            }
        },

        ) { paddingValues ->
        if (records.isEmpty()) {
            EmptyRecordsState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                contentPadding = paddingValues,
                modifier = Modifier.fillMaxSize()
            ) {
                items(records, key = { it.fileName }) { entry ->
                    Box {
                        RecordItem(
                            record = entry,
                            onClick = { onOpenEntry(entry) },
                            onLongClick = { menuOpenFor = entry.fileName }
                        )
                        DropdownMenu(
                            expanded = menuOpenFor == entry.fileName,
                            onDismissRequest = { menuOpenFor = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                onClick = {
                                    viewModel.deleteRecord(entry)
                                    menuOpenFor = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecordEditScreen(
    record: Record?,
    onSave: (title: String, text: String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(record?.title ?: "") }
    var text by remember { mutableStateOf(record?.text ?: "") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок (необязательно)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Текст записи") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                minLines = 6
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Назад")
                }
                Button(
                    onClick = { onSave(title, text) },
                    enabled = text.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Сохранить")
                }
            }
        }
    }
}

@Composable
fun RecordItem(record: Record, onClick: () -> Unit, onLongClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = record.title.ifBlank { "Без заголовка" },
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
//            Text(
//                text = record.preview.ifEmpty { "Пустая запись" },
//                style = MaterialTheme.typography.bodyMedium,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                maxLines = 1
//            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = record.dateFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun EmptyRecordsState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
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
}