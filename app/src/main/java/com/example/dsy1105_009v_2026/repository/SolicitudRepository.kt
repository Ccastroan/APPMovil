package com.example.dsy1105_009v_2026.repository

import com.example.dsy1105_009v_2026.data.HistorialDao
import com.example.dsy1105_009v_2026.data.SolicitudDao
import com.example.dsy1105_009v_2026.model.AccionSolicitud
import com.example.dsy1105_009v_2026.model.EstadoSolicitud
import com.example.dsy1105_009v_2026.model.HistorialEntity
import com.example.dsy1105_009v_2026.model.Prioridad
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import kotlinx.coroutines.flow.Flow

class SolicitudRepository(
    private val dao: SolicitudDao,
    private val historialDao: HistorialDao
) {

    fun observarPorCliente(cliente: String): Flow<List<SolicitudEntity>> =
        dao.observarPorCliente(cliente)

    fun observarTodas(): Flow<List<SolicitudEntity>> = dao.observarTodas()

    fun observarAsignadas(tecnico: String): Flow<List<SolicitudEntity>> =
        dao.observarPorResponsable(tecnico)

    fun observarPorId(id: Int): Flow<SolicitudEntity?> = dao.observarPorId(id)

    fun historialDe(id: Int): Flow<List<HistorialEntity>> = historialDao.observarPorSolicitud(id)

    suspend fun guardar(solicitud: SolicitudEntity): SolicitudEntity {
        val id = dao.insertar(solicitud).toInt()
        historialDao.insertar(
            HistorialEntity(
                solicitudId = id,
                estadoAnterior = null,
                estadoNuevo = solicitud.estado,
                accion = "Solicitud creada",
                usuario = solicitud.cliente,
                rol = Rol.CLIENTE
            )
        )
        return solicitud.copy(id = id)
    }

    suspend fun buscarPorId(id: Int, cliente: String?): SolicitudEntity? =
        dao.obtenerPorId(id, cliente)

    suspend fun ejecutar(
        solicitud: SolicitudEntity,
        accion: AccionSolicitud,
        comentario: String?,
        usuario: String
    ) {
        registrar(
            actualizada = solicitud.copy(estado = accion.destino(solicitud)),
            estadoAnterior = solicitud.estado,
            accion = accion.etiqueta,
            comentario = comentario,
            usuario = usuario,
            rol = accion.rol
        )
    }

    suspend fun asignar(
        solicitud: SolicitudEntity,
        prioridad: Prioridad,
        tecnico: String,
        usuario: String
    ) {
        val accion = if (solicitud.responsable == null) "Asignada" else "Reasignada"
        registrar(
            actualizada = solicitud.copy(
                prioridad = prioridad,
                responsable = tecnico,
                estado = EstadoSolicitud.ASIGNADA
            ),
            estadoAnterior = solicitud.estado,
            accion = "$accion a $tecnico con prioridad ${prioridad.etiqueta}",
            comentario = null,
            usuario = usuario,
            rol = Rol.ADMIN
        )
    }

    private suspend fun registrar(
        actualizada: SolicitudEntity,
        estadoAnterior: EstadoSolicitud,
        accion: String,
        comentario: String?,
        usuario: String,
        rol: Rol
    ) {
        dao.actualizar(actualizada.copy(actualizadaEn = System.currentTimeMillis()))
        historialDao.insertar(
            HistorialEntity(
                solicitudId = actualizada.id,
                estadoAnterior = estadoAnterior,
                estadoNuevo = actualizada.estado,
                accion = accion,
                comentario = comentario?.takeIf { it.isNotBlank() },
                usuario = usuario,
                rol = rol
            )
        )
    }
}
