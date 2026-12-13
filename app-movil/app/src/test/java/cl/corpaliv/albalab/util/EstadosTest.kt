package cl.corpaliv.albalab.util

import org.junit.Assert.assertEquals
import org.junit.Test

class EstadosTest {

    @Test
    fun traduceLosEstadosConocidos() {
        assertEquals("Recibida", estadoLegible("RECIBIDA"))
        assertEquals("En revisión", estadoLegible("EN_REVISION"))
        assertEquals("Contactado", estadoLegible("CONTACTADO"))
        assertEquals("Concretado", estadoLegible("CONCRETADO"))
        assertEquals("Descartado", estadoLegible("DESCARTADO"))
        assertEquals("Cancelada", estadoLegible("CANCELADA"))
    }

    @Test
    fun conservaUnEstadoDesconocido() {
        assertEquals("PENDIENTE", estadoLegible("PENDIENTE"))
    }

    @Test
    fun formateaUnaFechaIsocomoTextoLegible() {
        assertEquals("2026-11-23 21:30", fechaLegible("2026-11-23T21:30:00Z"))
    }

    @Test
    fun sinFechaDevuelveUnTextoDeRespaldo() {
        assertEquals("sin fecha", fechaLegible(null))
        assertEquals("", fechaLegible(""))
    }

    @Test
    fun fechaSinHoraSeMantieneCorta() {
        assertEquals("2026-11-23", fechaLegible("2026-11-23"))
    }
}
