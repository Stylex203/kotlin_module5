package com.example.kotlin_module5.task1

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotlin_module5.ui.theme.Kotlin_module5Theme

/**
 * Задание 1 — Экран создания / редактирования записи дневника.
 *
 * Методичка, Задание 1, «Требования к UI»:
 *  - Экран записи: заголовок (опционально), многострочный TextField,
 *    кнопки «Сохранить» (✓ в TopAppBar) и «Назад» (←)
 *  - При клике на запись из списка — открывается экран чтения/редактирования
 */
class DiaryEntryActivity : ComponentActivity() {

    companion object {
        /** Передаётся из DiaryListActivity при открытии существующей записи */
        const val EXTRA_FILE_NAME = "extra_file_name"
    }

    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Если передан fileName — режим редактирования, иначе — создание
        val existingFileName = intent.getStringExtra(EXTRA_FILE_NAME)

        setContent {
            Kotlin_module5Theme() {
                // Читаем содержимое файла для редактирования
                val (initialTitle, initialBody) = remember {
                    if (existingFileName != null) {
                        viewModel.readEntry(existingFileName)
                    } else {
                        Pair("", "")
                    }
                }

                DiaryEntryScreen(
                    initialTitle = initialTitle,
                    initialBody = initialBody,
                    isEditing = existingFileName != null,
                    onSave = { title, body ->
                        // Методичка: saveEntry добавляет запись в начало списка без
                        // пересканирования, либо обновляет существующую
                        val success = viewModel.saveEntry(title, body, existingFileName)
                        if (success) {
                            finish()
                        } else {
                            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEntryScreen(
    initialTitle: String,
    initialBody: String,
    isEditing: Boolean,
    onSave: (title: String, body: String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var body by remember { mutableStateOf(initialBody) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Редактировать" else "Новая запись")
                },
                navigationIcon = {
                    // Методичка: кнопка «Назад»
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    // Методичка: кнопка «Сохранить» (галочка в TopAppBar)
                    IconButton(
                        onClick = { onSave(title, body) },
                        enabled = body.isNotBlank() // сохраняем только если есть текст
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Сохранить")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Методичка: «Поле ввода для заголовка (опционально)»
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок (опционально)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Методичка: «большое поле для текста заметки» — многострочный TextField
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Ваша запись...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp),
                minLines = 10,
                maxLines = Int.MAX_VALUE
            )
        }
    }
}
