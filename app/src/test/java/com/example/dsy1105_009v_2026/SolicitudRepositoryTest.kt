package com.example.dsy1105_009v_2026

import com.example.dsy1105_009v_2026.data.HistorialDao
import com.example.dsy1105_009v_2026.data.SolicitudDao
import com.example.dsy1105_009v_2026.model.Categoria
import com.example.dsy1105_009v_2026.model.EstadoSolicitud
import com.example.dsy1105_009v_2026.model.Prioridad
import com.example.dsy1105_009v_2026.model.SolicitudEntity
import com.example.dsy1105_009v_2026.repository.SolicitudRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SolicitudRepositoryTest {

    private lateinit var dao: SolicitudDao
    private lateinit var historialDao: HistorialDao
    private lateinit var repository: SolicitudRepository

    private val solicitud = SolicitudEntity(
        cliente = "cliente1",
        titulo = "Falla de correo",
        descripcion = "El correo no envía mensajes desde ayer",
        categoria = Categoria.INCIDENTE_TECNICO,
        servicio = "Soporte de correo"
    )

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        historialDao = mockk(relaxed = true)
        repository = SolicitudRepository(dao, historialDao)
    }

    @Test
    fun guardar_devuelveSolicitudConIdYRegistraHistorial() = runTest {
        coEvery { dao.insertar(any()) } returns 7L

        val guardada = repository.guardar(solicitud)

        assertEquals(7, guardada.id)
        coVerify {
            historialDao.insertar(match { it.solicitudId == 7 && it.accion == "Solicitud creada" })
        }
    }

    @Test
    fun asignar_cambiaEstadoAAsignadaYGuardaTecnico() = runTest {
        val prioridad = Prioridad.entries.first()
        val actualizada = slot<SolicitudEntity>()

        repository.asignar(solicitud, prioridad, "tecnico1", "admin")

        coVerify { dao.actualizar(capture(actualizada)) }
        assertEquals(EstadoSolicitud.ASIGNADA, actualizada.captured.estado)
        assertEquals("tecnico1", actualizada.captured.responsable)
        assertEquals(prioridad, actualizada.captured.prioridad)
    }
}