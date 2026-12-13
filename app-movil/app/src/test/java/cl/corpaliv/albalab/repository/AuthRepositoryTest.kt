package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.local.Sesion
import cl.corpaliv.albalab.data.model.LoginRequest
import cl.corpaliv.albalab.data.model.LoginResponse
import cl.corpaliv.albalab.data.model.RegistroRequest
import cl.corpaliv.albalab.data.model.Usuario
import cl.corpaliv.albalab.data.remote.ApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthRepositoryTest {

    private val api = mockk<ApiService>()
    private val repositorio = AuthRepository(api)

    private val usuario = Usuario(
        id = 1,
        nombre = "Ana Pérez",
        email = "ana@corpaliv.cl",
        rol = "COLABORADOR",
        activo = true,
        fechaCreacion = null
    )

    private val respuesta = LoginResponse(
        accessToken = "token-123",
        tokenType = "Bearer",
        expiresIn = 28800,
        usuario = usuario
    )

    @Test
    fun loginEnviaLasCredencialesYDevuelveLaRespuesta() = runTest {
        coEvery {
            api.login(LoginRequest("ana@corpaliv.cl", "Clave1234"))
        } returns respuesta

        val resultado = repositorio.login("ana@corpaliv.cl", "Clave1234")

        assertEquals(respuesta, resultado)
        coVerify(exactly = 1) {
            api.login(LoginRequest("ana@corpaliv.cl", "Clave1234"))
        }
    }

    @Test
    fun registrarEnviaLosDatosYDevuelveLaRespuesta() = runTest {
        coEvery {
            api.registrar(RegistroRequest("Ana Pérez", "ana@corpaliv.cl", "Clave1234"))
        } returns respuesta

        val resultado = repositorio.registrar("Ana Pérez", "ana@corpaliv.cl", "Clave1234")

        assertEquals(respuesta, resultado)
        coVerify(exactly = 1) {
            api.registrar(RegistroRequest("Ana Pérez", "ana@corpaliv.cl", "Clave1234"))
        }
    }

    @Test
    fun meUsaElHeaderDeAutorizacion() = runTest {
        val autorizacion = Sesion.autorizacion()
        coEvery { api.me(autorizacion) } returns usuario

        val resultado = repositorio.me()

        assertEquals(usuario, resultado)
        coVerify(exactly = 1) { api.me(autorizacion) }
    }

    @Test
    fun salirNoFallaSinSesionIniciada() {
        repositorio.salir()
    }
}
