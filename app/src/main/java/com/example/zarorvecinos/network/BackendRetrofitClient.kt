package com.example.zarorvecinos.network

import android.os.Build
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Usuario que inició sesión. Su id viaja en cada petición para que el backend revise su perfil. */
object SesionActual {
    @Volatile var usuarioId: Int? = null
}

object BackendRetrofitClient {
    // 10.0.2.2 es la IP con la que el emulador de Android llega al localhost del computador.
    // En un teléfono físico se usa la IP local del computador que ejecuta el backend
    // (IP actual del PC: 192.168.1.90; si cambia la red, actualizar este valor).
    private val BASE_URL = if (esEmulador()) "http://10.0.2.2:8080/" else "http://192.168.82.136:8080/"

    private fun esEmulador() = Build.FINGERPRINT.startsWith("generic") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for")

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
