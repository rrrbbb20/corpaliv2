package cl.corpaliv.albalab.viewmodel

import cl.corpaliv.albalab.data.model.LoginResponse
import cl.corpaliv.albalab.data.model.Usuario
import cl.corpaliv.albalab.repository.AuthRepository
import cl.corpaliv.albalab.util.RegistroDatos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify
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
class AuthViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repositorio = mockk<AuthRepository>()
    private lateinit var viewModel: AuthViewModel

    private val usuario = Usuario(
        id = 1,
        nombre = "Ana Pérez",
        email = "ana@corpaliv.cl",
        rol = "COLABORADOR",
        activo = true,
        fechaCreacion = null
    )

    private val respuesta = LoginResponse("token-123", "Bearer", 28800, usuario)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = AuthViewModel(repositorio)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loginConCamposVaciosMuestraErroresSinLlamarAlBackend() {
        viewModel.ingresar("", "")

        assertTrue(viewModel.errores.value.containsKey("correo"))
        assertTrue(viewModel.errores.value.containsKey("clave"))
        assertFalse(viewModel.cargando.value)
        coVerify(exactly = 0) { repositorio.login(any(), any()) }
    }

    @Test
    fun loginValidoNormalizaElCorreoYGuardaElUsuario() {
        coEvery { repositorio.login("ana@corpaliv.cl", "Clave1234") } returns respuesta

        viewModel.ingresar(" Ana@Corpaliv.cl ", "Clave1234")

        assertEquals(usuario, viewModel.usuario.value)
        assertNull(viewModel.error.value)
        assertTrue(viewModel.errores.value.isEmpty())
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun loginConErrorDelBackendExponeElMensaje() {
        coEvery { repositorio.login(any(), any()) } throws RuntimeException("sin conexión")

        viewModel.ingresar("ana@corpaliv.cl", "Clave1234")

        assertEquals("sin conexión", viewModel.error.value)
        assertNull(viewModel.usuario.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun loginSinMensajeUsaUnoPorDefecto() {
        coEvery { repositorio.login(any(), any()) } throws RuntimeException()

        viewModel.ingresar("ana@corpaliv.cl", "Clave1234")

        assertEquals("No se pudo iniciar sesión", viewModel.error.value)
    }

    @Test
    fun registroConDatosInvalidosMuestraErroresSinLlamarAlBackend() {
        viewModel.registrar(
            RegistroDatos(nombre = "A", correo = "mal", clave = "123", confirmar = "456")
        )

        assertTrue(viewModel.errores.value.containsKey("nombre"))
        assertTrue(viewModel.errores.value.containsKey("correo"))
        assertTrue(viewModel.errores.value.containsKey("clave"))
        assertTrue(viewModel.errores.value.containsKey("confirmar"))
        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any()) }
    }

    @Test
    fun registroValidoNormalizaLosDatosYGuardaElUsuario() {
        coEvery {
            repositorio.registrar("Empresa Demo", "demo@corpaliv.cl", "Clave1234")
        } returns respuesta

        viewModel.registrar(
            RegistroDatos(
                nombre = " Empresa Demo ",
                correo = " Demo@Corpaliv.cl ",
                clave = "Clave1234",
                confirmar = "Clave1234"
            )
        )

        assertEquals(usuario, viewModel.usuario.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun registroConErrorDelBackendExponeElMensaje() {
        coEvery { repositorio.registrar(any(), any(), any()) } throws RuntimeException("correo duplicado")

        viewModel.registrar(
            RegistroDatos(
                nombre = "Empresa Demo",
                correo = "demo@corpaliv.cl",
                clave = "Clave1234",
                confirmar = "Clave1234"
            )
        )

        assertEquals("correo duplicado", viewModel.error.value)
    }

    @Test
    fun cambiarFotoActualizaElEstado() {
        viewModel.cambiarFoto("fotos/perfil.jpg")

        assertEquals("fotos/perfil.jpg", viewModel.fotoRuta.value)
    }

    @Test
    fun salirLimpiaElUsuarioYLosMensajes() {
        every { repositorio.salir() } just Runs
        viewModel.cambiarFoto("fotos/perfil.jpg")

        viewModel.salir()

        assertNull(viewModel.usuario.value)
        assertEquals("", viewModel.fotoRuta.value)
        assertNull(viewModel.error.value)
        assertTrue(viewModel.errores.value.isEmpty())
        verify(exactly = 1) { repositorio.salir() }
    }

    @Test
    fun limpiarMensajesBorraErrorYErroresPorCampo() {
        coEvery { repositorio.login(any(), any()) } throws RuntimeException("sin conexión")
        viewModel.ingresar("ana@corpaliv.cl", "Clave1234")

        viewModel.limpiarMensajes()

        assertNull(viewModel.error.value)
        assertTrue(viewModel.errores.value.isEmpty())
    }
}
