package com.example.dsy1105_009v_2026.repository

import com.example.dsy1105_009v_2026.data.remote.RetrofitInstance
import com.example.dsy1105_009v_2026.model.Servicio

class ServicioRepository {

    suspend fun desdeApi(): List<Servicio> = RetrofitInstance.api.getServicios()

    companion object {
        val serviciosLocales = listOf(
            Servicio(1, "Mantenimiento web", "Web", "Actualización de sitios"),
            Servicio(2, "Soporte de correo", "Soporte", "Configuración de correo"),
            Servicio(3, "Hosting", "Infraestructura", "Alojamiento web")
        )
    }
}
