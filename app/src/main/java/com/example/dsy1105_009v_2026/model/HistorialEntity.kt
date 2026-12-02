package com.example.dsy1105_009v_2026.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "historial")
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitudId: Int,
    val estadoAnterior: EstadoSolicitud?,
    val estadoNuevo: EstadoSolicitud,
    val accion: String,
    val comentario: String? = null,
    val usuario: String,
    val rol: Rol,
    val evidencia: String? = null,
    val fecha: Long = System.currentTimeMillis()
)
