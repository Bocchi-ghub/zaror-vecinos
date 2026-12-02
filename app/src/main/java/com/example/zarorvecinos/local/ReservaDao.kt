package com.example.zarorvecinos.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ReservaDao {
    @Query("SELECT * FROM reservas ORDER BY fecha DESC, horaInicio DESC")
    abstract fun reservas(): Flow<List<ReservaEntity>>
    @Query("SELECT * FROM reservas")
    abstract suspend fun actuales(): List<ReservaEntity>
    @Query("DELETE FROM reservas")
    abstract suspend fun borrarTodas()
    @Insert abstract suspend fun insertarTodas(reservas: List<ReservaEntity>)
    @Query("DELETE FROM borradores WHERE tipo = 'RESERVA'")
    abstract suspend fun borrarBorradorReserva()
    /** Reemplaza la copia local con las reservas recibidas del servidor. */
    @Transaction
    open suspend fun reemplazar(reservas: List<ReservaEntity>) {
        borrarTodas()
        insertarTodas(reservas)
    }
}
