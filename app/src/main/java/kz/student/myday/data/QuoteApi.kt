package kz.student.myday.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/** Описание запроса к серверу (ЛР 8). Ответ: [{"q":"текст","a":"автор"}] */
interface QuoteApi {
    @GET("api/random")
    suspend fun random(): List<Quote>
}

/** Retrofit создаётся один раз и переиспользуется. */
object Network {
    val api: QuoteApi = Retrofit.Builder()
        .baseUrl("https://zenquotes.io/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(QuoteApi::class.java)
}
