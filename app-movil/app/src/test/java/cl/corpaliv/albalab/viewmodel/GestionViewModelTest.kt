package cl.corpaliv.albalab.viewmodel

import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.repository.SolicitudesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
class GestionViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repositorio = mockk<SolicitudesRepository>()
    private lateinit var viewModel: GestionViewModel

    private val solicitud = SolicitudColaboracion(
        id = 1,
        codigoSeguimiento = "codigo-1",
        nombreContacto = "Ana Pérez",
        organizacion = null,
        email = "ana@corpaliv.cl",
        telefono = null,
        tipoColaboracion = null,
        programaId = null,
        productoId = null,
        mensaje = null,
        aceptaPrivacidad = true,
        estado = "RECIBIDA",
        fechaCreacion = null,
        fechaActualizacion = null
    )

    private val historial = HistorialCambio(
        id = 1,
        estadoAnterior = null,
        estadoNuevo = "RECIBIDA",
        observacionInterna = "Solicitud recibida",
        usuarioGestor = "sistema",
        fechaCambio = null
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = GestionViewModel(repositorio)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchCargaSolicitudesYResumen() {
        coEvery { repositorio.getSolicitudes(null) } returns listOf(solicitud)
        coEvery { repositorio.getResumen() } returns mapOf("RECIBIDA" to 1L)

        viewModel.fetch()

        assertEquals(listOf(solicitud), viewModel.solicitudes.value)
        assertEquals(mapOf("RECIBIDA" to 1L), viewModel.resumen.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun fetchConErrorExponeElMensaje() {
        coEvery { repositorio.getSolicitudes(null) } throws RuntimeException("sin conexión")

        viewModel.fetch()

        assertEquals("sin conexión", viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun filtrarGuardaElEstadoYRecargaConEseFiltro() {
        coEvery { repositorio.getSolicitudes("EN_REVISION") } returns listOf(solicitud)
        coEvery { repositorio.getResumen() } returns emptyMap()

        viewModel.filtrar("EN_REVISION")

        assertEquals("EN_REVISION", viewModel.filtro.value)
        assertEquals(listOf(solicitud), viewModel.solicitudes.value)
        coVerify(exactly = 1) { repositorio.getSolicitudes("EN_REVISION") }
    }

    @Test
    fun cambiarEstadoActualizaMensajeYRecargaLaLista() {
        coEvery { repositorio.cambiarEstado(1L, "EN_REVISION", null) } returns solicitud
        coEvery { repositorio.getSolicitudes(null) } returns listOf(solicitud)
        coEvery { repositorio.getResumen() } returns emptyMap()

        viewModel.cambiarEstado(1L, "EN_REVISION")

        assertEquals("Solicitud #1 actualizada a EN REVISION", viewModel.mensaje.value)
        assertNull(viewModel.error.value)
        coVerify(exactly = 1) { repositorio.cambiarEstado(1L, "EN_REVISION", null) }
    }

    @Test
    fun cambiarEstadoConErrorExponeElMensaje() {
        coEvery { repositorio.cambiarEstado(any(), any(), any()) } throws RuntimeException("no autorizado")

        viewModel.cambiarEstado(1L, "EN_REVISION")

        assertEquals("no autorizado", viewModel.error.value)
        assertNull(viewModel.mensaje.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun verHistorialCargaLosCambiosDeLaSolicitud() {
        coEvery { repositorio.getHistorial(1L) } returns listOf(historial)

        viewModel.verHistorial(solicitud)

        assertEquals(solicitud, viewModel.seleccionada.value)
        assertEquals(listOf(historial), viewModel.historial.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun verHistorialConErrorExponeElMensaje() {
        coEvery { repositorio.getHistorial(1L) } throws RuntimeException("sin historial")

        viewModel.verHistorial(solicitud)

        assertEquals("sin historial", viewModel.error.value)
        assertEquals(solicitud, viewModel.seleccionada.value)
        assertTrue(viewModel.historial.value.isEmpty())
    }

    @Test
    fun limpiarHistorialBorraLaSeleccion() {
        coEvery { repositorio.getHistorial(1L) } returns listOf(historial)
        viewModel.verHistorial(solicitud)

        viewModel.limpiarHistorial()

        assertNull(viewModel.seleccionada.value)
        assertTrue(viewModel.historial.value.isEmpty())
    }

    @Test
    fun limpiarMensajesBorraErrorYMensajeDeExito() {
        coEvery { repositorio.cambiarEstado(any(), any(), any()) } throws RuntimeException("no autorizado")
        viewModel.cambiarEstado(1L, "EN_REVISION")

        viewModel.limpiarMensajes()

        assertNull(viewModel.error.value)
        assertNull(viewModel.mensaje.value)
    }
}
