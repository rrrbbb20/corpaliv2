package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.local.Sesion
import cl.corpaliv.albalab.data.model.EstadoRequest
import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.data.model.SolicitudRequest
import cl.corpaliv.albalab.data.model.TipoColaboracion
import cl.corpaliv.albalab.data.remote.ApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SolicitudesRepositoryTest {

    private val api = mockk<ApiService>()
    private val repositorio = SolicitudesRepository(api)
    private val autorizacion = Sesion.autorizacion()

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

    private val historial = HistorialCambio(
        id = 1,
        estadoAnterior = null,
        estadoNuevo = "RECIBIDA",
        observacionInterna = "Solicitud recibida",
        usuarioGestor = "sistema",
        fechaCambio = null
    )

    @Test
    fun getTiposColaboracionDevuelveLaListaDelApi() = runTest {
        coEvery { api.getTiposColaboracion() } returns listOf(tipo)

        assertEquals(listOf(tipo), repositorio.getTiposColaboracion())
    }

    @Test
    fun crearSolicitudEnviaElCuerpoYDevuelveLaSolicitud() = runTest {
        val request = SolicitudRequest(
            nombreContacto = "Ana Pérez",
            email = "ana@corpaliv.cl",
            tipoColaboracionId = 1L,
            aceptaPrivacidad = true
        )
        coEvery { api.crearSolicitud(request) } returns solicitud

        assertEquals(solicitud, repositorio.crearSolicitud(request))
    }

    @Test
    fun getSeguimientoBuscaPorCodigo() = runTest {
        coEvery { api.getSeguimiento("codigo-1") } returns solicitud

        assertEquals(solicitud, repositorio.getSeguimiento("codigo-1"))
    }

    @Test
    fun getSolicitudesEnviaElFiltroYLaAutorizacion() = runTest {
        coEvery { api.getSolicitudes(autorizacion, "RECIBIDA") } returns listOf(solicitud)

        val resultado = repositorio.getSolicitudes("RECIBIDA")

        assertEquals(listOf(solicitud), resultado)
        coVerify(exactly = 1) { api.getSolicitudes(autorizacion, "RECIBIDA") }
    }

    @Test
    fun getSolicitudesSinFiltroEnviaNull() = runTest {
        coEvery { api.getSolicitudes(autorizacion, null) } returns listOf(solicitud)

        assertEquals(listOf(solicitud), repositorio.getSolicitudes())
    }

    @Test
    fun getResumenDevuelveLosTotales() = runTest {
        val resumen = mapOf("RECIBIDA" to 2L, "CANCELADA" to 1L)
        coEvery { api.getResumen(autorizacion) } returns resumen

        assertEquals(resumen, repositorio.getResumen())
    }

    @Test
    fun getMisSolicitudesUsaLaAutorizacion() = runTest {
        coEvery { api.getMisSolicitudes(autorizacion) } returns listOf(solicitud)

        assertEquals(listOf(solicitud), repositorio.getMisSolicitudes())
    }

    @Test
    fun cancelarSolicitudEnviaElId() = runTest {
        coEvery { api.cancelarSolicitud(autorizacion, 1L) } returns solicitud

        assertEquals(solicitud, repositorio.cancelarSolicitud(1L))
    }

    @Test
    fun cambiarEstadoEnviaElNuevoEstadoYLaObservacion() = runTest {
        val request = EstadoRequest("EN_REVISION", "Se llamó al contacto")
        coEvery { api.cambiarEstado(autorizacion, 1L, request) } returns solicitud

        val resultado = repositorio.cambiarEstado(1L, "EN_REVISION", "Se llamó al contacto")

        assertEquals(solicitud, resultado)
    }

    @Test
    fun cambiarEstadoSinObservacionEnviaNull() = runTest {
        val request = EstadoRequest("CONTACTADO", null)
        coEvery { api.cambiarEstado(autorizacion, 1L, request) } returns solicitud

        assertEquals(solicitud, repositorio.cambiarEstado(1L, "CONTACTADO"))
    }

    @Test
    fun getHistorialDevuelveLosCambios() = runTest {
        coEvery { api.getHistorial(autorizacion, 1L) } returns listOf(historial)

        assertEquals(listOf(historial), repositorio.getHistorial(1L))
    }
}
