package com.example.dsy1105_009v_2026.data.remote

import com.example.dsy1105_009v_2026.model.Servicio
import retrofit2.http.GET

interface ApiService {

    @GET("api/servicios.json")
    suspend fun getServicios(): List<Servicio>
}
