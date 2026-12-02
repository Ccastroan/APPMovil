package com.example.dsy1105_009v_2026.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dsy1105_009v_2026.model.EstadoSolicitud
import com.example.dsy1105_009v_2026.model.FiltrosUiState
import com.example.dsy1105_009v_2026.model.Prioridad
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import com.example.dsy1105_009v_2026.util.comoFechaHora
import com.example.dsy1105_009v_2026.viewmodel.GestionViewModel
import com.example.dsy1105_009v_2026.viewmodel.SolicitudViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSolicitudesScreen(
    username: String,
    rol: Rol,
    navController: NavController,
    viewModel: SolicitudViewModel,
    gestion: GestionViewModel
) {
    val flujo = remember(rol, username) { gestion.solicitudesPara(rol, username) }
    val solicitudes by flujo.collectAsState(initial = null)
    val filtros by gestion.filtros.collectAsState()
    val todas = solicitudes
    val lista = if (todas != null && rol == Rol.ADMIN) gestion.aplicarFiltros(todas, filtros) else todas

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (rol) {
                            Rol.CLIENTE -> "Mis solicitudes"
                            Rol.ADMIN -> "Todas las solicitudes"
                            Rol.TECNICO -> "Mis asignadas"
                        }
                    )
                },
                actions = {
                    if (rol == Rol.CLIENTE) {
                        IconButton(onClick = { navController.navigate("qr/$username") }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear QR")
                        }
                    }
                    TextButton(
                        onClick = {
                            navController.navigate("login") {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text("Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            if (rol == Rol.CLIENTE) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.limpiarFormulario()
                        navController.navigate("nueva/$username")
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nueva solicitud") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Hola, $username (${rol.etiqueta})",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (rol == Rol.ADMIN && todas != null) {
                PanelAdmin(todas, filtros, gestion)
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                lista == null -> CircularProgressIndicator()

                lista.isEmpty() -> Text(
                    when (rol) {
                        Rol.CLIENTE -> "Aún no tienes solicitudes. Pulsa «Nueva solicitud»."
                        Rol.ADMIN -> "No hay solicitudes con estos filtros."
                        Rol.TECNICO -> "No tienes solicitudes asignadas."
                    }
                )

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(lista, key = { it.id }) { solicitud ->
                        TarjetaSolicitud(
                            solicitud = solicitud,
                            mostrarCliente = rol != Rol.CLIENTE,
                            onClick = {
                                navController.navigate("detalle/${solicitud.id}/${rol.name}/$username")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelAdmin(
    todas: List<SolicitudEntity>,
    filtros: FiltrosUiState,
    gestion: GestionViewModel
) {
    val resumen = gestion.resumenPorEstado(todas)
    val atrasadas = todas.count { it.atrasada }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Total: ${todas.size}   ·   Atrasadas: $atrasadas",
            style = MaterialTheme.typography.titleSmall
        )
        OutlinedTextField(
            value = filtros.busqueda,
            onValueChange = gestion::onBusqueda,
            label = { Text("Buscar por código, cliente o técnico") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filtros.estado == null,
                    onClick = { gestion.onFiltroEstado(null) },
                    label = { Text("Todos (${todas.size})") }
                )
            }
            items(EstadoSolicitud.entries) { estado ->
                FilterChip(
                    selected = filtros.estado == estado,
                    onClick = { gestion.onFiltroEstado(estado) },
                    label = { Text("${estado.etiqueta} (${resumen[estado] ?: 0})") }
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filtros.prioridad == null,
                    onClick = { gestion.onFiltroPrioridad(null) },
                    label = { Text("Toda prioridad") }
                )
            }
            items(Prioridad.entries) { prioridad ->
                FilterChip(
                    selected = filtros.prioridad == prioridad,
                    onClick = { gestion.onFiltroPrioridad(prioridad) },
                    label = { Text(prioridad.etiqueta) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaSolicitud(
    solicitud: SolicitudEntity,
    mostrarCliente: Boolean,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = solicitud.codigo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                EstadoChip(solicitud.estado)
            }
            Text(
                text = solicitud.titulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text("Categoría: ${solicitud.categoria.etiqueta}")
            if (mostrarCliente) Text("Cliente: ${solicitud.cliente}")
            solicitud.prioridad?.let { Text("Prioridad: ${it.etiqueta}") }
            solicitud.responsable?.let { Text("Responsable: $it") }
            Text("Actualizada: ${solicitud.actualizadaEn.comoFechaHora()}")
            if (solicitud.atrasada) {
                Text("Atrasada", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}
