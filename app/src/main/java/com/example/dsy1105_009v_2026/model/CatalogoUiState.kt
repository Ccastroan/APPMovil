package com.example.dsy1105_009v_2026.model

data class CatalogoUiState(
    val servicios: List<Servicio> = emptyList(),
    val cargando: Boolean = true,
    val desdeApi: Boolean = false
)
