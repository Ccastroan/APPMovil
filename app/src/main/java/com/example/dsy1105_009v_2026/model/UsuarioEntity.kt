package com.example.dsy1105_009v_2026.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val username: String,
    val nombre: String,
    val clave: String,
    val rol: Rol
)
