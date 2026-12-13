package cl.corpaliv.albalab.viewmodel

import cl.corpaliv.albalab.data.model.Feriado
import cl.corpaliv.albalab.data.model.Historia
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.data.remote.ApiExterna
import cl.corpaliv.albalab.repository.ContenidosRepository
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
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
class ContenidosViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repositorio = mockk<ContenidosRepository>()

    private val programa = Programa(1, "Programa", null, null, null, null, null, null, null)
    private val producto = Producto(1, "Producto", null, null, null, true, true, null)
    private val historia = Historia(1, "Historia", null, null, null, true, false, null, null)
    private val indicador = Indicador(1, "Indicador", null, 10.0, "%", "2026", null, null, true)
    private val feriado = Feriado("2026-12-25", "Navidad", "Christmas Day")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        mockkObject(ApiExterna)
    }

    @After
    fun tearDown() {
        unmockkObject(ApiExterna)
        Dispatchers.resetMain()
    }

    private fun stubContenidos() {
        coEvery { repositorio.getProgramas() } returns listOf(programa)
        coEvery { repositorio.getProductos() } returns listOf(producto)
        coEvery { repositorio.getHistorias() } returns listOf(historia)
        coEvery { repositorio.getIndicadores() } returns listOf(indicador)
    }

    @Test
    fun cargaLasListasYElProximoFeriado() {
        stubContenidos()
        coEvery { ApiExterna.proximoFeriado() } returns feriado

        val viewModel = ContenidosViewModel(repositorio)

        assertEquals(listOf(programa), viewModel.programaList.value)
        assertEquals(listOf(producto), viewModel.productoList.value)
        assertEquals(listOf(historia), viewModel.historiaList.value)
        assertEquals(listOf(indicador), viewModel.indicadorList.value)
        assertEquals(feriado, viewModel.feriado.value)
        assertFalse(viewModel.errorFeriado.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun errorDeRedExponeElMensajeYDejaDeCargar() {
        coEvery { ApiExterna.proximoFeriado() } returns null
        coEvery { repositorio.getProgramas() } throws RuntimeException("sin red")

        val viewModel = ContenidosViewModel(repositorio)

        assertEquals("sin red", viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun siNoHayFeriadoMarcaErrorDeFeriado() {
        stubContenidos()
        coEvery { ApiExterna.proximoFeriado() } returns null

        val viewModel = ContenidosViewModel(repositorio)

        assertNull(viewModel.feriado.value)
        assertTrue(viewModel.errorFeriado.value)
    }

    @Test
    fun siFallaLaApiExternaLimpiaElFeriado() {
        stubContenidos()
        coEvery { ApiExterna.proximoFeriado() } throws RuntimeException("api caída")

        val viewModel = ContenidosViewModel(repositorio)

        assertNull(viewModel.feriado.value)
        assertTrue(viewModel.errorFeriado.value)
    }
}
