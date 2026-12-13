package cl.corpaliv.albalab.viewmodel

import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.data.model.SolicitudRequest
import cl.corpaliv.albalab.data.model.TipoColaboracion
import cl.corpaliv.albalab.repository.SolicitudesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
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

    private val dispatcher = UnconfinedTestDispatcher()
    private val repositorio = mockk<SolicitudesRepository>()

    private val tipo = TipoColaboracion(1, "DONACION", "Donación", null, true)

    private val solicitud = SolicitudColaboracion(
        id = 1,
        codigoSeguimiento = "codigo-1",
        nombreContacto = "Ana Pérez",
        organizacion = null,
        email = "ana@corpaliv.cl",
        telefono = null,
        tipoColaboracion = tipo,
        programaId = null,
        productoId = null,
        mensaje = null,
        aceptaPrivacidad = true,
        estado = "RECIBIDA",
        fechaCreacion = null,
        fechaActualizacion = null
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel(): SolicitudViewModel {
        coEvery { repositorio.getTiposColaboracion() } returns listOf(tipo)
        return SolicitudViewModel(repositorio)
    }

    @Test
    fun initCargaLosTiposDeColaboracion() {
        val viewModel = crearViewModel()

        assertEquals(listOf(tipo), viewModel.tipos.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun errorAlCargarTiposExponeElMensaje() {
        coEvery { repositorio.getTiposColaboracion() } throws RuntimeException("sin red")

        val viewModel = SolicitudViewModel(repositorio)

        assertEquals("sin red", viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun crearSolicitudSinNombreEsInvalida() {
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("", "Org", "ana@corpaliv.cl", "", 1L, "", true)

        assertEquals("El nombre de contacto es obligatorio", viewModel.error.value)
        coVerify(exactly = 0) { repositorio.crearSolicitud(any()) }
    }

    @Test
    fun crearSolicitudSinTipoEsInvalida() {
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("Ana", "Org", "ana@corpaliv.cl", "", null, "", true)

        assertEquals("Selecciona un tipo de colaboración", viewModel.error.value)
    }

    @Test
    fun crearSolicitudSinEmailNiTelefonoEsInvalida() {
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("Ana", "Org", " ", " ", 1L, "", true)

        assertEquals("Indica al menos un email o un teléfono de contacto", viewModel.error.value)
    }

    @Test
    fun crearSolicitudConEmailInvalidoEsInvalida() {
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("Ana", "Org", "correo-malo", "1234", 1L, "", true)

        assertEquals("El email no tiene un formato válido", viewModel.error.value)
    }

    @Test
    fun crearSolicitudSinAceptarPrivacidadEsInvalida() {
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("Ana", "Org", "ana@corpaliv.cl", "", 1L, "", false)

        assertEquals("Debes aceptar la política de privacidad", viewModel.error.value)
    }

    @Test
    fun crearSolicitudValidaEnviaLosDatosNormalizados() {
        val capturado = slot<SolicitudRequest>()
        coEvery { repositorio.crearSolicitud(capture(capturado)) } returns solicitud
        val viewModel = crearViewModel()

        viewModel.crearSolicitud(" Ana ", " Org ", " ana@corpaliv.cl ", "", 2L, " Hola ", true)

        val esperado = SolicitudRequest(
            nombreContacto = "Ana",
            organizacion = "Org",
            email = "ana@corpaliv.cl",
            telefono = null,
            tipoColaboracionId = 2L,
            mensaje = "Hola",
            aceptaPrivacidad = true
        )
        assertEquals(esperado, capturado.captured)
        assertEquals(solicitud, viewModel.creada.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun crearSolicitudConErrorDelBackendExponeElMensaje() {
        coEvery { repositorio.crearSolicitud(any()) } throws RuntimeException("servicio caído")
        val viewModel = crearViewModel()

        viewModel.crearSolicitud("Ana", "Org", "ana@corpaliv.cl", "", 1L, "", true)

        assertEquals("servicio caído", viewModel.error.value)
        assertNull(viewModel.creada.value)
    }

    @Test
    fun consultarSeguimientoConCodigoVacioEsInvalido() {
        val viewModel = crearViewModel()

        viewModel.consultarSeguimiento(" ")

        assertEquals("Ingresa el código de seguimiento", viewModel.error.value)
        coVerify(exactly = 0) { repositorio.getSeguimiento(any()) }
    }

    @Test
    fun consultarSeguimientoEncuentraLaSolicitud() {
        coEvery { repositorio.getSeguimiento("codigo-1") } returns solicitud
        val viewModel = crearViewModel()

        viewModel.consultarSeguimiento(" codigo-1 ")

        assertEquals(solicitud, viewModel.seguimiento.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun consultarSeguimientoInexistenteExponeElMensaje() {
        coEvery { repositorio.getSeguimiento(any()) } throws RuntimeException("no existe")
        val viewModel = crearViewModel()

        viewModel.consultarSeguimiento("codigo-x")

        assertEquals("no existe", viewModel.error.value)
        assertNull(viewModel.seguimiento.value)
    }

    @Test
    fun fetchMisSolicitudesCargaLaLista() {
        val viewModel = crearViewModel()
        coEvery { repositorio.getMisSolicitudes() } returns listOf(solicitud)

        viewModel.fetchMisSolicitudes()

        assertEquals(listOf(solicitud), viewModel.misSolicitudes.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun fetchMisSolicitudesConErrorExponeElMensaje() {
        val viewModel = crearViewModel()
        coEvery { repositorio.getMisSolicitudes() } throws RuntimeException("sin sesión")

        viewModel.fetchMisSolicitudes()

        assertEquals("sin sesión", viewModel.error.value)
    }

    @Test
    fun cancelarSolicitudActualizaElMensajeYRecargaLaLista() {
        val viewModel = crearViewModel()
        coEvery { repositorio.cancelarSolicitud(1L) } returns solicitud
        coEvery { repositorio.getMisSolicitudes() } returns listOf(solicitud)

        viewModel.cancelarSolicitud(1L)

        assertEquals("Solicitud #1 cancelada", viewModel.mensaje.value)
        assertEquals(listOf(solicitud), viewModel.misSolicitudes.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cancelarSolicitudConErrorExponeElMensaje() {
        val viewModel = crearViewModel()
        coEvery { repositorio.cancelarSolicitud(any()) } throws RuntimeException("no se puede cancelar")

        viewModel.cancelarSolicitud(1L)

        assertEquals("no se puede cancelar", viewModel.error.value)
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun limpiarResultadosBorraCreacionYSeguimiento() {
        coEvery { repositorio.getSeguimiento(any()) } returns solicitud
        val viewModel = crearViewModel()
        viewModel.consultarSeguimiento("codigo-1")

        viewModel.limpiarResultados()

        assertNull(viewModel.creada.value)
        assertNull(viewModel.seguimiento.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun limpiarMisSolicitudesVaciaLaListaYLosMensajes() {
        val viewModel = crearViewModel()
        coEvery { repositorio.getMisSolicitudes() } returns listOf(solicitud)
        viewModel.fetchMisSolicitudes()

        viewModel.limpiarMisSolicitudes()

        assertTrue(viewModel.misSolicitudes.value.isEmpty())
        assertNull(viewModel.mensaje.value)
        assertNull(viewModel.error.value)
    }
}
