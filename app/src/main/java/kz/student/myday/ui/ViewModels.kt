package kz.student.myday.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.student.myday.data.Habit
import kz.student.myday.data.Network
import kz.student.myday.data.PhotoNote
import kz.student.myday.data.Quote
import kz.student.myday.data.Repository
import kz.student.myday.data.Task

/*
 * ViewModel хранит состояние экрана и всю логику (ЛР 10).
 * Экран только показывает StateFlow и вызывает методы ViewModel.
 * ViewModel переживает поворот экрана, поэтому данные не теряются.
 */

// ===================== Список дел =====================
class TasksViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository.get(app)

    private val _tasks = MutableStateFlow(repo.loadTasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    fun add(title: String) {
        if (title.isBlank()) return
        change { it + Task(id = System.currentTimeMillis(), title = title.trim()) }
    }

    fun toggle(id: Long) = change { list ->
        list.map { if (it.id == id) it.copy(done = !it.done) else it }
    }

    fun delete(id: Long) = change { list -> list.filterNot { it.id == id } }

    /** Меняем список и сразу сохраняем его. */
    private fun change(block: (List<Task>) -> List<Task>) {
        _tasks.update(block)
        repo.saveTasks(_tasks.value)
    }
}

// ===================== Привычки =====================
class HabitsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository.get(app)

    private val _habits = MutableStateFlow(repo.loadHabits())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    fun add(name: String) {
        if (name.isBlank()) return
        change { it + Habit(id = System.currentTimeMillis(), name = name.trim()) }
    }

    /**
     * Отметить «сделано сегодня».
     * Вчера тоже было сделано → серия +1. Был пропуск → серия начинается с 1.
     */
    fun markDone(id: Long) {
        val today = Repository.today()
        change { list ->
            list.map { h ->
                when {
                    h.id != id -> h
                    h.lastDoneDay == today -> h // уже отмечено сегодня
                    h.lastDoneDay == today - 1 -> h.copy(streak = h.streak + 1, lastDoneDay = today)
                    else -> h.copy(streak = 1, lastDoneDay = today)
                }
            }
        }
    }

    fun delete(id: Long) = change { list -> list.filterNot { it.id == id } }

    private fun change(block: (List<Habit>) -> List<Habit>) {
        _habits.update(block)
        repo.saveHabits(_habits.value)
    }

    companion object {
        fun isDoneToday(h: Habit) = h.lastDoneDay == Repository.today()

        /** Серия, которую видит пользователь: если пропущен вчерашний день, серия сгорела. */
        fun currentStreak(h: Habit) =
            if (h.lastDoneDay >= Repository.today() - 1) h.streak else 0
    }
}

// ===================== Фотозаметки =====================
class NotesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository.get(app)

    private val _notes = MutableStateFlow(repo.loadNotes())
    val notes: StateFlow<List<PhotoNote>> = _notes.asStateFlow()

    /** Запись файла — долгая операция, поэтому выполняется в фоновом потоке. */
    fun add(bitmap: Bitmap, caption: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = repo.savePhoto(bitmap)
            val note = PhotoNote(
                id = System.currentTimeMillis(),
                caption = caption.ifBlank { "Без подписи" },
                filePath = path
            )
            _notes.update { listOf(note) + it } // новые сверху
            repo.saveNotes(_notes.value)
        }
    }

    fun delete(note: PhotoNote) {
        repo.deletePhoto(note.filePath)
        _notes.update { list -> list.filterNot { it.id == note.id } }
        repo.saveNotes(_notes.value)
    }
}

// ===================== Цитата дня =====================
sealed interface QuoteState {
    data object Loading : QuoteState
    data class Success(val quote: Quote) : QuoteState
    data class Error(val message: String) : QuoteState
}

class HomeViewModel : ViewModel() {
    private val _quote = MutableStateFlow<QuoteState>(QuoteState.Loading)
    val quote: StateFlow<QuoteState> = _quote.asStateFlow()

    init {
        loadQuote()
    }

    /** Сетевой запрос может не пройти в любой момент — ошибку показываем, а не падаем. */
    fun loadQuote() {
        _quote.value = QuoteState.Loading
        viewModelScope.launch {
            _quote.value = try {
                val quote = Network.api.random().first()
                QuoteState.Success(quote)
            } catch (e: Exception) {
                QuoteState.Error("Не удалось загрузить цитату. Проверьте интернет.")
            }
        }
    }
}
