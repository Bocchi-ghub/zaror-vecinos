package com.example.zarorvecinos.repository

import android.content.Context
import com.example.zarorvecinos.local.ZarorDatabase
import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.network.BackendApiService
import com.example.zarorvecinos.network.BackendRetrofitClient

/** Fachada de compatibilidad: conserva el contrato que ya utiliza el ViewModel. */
class ZarorRepository(
    private val reservasRepo: ReservaRepository,
    private val finanzasRepo: FinanzasRepository,
    private val borradoresRepo: BorradorRepository
) {
    constructor(context: Context) : this(ZarorDatabase.obtener(context), BackendRetrofitClient.api)
    private constructor(db: ZarorDatabase, api: BackendApiService) : this(
        ReservaRepository(db.reservaDao(), api), FinanzasRepository(db.movimientoDao(), api), BorradorRepository(db.borradorDao())
    )
    val reservas = reservasRepo.reservas
    val movimientos = finanzasRepo.movimientos
    val borradores = borradoresRepo.borradores
    /** Devuelve las reservas que cambiaron de estado desde la última sincronización. */
    suspend fun sincronizar(): List<Reserva> { val cambios = reservasRepo.sincronizar(); finanzasRepo.sincronizar(); return cambios }
    suspend fun guardar(r: Reserva) = reservasRepo.guardar(r)
    suspend fun guardar(m: Movimiento) = finanzasRepo.guardar(m)
    suspend fun guardar(b: Borrador) = borradoresRepo.guardar(b)
    suspend fun cambiarEstado(r: Reserva, estado: String) = reservasRepo.cambiarEstado(r, estado)
    suspend fun eliminarReserva(id: Int) = reservasRepo.eliminar(id)
    suspend fun eliminarMovimiento(id: Int) = finanzasRepo.eliminar(id)
    suspend fun leer(tipo: String) = borradoresRepo.leer(tipo)
    suspend fun descartar(tipo: String) = borradoresRepo.descartar(tipo)
}
