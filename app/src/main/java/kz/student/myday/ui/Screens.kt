package kz.student.myday.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.student.myday.data.PhotoNote

// ============================================================
// Главная: цитата дня и сводка по делам и привычкам
// ============================================================
@Composable
fun HomeScreen(home: HomeViewModel, tasksVm: TasksViewModel, habitsVm: HabitsViewModel) {
    val quote by home.quote.collectAsStateWithLifecycle()
    val tasks by tasksVm.tasks.collectAsStateWithLifecycle()
    val habits by habitsVm.habits.collectAsStateWithLifecycle()

    val openTasks = tasks.count { !it.done }
    val doneHabits = habits.count { HabitsViewModel.isDoneToday(it) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Мой день", style = MaterialTheme.typography.headlineMedium)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Цитата дня", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                when (val q = quote) {
                    QuoteState.Loading -> CircularProgressIndicator()
                    is QuoteState.Success -> {
                        Text("«${q.quote.text}»", fontStyle = FontStyle.Italic)
                        Text("— ${q.quote.author}", style = MaterialTheme.typography.bodySmall)
                    }
                    is QuoteState.Error -> {
                        Text(q.message, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = home::loadQuote) { Text("Повторить") }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Невыполненных задач: $openTasks", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Text("Привычки сегодня: $doneHabits из ${habits.size}", style = MaterialTheme.typography.titleMedium)
                if (habits.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { doneHabits.toFloat() / habits.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// ============================================================
// Список дел (ЛР 5)
// ============================================================
@Composable
fun TasksScreen(vm: TasksViewModel) {
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Дела", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Новая задача") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.add(text); text = "" }) { Text("Добавить") }
        }
        Spacer(Modifier.height(8.dp))

        if (tasks.isEmpty()) {
            Text("Задач пока нет", Modifier.padding(top = 24.dp))
        }
        LazyColumn {
            items(tasks, key = { it.id }) { task ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = task.done, onCheckedChange = { vm.toggle(task.id) })
                    Text(
                        task.title,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (task.done) TextDecoration.LineThrough else null
                    )
                    IconButton(onClick = { vm.delete(task.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить")
                    }
                }
            }
        }
    }
}

// ============================================================
// Привычки (ЛР 4)
// ============================================================
@Composable
fun HabitsScreen(vm: HabitsViewModel) {
    val habits by vm.habits.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Привычки", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Новая привычка") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.add(text); text = "" }) { Text("Добавить") }
        }
        Spacer(Modifier.height(8.dp))

        if (habits.isEmpty()) {
            Text("Добавьте первую привычку, например «Пить воду»", Modifier.padding(top = 24.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(habits, key = { it.id }) { habit ->
                val doneToday = HabitsViewModel.isDoneToday(habit)
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleMedium)
                            Text("Дней подряд: ${HabitsViewModel.currentStreak(habit)}")
                        }
                        FilledTonalButton(onClick = { vm.markDone(habit.id) }, enabled = !doneToday) {
                            Text(if (doneToday) "Готово ✓" else "Сделано")
                        }
                        IconButton(onClick = { vm.delete(habit.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// Фотозаметки (ЛР 9)
// ============================================================
@Composable
fun NotesScreen(vm: NotesViewModel) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var caption by rememberSaveable { mutableStateOf("") }

    // Камера: TakePicturePreview возвращает Bitmap или null, если пользователь нажал «Назад»
    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            vm.add(bitmap, caption)
            caption = ""
        } else {
            Toast.makeText(context, "Съёмка отменена", Toast.LENGTH_SHORT).show()
        }
    }

    // Запрос опасного разрешения CAMERA
    val requestPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) takePicture.launch(null)
        else Toast.makeText(
            context,
            "Без доступа к камере фото сделать нельзя. Разрешение можно выдать в настройках.",
            Toast.LENGTH_LONG
        ).show()
    }

    fun onCameraClick() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) takePicture.launch(null) else requestPermission.launch(Manifest.permission.CAMERA)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Фотозаметки", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("Подпись к фото") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = ::onCameraClick, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PhotoCamera, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Сделать фото")
        }
        Spacer(Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Text("Заметок пока нет", Modifier.padding(top = 24.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note -> NoteCard(note, onDelete = { vm.delete(note) }) }
        }
    }
}

@Composable
private fun NoteCard(note: PhotoNote, onDelete: () -> Unit) {
    // Картинку читаем из файла один раз и запоминаем
    val image = remember(note.filePath) {
        BitmapFactory.decodeFile(note.filePath)?.asImageBitmap()
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            if (image != null) {
                Image(
                    bitmap = image,
                    contentDescription = note.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )
            } else {
                Text("Файл снимка не найден", color = MaterialTheme.colorScheme.error)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(note.caption, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
        }
    }
}
