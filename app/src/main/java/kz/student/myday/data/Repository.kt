package kz.student.myday.data

import android.content.Context
import android.graphics.Bitmap
import com.google.gson.Gson
import java.io.File
import java.util.TimeZone

/**
 * Репозиторий — единственное место, где приложение читает и пишет данные.
 * Списки хранятся в SharedPreferences в виде строки JSON (ЛР 7).
 * ViewModel не знает, КАК хранятся данные, она только вызывает методы репозитория.
 */
class Repository private constructor(private val context: Context) {

    private val prefs = context.getSharedPreferences("my_day", Context.MODE_PRIVATE)
    private val gson = Gson()

    // ---------- Задачи ----------
    fun loadTasks(): List<Task> = load(KEY_TASKS, Array<Task>::class.java)
    fun saveTasks(list: List<Task>) = save(KEY_TASKS, list)

    // ---------- Привычки ----------
    fun loadHabits(): List<Habit> = load(KEY_HABITS, Array<Habit>::class.java)
    fun saveHabits(list: List<Habit>) = save(KEY_HABITS, list)

    // ---------- Фотозаметки ----------
    fun loadNotes(): List<PhotoNote> = load(KEY_NOTES, Array<PhotoNote>::class.java)
    fun saveNotes(list: List<PhotoNote>) = save(KEY_NOTES, list)

    /** Сохраняет снимок в папку приложения и возвращает путь к файлу. */
    fun savePhoto(bitmap: Bitmap): String {
        val file = File(context.filesDir, "photo_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file.absolutePath
    }

    fun deletePhoto(path: String) {
        File(path).delete()
    }

    // ---------- Общие функции ----------
    private fun <T> load(key: String, type: Class<Array<T>>): List<T> {
        val json = prefs.getString(key, null) ?: return emptyList()
        return try {
            gson.fromJson(json, type).toList()
        } catch (e: Exception) {
            emptyList() // повреждённые данные не должны ронять приложение
        }
    }

    private fun save(key: String, list: List<Any>) {
        prefs.edit().putString(key, gson.toJson(list)).apply()
    }

    companion object {
        private const val KEY_TASKS = "tasks"
        private const val KEY_HABITS = "habits"
        private const val KEY_NOTES = "notes"

        @Volatile
        private var instance: Repository? = null

        /** Один репозиторий на всё приложение. */
        fun get(context: Context): Repository =
            instance ?: synchronized(this) {
                instance ?: Repository(context.applicationContext).also { instance = it }
            }

        /** Номер текущего дня с 1970 года с учётом часового пояса телефона. */
        fun today(): Long {
            val now = System.currentTimeMillis()
            return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
        }
    }
}
