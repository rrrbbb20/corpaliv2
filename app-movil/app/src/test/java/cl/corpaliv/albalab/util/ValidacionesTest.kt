package cl.corpaliv.albalab.util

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
    fun iniciarSesionVacioEsInvalido() {
        assertFalse(Validaciones.login("", "").isEmpty())
    }

    @Test
    fun loginConCorreoValidoNoTieneErrores() {
        assertTrue(Validaciones.login("admin@corpaliv.cl", "Admin123!").isEmpty())
    }
}
