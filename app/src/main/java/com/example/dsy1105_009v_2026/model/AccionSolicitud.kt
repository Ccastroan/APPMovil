package com.example.dsy1105_009v_2026.model

import com.example.dsy1105_009v_2026.model.EstadoSolicitud.ASIGNADA
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.CANCELADA
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.CERRADA
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.EN_PROCESO
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.EN_REVISION
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.PENDIENTE_INFORMACION
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.RECIBIDA
import com.example.dsy1105_009v_2026.model.EstadoSolicitud.RESUELTA

enum class AccionSolicitud(
    val etiqueta: String,
    val rol: Rol,
    val desde: Set<EstadoSolicitud>,
    val pideComentario: Boolean
) {
    REVISAR("Tomar en revisión", Rol.ADMIN, setOf(RECIBIDA), false),
    PEDIR_INFO_ADMIN("Pedir información", Rol.ADMIN, setOf(RECIBIDA, EN_REVISION), true),
    CERRAR("Cerrar solicitud", Rol.ADMIN, setOf(RESUELTA), false),
    CANCELAR(
        "Cancelar solicitud",
        Rol.ADMIN,
        setOf(RECIBIDA, EN_REVISION, PENDIENTE_INFORMACION, ASIGNADA, EN_PROCESO),
        true
    ),
    INICIAR("Iniciar trabajo", Rol.TECNICO, setOf(ASIGNADA), false),
    AVANCE("Registrar avance", Rol.TECNICO, setOf(EN_PROCESO), true),
    PEDIR_INFO_TECNICO("Pedir información", Rol.TECNICO, setOf(ASIGNADA, EN_PROCESO), true),
    RESOLVER("Proponer resolución", Rol.TECNICO, setOf(EN_PROCESO), true),
    RESPONDER("Responder información", Rol.CLIENTE, setOf(PENDIENTE_INFORMACION), true),
    CONFIRMAR("Confirmar resolución", Rol.CLIENTE, setOf(RESUELTA), false),
    REABRIR("Solicitar reapertura", Rol.CLIENTE, setOf(RESUELTA), true);

    fun destino(solicitud: SolicitudEntity): EstadoSolicitud = when (this) {
        REVISAR -> EN_REVISION
        PEDIR_INFO_ADMIN, PEDIR_INFO_TECNICO -> PENDIENTE_INFORMACION
        CERRAR, CONFIRMAR -> CERRADA
        CANCELAR -> CANCELADA
        INICIAR -> EN_PROCESO
        AVANCE -> solicitud.estado
        RESOLVER -> RESUELTA
        RESPONDER, REABRIR -> if (solicitud.responsable == null) EN_REVISION else EN_PROCESO
    }

    companion object {
        private val estadosAsignables = setOf(RECIBIDA, EN_REVISION, ASIGNADA, EN_PROCESO)

        fun disponibles(rol: Rol, solicitud: SolicitudEntity): List<AccionSolicitud> =
            entries.filter { it.rol == rol && solicitud.estado in it.desde }

        fun puedeAsignar(rol: Rol, solicitud: SolicitudEntity): Boolean =
            rol == Rol.ADMIN && solicitud.estado in estadosAsignables
    }
}
