package cl.corpaliv.albalab.data.model

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifica que los modelos entiendan el JSON real del backend. */
class DtoParsingTest {

    private val gson = Gson()

    private val jsonProgramas = """
        [{
          "id": 1,
          "nombre": "Refuerzo Escolar Alba",
          "resumen": "Apoyo pedagógico para niños y niñas de enseñanza básica.",
          "descripcion": "Programa de reforzamiento en lenguaje y matemática.",
          "imagenUrl": "https://images.corpaliv.cl/refuerzo-escolar.jpg",
          "categoria": {
            "id": 1,
            "nombre": "Educación",
            "descripcion": "Programas de formación y refuerzo escolar",
            "tipo": "PROGRAMA"
          },
          "estadoPublicacion": "PUBLICADO",
          "fechaCreacion": "2026-11-21T22:22:26Z",
          "fechaActualizacion": "2026-11-21T22:22:26Z"
        }]
    """.trimIndent()

    @Test
    fun parseaListaDeProgramasDelBackend() {
        val tipo = object : TypeToken<List<Programa>>() {}.type
        val programas: List<Programa> = gson.fromJson(jsonProgramas, tipo)

        assertEquals(1, programas.size)
        val programa = programas.first()
        assertEquals(1L, programa.id)
        assertEquals("Refuerzo Escolar Alba", programa.nombre)
        assertEquals("PUBLICADO", programa.estadoPublicacion)
        assertEquals("Educación", programa.categoria?.nombre)
        assertEquals("PROGRAMA", programa.categoria?.tipo)
    }

    @Test
    fun toleraCamposAusentes() {
        val programa = gson.fromJson(
            """{"id": 9, "nombre": "Programa mínimo"}""",
            Programa::class.java
        )

        assertEquals(9L, programa.id)
        assertNull(programa.categoria)
        assertNull(programa.estadoPublicacion)
        assertTrue(programa.resumen.isNullOrEmpty())
    }

    @Test
    fun parseaSolicitudConTipoColaboracion() {
        val json = """
            {
              "id": 7,
              "codigoSeguimiento": "c20aca30-ffcb-428d-bb3c-b16a055b34dd",
              "nombreContacto": "Prueba Fase Dos",
              "organizacion": null,
              "email": "prueba.fase2@corpaliv.cl",
              "telefono": null,
              "tipoColaboracion": {
                "id": 1,
                "codigo": "DONACION",
                "nombre": "Donación",
                "descripcion": "Aportes en dinero o especies",
                "activo": true
              },
              "programaId": null,
              "productoId": null,
              "mensaje": "Solicitud de prueba",
              "aceptaPrivacidad": true,
              "estado": "RECIBIDA",
              "fechaCreacion": "2026-11-22T01:23:34.772858Z",
              "fechaActualizacion": "2026-11-22T01:23:34.772858Z"
            }
        """.trimIndent()

        val solicitud = gson.fromJson(json, SolicitudColaboracion::class.java)

        assertEquals("RECIBIDA", solicitud.estado)
        assertTrue(solicitud.aceptaPrivacidad)
        assertEquals("DONACION", solicitud.tipoColaboracion?.codigo)
        assertNull(solicitud.telefono)
    }

    @Test
    fun parseaLoginResponseDelBackend() {
        val json = """
            {
              "accessToken": "eyJhbGciOiJIUzI1NiJ9.token",
              "tokenType": "Bearer",
              "expiresIn": 28800,
              "usuario": {
                "id": 3,
                "nombre": "Camila Rojas",
                "email": "camila@elroble.cl",
                "rol": "COLABORADOR",
                "activo": true,
                "fechaCreacion": "2026-11-22T21:43:24Z"
              }
            }
        """.trimIndent()

        val respuesta = gson.fromJson(json, LoginResponse::class.java)

        assertEquals("Bearer", respuesta.tokenType)
        assertEquals(28800L, respuesta.expiresIn)
        assertEquals("COLABORADOR", respuesta.usuario.rol)
        assertTrue(respuesta.usuario.activo)
    }

    @Test
    fun parseaSolicitudCancelada() {
        val json = """
            {
              "id": 12,
              "codigoSeguimiento": "4f6d1a31-9c44-4a0e-9d6b-2a3c5e7f8a90",
              "nombreContacto": "Camila Rojas",
              "organizacion": null,
              "email": "colab@corpaliv.cl",
              "telefono": null,
              "tipoColaboracion": null,
              "programaId": null,
              "productoId": null,
              "mensaje": null,
              "aceptaPrivacidad": true,
              "estado": "CANCELADA",
              "fechaCreacion": "2026-11-23T10:00:00Z",
              "fechaActualizacion": "2026-11-23T10:05:00Z"
            }
        """.trimIndent()

        val solicitud = gson.fromJson(json, SolicitudColaboracion::class.java)

        assertEquals("CANCELADA", solicitud.estado)
        assertEquals("colab@corpaliv.cl", solicitud.email)
    }

    @Test
    fun parseaHistorialDeSolicitud() {
        val json = """
            [{
              "id": 1,
              "estadoAnterior": null,
              "estadoNuevo": "RECIBIDA",
              "observacionInterna": "Solicitud recibida",
              "usuarioGestor": "sistema",
              "fechaCambio": "2026-11-22T21:43:24Z"
            }, {
              "id": 2,
              "estadoAnterior": "RECIBIDA",
              "estadoNuevo": "EN_REVISION",
              "observacionInterna": "Se llamó al contacto",
              "usuarioGestor": "gestor@corpaliv.cl",
              "fechaCambio": "2026-11-22T21:45:00Z"
            }]
        """.trimIndent()

        val tipo = object : TypeToken<List<HistorialCambio>>() {}.type
        val historial: List<HistorialCambio> = gson.fromJson(json, tipo)

        assertEquals(2, historial.size)
        assertNull(historial.first().estadoAnterior)
        assertEquals("EN_REVISION", historial.last().estadoNuevo)
        assertEquals("gestor@corpaliv.cl", historial.last().usuarioGestor)
    }
}
