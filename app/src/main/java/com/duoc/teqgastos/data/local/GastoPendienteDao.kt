package com.duoc.teqgastos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GastoPendienteDao {

    @Insert
    suspend fun insertar(gasto: GastoPendiente)

    @Query("SELECT * FROM gastos_pendientes ORDER BY idLocal ASC")
    suspend fun obtenerTodos(): List<GastoPendiente>

    @Query("SELECT COUNT(*) FROM gastos_pendientes")
    suspend fun contar(): Int

    @Delete
    suspend fun eliminar(gasto: GastoPendiente)
}
