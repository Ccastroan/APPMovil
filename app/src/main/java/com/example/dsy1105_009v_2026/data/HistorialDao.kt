package com.example.dsy1105_009v_2026.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.dsy1105_009v_2026.model.HistorialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {

    @Insert
    suspend fun insertar(evento: HistorialEntity)

    @Query("SELECT * FROM historial WHERE solicitudId = :solicitudId ORDER BY fecha ASC, id ASC")
    fun observarPorSolicitud(solicitudId: Int): Flow<List<HistorialEntity>>
}
