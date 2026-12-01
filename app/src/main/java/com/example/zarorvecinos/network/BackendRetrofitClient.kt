package com.example.zarorvecinos.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Usuario que inició sesión. Su id viaja en cada petición para que el backend revise su perfil. */
object SesionActual {
    @Volatile var usuarioId: Int? = null
}

object BackendRetrofitClient {
    // 10.0.2.2 es la IP con la que el emulador de Android llega al localhost del computador.
    // En un teléfono físico, reemplazar por la IP local del computador que ejecuta el backend.
    private const val BASE_URL = "http://192.168.82.136:8080/"

    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val id = SesionActual.usuarioId
            val request = if (id == null) chain.request()
                else chain.request().newBuilder().header("X-Usuario-Id", id.toString()).build()
            chain.proceed(request)
        }
        .build()

    val api: BackendApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackendApiService::class.java)
    }
}
