package com.example.dsy1105_009v_2026.model

data class DetalleUiState(
    val prioridad: Prioridad? = null,
    val tecnico: String? = null,
    val errorAsignacion: String? = null,
    val accionPendiente: AccionSolicitud? = null,
    val comentario: String = "",
    val errorComentario: String? = null
)
