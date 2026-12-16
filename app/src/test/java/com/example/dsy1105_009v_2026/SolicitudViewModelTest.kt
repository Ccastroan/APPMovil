package com.example.dsy1105_009v_2026

import android.app.Application
import com.example.dsy1105_009v_2026.data.SolicitudDatabase
import com.example.dsy1105_009v_2026.model.Categoria
import com.example.dsy1105_009v_2026.repository.ServicioRepository
import com.example.dsy1105_009v_2026.viewmodel.SolicitudViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudViewModelTest {

    private lateinit var viewModel: SolicitudViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        mockkObject(SolicitudDatabase)
        every { SolicitudDatabase.getDatabase(any()) } returns mockk(relaxed = true)

        mockkConstructor(ServicioRepository::class)
        coEvery { anyConstructed<ServicioRepository>().desdeApi() } throws Exception("Sin internet")

        viewModel = SolicitudViewModel(mockk<Application>(relaxed = true))
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun formularioVacio_devuelveFalseYMuestraErrores() {
        val valido = viewModel.validarFormulario()

        assertFalse(valido)
        assertEquals("Campo obligatorio", viewModel.estado.value.errores.titulo)
        assertEquals("Selecciona una categoría", viewModel.estado.value.errores.categoria)
    }

    @Test
    fun formularioCompleto_devuelveTrueSinErrores() {
        viewModel.onTituloChange("Falla de correo")
        viewModel.onEdadChange("30")
        viewModel.onDescripcionChange("El correo no envía mensajes desde ayer")
        viewModel.onCategoriaChange(Categoria.INCIDENTE_TECNICO)
        viewModel.onServicioChange("Soporte de correo")

        val valido = viewModel.validarFormulario()

        assertTrue(valido)
        assertNull(viewModel.estado.value.errores.titulo)
    }
}