package com.example.dsy1105_009v_2026.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_009v_2026.data.SolicitudDatabase
import com.example.dsy1105_009v_2026.model.AccionSolicitud
import com.example.dsy1105_009v_2026.model.DetalleUiState
import com.example.dsy1105_009v_2026.model.EstadoSolicitud
import com.example.dsy1105_009v_2026.model.FiltrosUiState
import com.example.dsy1105_009v_2026.model.HistorialEntity
import com.example.dsy1105_009v_2026.model.Prioridad
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import com.example.dsy1105_009v_2026.model.UsuarioEntity
import com.example.dsy1105_009v_2026.repository.AuthRepository
import com.example.dsy1105_009v_2026.repository.SolicitudRepository
import com.example.dsy1105_009v_2026.util.Notificador
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GestionViewModel(app: Application) : AndroidViewModel(app) {

    private val db = SolicitudDatabase.getDatabase(app)
    private val repo = SolicitudRepository(db.solicitudDao(), db.historialDao())
    private val auth = AuthRepository(db.usuarioDao())

    private val _filtros = MutableStateFlow(FiltrosUiState())
    val filtros: StateFlow<FiltrosUiState> = _filtros

    private val _detalle = MutableStateFlow(DetalleUiState())
    val detalle: StateFlow<DetalleUiState> = _detalle

    val tecnicos: Flow<List<UsuarioEntity>> = auth.tecnicos()

    fun solicitudesPara(rol: Rol, usuario: String): Flow<List<SolicitudEntity>> = when (rol) {
        Rol.CLIENTE -> repo.observarPorCliente(usuario)
        Rol.ADMIN -> repo.observarTodas()
        Rol.TECNICO -> repo.observarAsignadas(usuario)
    }

    fun solicitud(id: Int): Flow<SolicitudEntity?> = repo.observarPorId(id)

    fun historial(id: Int): Flow<List<HistorialEntity>> = repo.historialDe(id)

    fun onFiltroEstado(valor: EstadoSolicitud?) {
        _filtros.update { it.copy(estado = valor) }
    }

    fun onFiltroPrioridad(valor: Prioridad?) {
        _filtros.update { it.copy(prioridad = valor) }
    }

    fun onBusqueda(valor: String) {
        _filtros.update { it.copy(busqueda = valor) }
    }

    fun aplicarFiltros(lista: List<SolicitudEntity>, filtros: FiltrosUiState): List<SolicitudEntity> {
        val texto = filtros.busqueda.trim()
        return lista.filter { solicitud ->
            (filtros.estado == null || solicitud.estado == filtros.estado) &&
                    (filtros.prioridad == null || solicitud.prioridad == filtros.prioridad) &&
                    (texto.isEmpty() || listOf(
                        solicitud.codigo,
                        solicitud.titulo,
                        solicitud.cliente,
                        solicitud.responsable.orEmpty()
                    ).any { it.contains(texto, ignoreCase = true) })
        }
    }

    fun resumenPorEstado(lista: List<SolicitudEntity>): Map<EstadoSolicitud, Int> =
        lista.groupingBy { it.estado }.eachCount()

    fun abrirDetalle(solicitud: SolicitudEntity) {
        _detalle.value = DetalleUiState(
            prioridad = solicitud.prioridad,
            tecnico = solicitud.responsable
        )
    }

    fun onPrioridadChange(valor: Prioridad) {
        _detalle.update { it.copy(prioridad = valor, errorAsignacion = null) }
    }

    fun onTecnicoChange(valor: String) {
        _detalle.update { it.copy(tecnico = valor, errorAsignacion = null) }
    }

    fun asignar(solicitud: SolicitudEntity, usuario: String) {
        val actual = _detalle.value
        val prioridad = actual.prioridad
        val tecnico = actual.tecnico
        if (prioridad == null || tecnico == null) {
            _detalle.update { it.copy(errorAsignacion = "Elige una prioridad y un técnico") }
            return
        }
        viewModelScope.launch {
            repo.asignar(solicitud, prioridad, tecnico, usuario)
            notificar(solicitud.codigo, "Asignada a $tecnico con prioridad ${prioridad.etiqueta}")
        }
    }

    fun elegirAccion(solicitud: SolicitudEntity, accion: AccionSolicitud, usuario: String) {
        if (accion.pideComentario) {
            _detalle.update {
                it.copy(accionPendiente = accion, comentario = "", errorComentario = null)
            }
        } else {
            ejecutar(solicitud, accion, null, usuario)
        }
    }

    fun onComentarioChange(valor: String) {
        _detalle.update { it.copy(comentario = valor, errorComentario = null) }
    }

    fun cancelarAccion() {
        _detalle.update { it.copy(accionPendiente = null, comentario = "", errorComentario = null) }
    }

    fun confirmarAccion(solicitud: SolicitudEntity, usuario: String) {
        val actual = _detalle.value
        val accion = actual.accionPendiente ?: return
        val comentario = actual.comentario.trim()
        if (comentario.length < 5) {
            _detalle.update { it.copy(errorComentario = "Escribe al menos 5 caracteres") }
            return
        }
        ejecutar(solicitud, accion, comentario, usuario)
        cancelarAccion()
    }

    private fun ejecutar(
        solicitud: SolicitudEntity,
        accion: AccionSolicitud,
        comentario: String?,
        usuario: String
    ) {
        viewModelScope.launch {
            repo.ejecutar(solicitud, accion, comentario, usuario)
            notificar(solicitud.codigo, "${accion.etiqueta}: ${accion.destino(solicitud).etiqueta}")
        }
    }

    private fun notificar(codigo: String, texto: String) {
        Notificador.mostrar(getApplication(), "$codigo actualizada", texto)
    }
}
