package com.example.bai_2

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

/** Token chung của lớp do thầy cấp */
object ApiConfig {
    const val BASE_URL = "https://share.tryapps.store/"
    const val TOKEN = "TuanTruong-uth-student"
}

/** Body cho PATCH: chỉ gửi trường nào khác null */
data class TaskPatch(
    val done: Boolean? = null,
    val title: String? = null,
    val subtasks: List<SubTask>? = null
)

interface TaskApi {
    @GET("mock/teach/tasks")
    suspend fun getTasks(): List<TodoTask>

    @GET("mock/teach/tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): TodoTask

    @PATCH("mock/teach/tasks/{id}")
    suspend fun patchTask(@Path("id") id: Int, @Body body: TaskPatch): Response<Unit>

    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>
}

object ApiClient {
    val api: TaskApi by lazy {
        val authInterceptor = Interceptor { chain ->
            val req = chain.request().newBuilder()
                .header("Authorization", "Bearer ${ApiConfig.TOKEN}")
                .header("Accept", "application/json")
                .build()
            chain.proceed(req)
        }
        // BASIC: chỉ log dòng request/response
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TaskApi::class.java)
    }
}