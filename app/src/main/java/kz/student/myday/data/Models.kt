package kz.student.myday.data

import com.google.gson.annotations.SerializedName

/** Задача из списка дел. */
data class Task(
    val id: Long,
    val title: String,
    val done: Boolean = false
)

/**
 * Привычка.
 * streak — сколько дней подряд выполнена.
 * lastDoneDay — номер дня (см. Repository.today()), когда привычку отметили последний раз; -1 = ни разу.
 */
data class Habit(
    val id: Long,
    val name: String,
    val streak: Int = 0,
    val lastDoneDay: Long = -1
)

/** Фотозаметка: подпись и путь к файлу снимка во внутренней памяти приложения. */
data class PhotoNote(
    val id: Long,
    val caption: String,
    val filePath: String
)

/** Цитата из API zenquotes.io. Сервер присылает поля "q" (текст) и "a" (автор). */
data class Quote(
    @SerializedName("q") val text: String,
    @SerializedName("a") val author: String
)
