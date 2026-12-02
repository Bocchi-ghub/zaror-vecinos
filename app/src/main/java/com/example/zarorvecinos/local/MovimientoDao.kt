package com.example.zarorvecinos.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MovimientoDao {
    @Query("SELECT * FROM movimientos ORDER BY fecha DESC, id DESC")
    abstract fun movimientos(): Flow<List<MovimientoEntity>>
    @Query("DELETE FROM movimientos")
    abstract suspend fun borrarTodos()
    @Insert abstract suspend fun insertarTodos(movimientos: List<MovimientoEntity>)
    @Query("DELETE FROM borradores WHERE tipo = 'FINANZAS'")
    abstract suspend fun borrarBorradorFinanzas()
    /** Reemplaza la copia local con los movimientos recibidos del servidor. */
    @Transaction
    open suspend fun reemplazar(movimientos: List<MovimientoEntity>) {
        borrarTodos()
        insertarTodos(movimientos)
    }
}
