package com.example.kotlin_module5.task1

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// ── Цвета ────────────────────────────────────────────────────────────────────

private val Purple400  = Color(0xFF7F77DD)
private val Purple100  = Color(0xFFEEEDFE)
private val Purple800  = Color(0xFF3C3489)
private val BgScreen   = Color(0xFFF3F2FF)
private val CardBg     = Color.White
private val SubText    = Color(0xFF9E9E9E)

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
        containerColor = BgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Мой дневник",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (entries.isNotEmpty()) {
                            Text(
                                text = "${entries.size} ${pluralEntries(entries.size)}",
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
                onClick = onNewEntry,
                containerColor = Purple400,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Новая запись")
            }
        }
    ) { padding ->

        if (entries.isEmpty()) {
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
                        Text(text = "📓", fontSize = 32.sp)
                    }
                    Text(
                        text = "У вас пока нет записей",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Нажмите +, чтобы создать первую",
                        fontSize = 13.sp,
                        color = SubText
                    )
                }
            }
        } else {
            // ── Список записей ────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entries, key = { it.fileName }) { entry ->
                    Box {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onOpenEntry(entry.fileName) },
                                    onLongClick = { menuFor = entry.fileName }
                                ),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Purple100)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Purple100
                                        )
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {

                                    Text(
                                        text = entry.title.ifEmpty { "Без заголовка" },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.height(3.dp))

                                    Text(
                                        text = entry.preview,
                                        fontSize = 13.sp,
                                        color = SubText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = entry.dateFormatted,
                                        fontSize = 11.sp,
                                        color = SubText.copy(alpha = 0.7f)
                                    )
                                }

                                IconButton(
                                    onClick = { menuFor = entry.fileName },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Меню",
                                        tint = SubText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = menuFor == entry.fileName,
                            onDismissRequest = { menuFor = null }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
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
                item { Spacer(Modifier.height(72.dp)) }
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
        containerColor = BgScreen,
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Новая запись" else "Редактировать") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Purple400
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
                            text = "Сохранить",
                            color = Purple400,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgScreen
                )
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
                placeholder = {
                    Text("Заголовок", color = SubText, fontSize = 14.sp)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple400,
                    unfocusedBorderColor = Purple100,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    cursorColor = Purple400
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                placeholder = {
                    Text("Ваша запись...", color = SubText, fontSize = 14.sp)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple400,
                    unfocusedBorderColor = Purple100,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    cursorColor = Purple400
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                )
            )

            Text(
                text = "${body.length} символов",
                fontSize = 11.sp,
                color = SubText,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

// ── Утилиты ──────────────────────────────────────────────────────────────────

private fun pluralEntries(count: Int): String = when {
    count % 100 in 11..19 -> "записей"
    count % 10 == 1       -> "запись"
    count % 10 in 2..4    -> "записи"
    else                  -> "записей"
}