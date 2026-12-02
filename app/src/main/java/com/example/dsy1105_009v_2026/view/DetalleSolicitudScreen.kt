package com.example.dsy1105_009v_2026.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dsy1105_009v_2026.model.AccionSolicitud
import com.example.dsy1105_009v_2026.model.DetalleUiState
import com.example.dsy1105_009v_2026.model.HistorialEntity
import com.example.dsy1105_009v_2026.model.Prioridad
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import com.example.dsy1105_009v_2026.model.UsuarioEntity
import com.example.dsy1105_009v_2026.util.WhatsApp
import com.example.dsy1105_009v_2026.util.comoFechaHora
import com.example.dsy1105_009v_2026.viewmodel.GestionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSolicitudScreen(
    id: Int,
    rol: Rol,
    username: String,
    navController: NavController,
    viewModel: GestionViewModel
) {
    val context = LocalContext.current
    val flujoSolicitud = remember(id) { viewModel.solicitud(id) }
    val flujoHistorial = remember(id) { viewModel.historial(id) }
    val solicitud by flujoSolicitud.collectAsState(initial = null)
    val historial by flujoHistorial.collectAsState(initial = emptyList())
    val tecnicos by viewModel.tecnicos.collectAsState(initial = emptyList())
    val detalle by viewModel.detalle.collectAsState()
    val actual = solicitud

    LaunchedEffect(actual?.id) {
        if (actual != null) viewModel.abrirDetalle(actual)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(actual?.codigo ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (actual == null) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DatosSolicitud(actual)

                if (rol == Rol.CLIENTE) {
                    OutlinedButton(
                        onClick = { WhatsApp.compartir(context, actual) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Compartir por WhatsApp")
                    }
                }

                if (AccionSolicitud.puedeAsignar(rol, actual)) {
                    PanelAsignacion(
                        solicitud = actual,
                        detalle = detalle,
                        tecnicos = tecnicos,
                        onPrioridad = viewModel::onPrioridadChange,
                        onTecnico = viewModel::onTecnicoChange,
                        onAsignar = { viewModel.asignar(actual, username) }
                    )
                }

                val acciones = AccionSolicitud.disponibles(rol, actual)
                if (acciones.isNotEmpty()) {
                    Text("Acciones", style = MaterialTheme.typography.titleMedium)
                    acciones.forEach { accion ->
                        if (accion == AccionSolicitud.CANCELAR) {
                            OutlinedButton(
                                onClick = { viewModel.elegirAccion(actual, accion, username) },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(accion.etiqueta)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.elegirAccion(actual, accion, username) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(accion.etiqueta)
                            }
                        }
                    }
                } else if (!AccionSolicitud.puedeAsignar(rol, actual)) {
                    Text(
                        "No hay acciones disponibles para tu perfil en este estado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Historial", style = MaterialTheme.typography.titleMedium)
                }
                Column(
                    modifier = Modifier.animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    historial.forEach { evento -> EventoHistorial(evento) }
                }
            }

            detalle.accionPendiente?.let { accion ->
                AlertDialog(
                    onDismissRequest = viewModel::cancelarAccion,
                    title = { Text(accion.etiqueta) },
                    text = {
                        OutlinedTextField(
                            value = detalle.comentario,
                            onValueChange = viewModel::onComentarioChange,
                            label = { Text("Comentario") },
                            minLines = 3,
                            isError = detalle.errorComentario != null,
                            supportingText = {
                                detalle.errorComentario?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.confirmarAccion(actual, username) }) {
                            Text("Guardar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = viewModel::cancelarAccion) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DatosSolicitud(solicitud: SolicitudEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = solicitud.titulo,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                EstadoChip(solicitud.estado)
            }
            Text(solicitud.descripcion, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(4.dp))
            Text("Categoría: ${solicitud.categoria.etiqueta}")
            Text("Servicio: ${solicitud.servicio}")
            Text("Cliente: ${solicitud.cliente}")
            Text("Prioridad: ${solicitud.prioridad?.etiqueta ?: "Sin definir"}")
            Text("Responsable: ${solicitud.responsable ?: "Sin asignar"}")
            Text("Creada: ${solicitud.creadaEn.comoFechaHora()}")
            Text("Última actualización: ${solicitud.actualizadaEn.comoFechaHora()}")
            if (solicitud.atrasada) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Atrasada", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun PanelAsignacion(
    solicitud: SolicitudEntity,
    detalle: DetalleUiState,
    tecnicos: List<UsuarioEntity>,
    onPrioridad: (Prioridad) -> Unit,
    onTecnico: (String) -> Unit,
    onAsignar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Clasificar y asignar", style = MaterialTheme.typography.titleMedium)
            Text("Prioridad")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Prioridad.entries) { prioridad ->
                    FilterChip(
                        selected = detalle.prioridad == prioridad,
                        onClick = { onPrioridad(prioridad) },
                        label = { Text(prioridad.etiqueta) }
                    )
                }
            }
            Text("Técnico")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tecnicos) { tecnico ->
                    FilterChip(
                        selected = detalle.tecnico == tecnico.username,
                        onClick = { onTecnico(tecnico.username) },
                        label = { Text(tecnico.username) }
                    )
                }
            }
            AnimatedVisibility(visible = detalle.errorAsignacion != null) {
                Text(
                    text = detalle.errorAsignacion ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = onAsignar, modifier = Modifier.fillMaxWidth()) {
                Text(if (solicitud.responsable == null) "Asignar" else "Reasignar")
            }
        }
    }
}

@Composable
private fun EventoHistorial(evento: HistorialEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(evento.fecha.comoFechaHora(), style = MaterialTheme.typography.labelSmall)
            Text(evento.accion, fontWeight = FontWeight.Bold)
            Text(
                evento.estadoAnterior?.let { "${it.etiqueta} → ${evento.estadoNuevo.etiqueta}" }
                    ?: evento.estadoNuevo.etiqueta
            )
            evento.comentario?.let { Text("\"$it\"", style = MaterialTheme.typography.bodyMedium) }
            Text(
                "${evento.usuario} (${evento.rol.etiqueta})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
