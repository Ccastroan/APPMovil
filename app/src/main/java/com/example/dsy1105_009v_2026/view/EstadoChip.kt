package com.example.dsy1105_009v_2026.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.dsy1105_009v_2026.model.EstadoSolicitud

@Composable
fun EstadoChip(estado: EstadoSolicitud) {
    val objetivo = when (estado) {
        EstadoSolicitud.RECIBIDA, EstadoSolicitud.EN_REVISION -> Color(0xFFE3F2FD)
        EstadoSolicitud.PENDIENTE_INFORMACION -> Color(0xFFFFF3E0)
        EstadoSolicitud.ASIGNADA, EstadoSolicitud.EN_PROCESO -> Color(0xFFEDE7F6)
        EstadoSolicitud.RESUELTA, EstadoSolicitud.CERRADA -> Color(0xFFE8F5E9)
        EstadoSolicitud.CANCELADA -> Color(0xFFFFEBEE)
    }
    val color by animateColorAsState(targetValue = objetivo, label = "colorEstado")

    Surface(color = color, contentColor = Color(0xFF212121), shape = MaterialTheme.shapes.small) {
        Text(
            text = estado.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
