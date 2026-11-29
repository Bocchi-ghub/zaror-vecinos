package com.example.zarorvecinos.repository

import com.example.zarorvecinos.local.ReservaDao
import com.example.zarorvecinos.model.ConflictoReserva
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.network.BackendApiService
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/** El servidor es la fuente de verdad; Room guarda la última copia recibida para mostrarla. */
class ReservaRepository(private val dao: ReservaDao, private val api: BackendApiService) {
    val reservas = dao.reservas().map { lista -> lista.map { it.aModelo() } }
    /** Descarga las reservas y devuelve las que cambiaron de estado respecto a la copia local (para avisar). */
    suspend fun sincronizar(): List<Reserva> {
        val antes = dao.actuales().associate { it.id to it.estado }
        val nuevas = api.obtenerReservas()
        dao.reemplazar(nuevas.map { it.aEntidad() })
        return nuevas.filter { r -> antes[r.id]?.let { it != r.estado } ?: false }
    }
    suspend fun guardar(reserva: Reserva) {
        try {
            if (reserva.id == 0) api.crearReserva(reserva) else api.actualizarReserva(reserva.id, reserva)
        } catch (e: HttpException) {
            throw if (e.code() == 409) ConflictoReserva() else e
        }
        if (reserva.id == 0) dao.borrarBorradorReserva()
        sincronizar()
    }
    suspend fun cambiarEstado(reserva: Reserva, estado: String) {
        api.actualizarReserva(reserva.id, reserva.copy(estado = estado))
        sincronizar()
    }
    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarReserva(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        sincronizar()
    }
}
