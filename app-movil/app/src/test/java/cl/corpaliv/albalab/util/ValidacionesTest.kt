package cl.corpaliv.albalab.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun registroInvalidoMuestraErroresPorCampo() {
        val errores = Validaciones.registro(
            RegistroDatos(
                nombre = "A", correo = "no-es-correo", clave = "abc", confirmar = "xyz"
            )
        )
        assertTrue(errores.containsKey("nombre"))
        assertTrue(errores.containsKey("correo"))
        assertTrue(errores.containsKey("clave"))
        assertTrue(errores.containsKey("confirmar"))
    }

    @Test
    fun registroValidoNoTieneErrores() {
        val errores = Validaciones.registro(
            RegistroDatos(
                nombre = "Empresa Demo", correo = "demo@ejemplo.cl",
                clave = "Clave1234", confirmar = "Clave1234"
            )
        )
        assertTrue(errores.isEmpty())
    }

    @Test
    fun nombreConMenosDeTresCaracteresEsInvalido() {
        val errores = Validaciones.registro(
            RegistroDatos(nombre = " Al ", correo = "demo@ejemplo.cl", clave = "Clave1234", confirmar = "Clave1234")
        )
        assertEquals("Ingresa al menos 3 caracteres.", errores["nombre"])
    }

    @Test
    fun correoSinFormatoEsInvalido() {
        val errores = Validaciones.registro(
            RegistroDatos(nombre = "Empresa Demo", correo = "demo@ejemplo", clave = "Clave1234", confirmar = "Clave1234")
        )
        assertEquals("Ingresa un correo válido.", errores["correo"])
    }

    @Test
    fun claveCortaEsInvalida() {
        val errores = Validaciones.registro(
            RegistroDatos(nombre = "Empresa Demo", correo = "demo@ejemplo.cl", clave = "Corta1", confirmar = "Corta1")
        )
        assertEquals("La contraseña debe tener al menos 8 caracteres.", errores["clave"])
    }

    @Test
    fun clavesDistintasSonInvalidas() {
        val errores = Validaciones.registro(
            RegistroDatos(nombre = "Empresa Demo", correo = "demo@ejemplo.cl", clave = "Clave1234", confirmar = "Clave12345")
        )
        assertEquals("Las contraseñas no coinciden.", errores["confirmar"])
    }

    @Test
    fun iniciarSesionVacioEsInvalido() {
        assertFalse(Validaciones.login("", "").isEmpty())
    }

    @Test
    fun correoSinArrobaEsInvalido() {
        val errores = Validaciones.login("correo-sin-arroba", "Clave1234")
        assertEquals("Ingresa tu correo.", errores["correo"])
    }

    @Test
    fun claveEnBlancoEsInvalida() {
        val errores = Validaciones.login("admin@corpaliv.cl", "   ")
        assertEquals("Ingresa tu contraseña.", errores["clave"])
    }

    @Test
    fun loginConCorreoValidoNoTieneErrores() {
        assertTrue(Validaciones.login("admin@corpaliv.cl", "Admin123!").isEmpty())
    }
}
