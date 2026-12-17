package com.example.zarorvecinos.network

import com.example.zarorvecinos.model.LoginRequest
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio Spring Boot (carpeta backend/). */
interface BackendApiService {

    // --- Usuarios ---
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    // --- CRUD Reservas ---
    @GET("api/reservas")
    suspend fun obtenerReservas(): List<Reserva>

    @POST("api/reservas")
    suspend fun crearReserva(@Body reserva: Reserva): Reserva

    @PUT("api/reservas/{id}")
    suspend fun actualizarReserva(@Path("id") id: Int, @Body reserva: Reserva): Reserva

    @DELETE("api/reservas/{id}")
    suspend fun eliminarReserva(@Path("id") id: Int): Response<Unit>

    // --- CRUD Movimientos (Finanzas) ---
    @GET("api/movimientos")
    suspend fun obtenerMovimientos(): List<Movimiento>

    @POST("api/movimientos")
    suspend fun crearMovimiento(@Body movimiento: Movimiento): Movimiento

    @PUT("api/movimientos/{id}")
    suspend fun actualizarMovimiento(@Path("id") id: Int, @Body movimiento: Movimiento): Movimiento

    @DELETE("api/movimientos/{id}")
    suspend fun eliminarMovimiento(@Path("id") id: Int): Response<Unit>
}
