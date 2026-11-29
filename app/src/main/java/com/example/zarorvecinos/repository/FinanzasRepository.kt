package com.example.zarorvecinos.repository

import com.example.zarorvecinos.local.MovimientoDao
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.network.BackendApiService
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/** El servidor es la fuente de verdad; Room guarda la última copia recibida para mostrarla. */
class FinanzasRepository(private val dao: MovimientoDao, private val api: BackendApiService) {
    val movimientos = dao.movimientos().map { lista -> lista.map { it.aModelo() } }
    suspend fun sincronizar() = dao.reemplazar(api.obtenerMovimientos().map { it.aEntidad() })
    suspend fun guardar(movimiento: Movimiento) {
        if (movimiento.id == 0) {
            api.crearMovimiento(movimiento)
            dao.borrarBorradorFinanzas()
        } else {
            api.actualizarMovimiento(movimiento.id, movimiento)
        }
        sincronizar()
    }
    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarMovimiento(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        sincronizar()
    }
}
