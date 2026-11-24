package cl.corpaliv.albalab.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.corpaliv.albalab.ui.screens.ExplorarScreen
import cl.corpaliv.albalab.ui.screens.GestionScreen
import cl.corpaliv.albalab.ui.screens.InicioScreen
import cl.corpaliv.albalab.ui.screens.LoginScreen
import cl.corpaliv.albalab.ui.screens.MisSolicitudesScreen
import cl.corpaliv.albalab.ui.screens.PerfilScreen
import cl.corpaliv.albalab.ui.screens.RegistroScreen
import cl.corpaliv.albalab.ui.screens.SolicitudScreen
import cl.corpaliv.albalab.viewmodel.AuthViewModel
import cl.corpaliv.albalab.viewmodel.ContenidosViewModel
import cl.corpaliv.albalab.viewmodel.GestionViewModel
import cl.corpaliv.albalab.viewmodel.SolicitudViewModel

// Navegación manual y pequeña: fácil de defender; los datos siguen en el ViewModel.
enum class Pantalla(val titulo: String) {
    INICIO("Inicio"), EXPLORAR("Programas"), GESTION("Gestión"),
    MIS_SOLICITUDES("Mis solicitudes"),
    PERFIL("Mi perfil"), REGISTRO("Crear cuenta"), ACCESO("Ingresar"), COLABORAR("Colaborar")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCorpaliv(
    authVm: AuthViewModel = viewModel(),
    contenidosVm: ContenidosViewModel = viewModel(),
    solicitudVm: SolicitudViewModel = viewModel(),
    gestionVm: GestionViewModel = viewModel()
) {
    val usuario by authVm.usuario.collectAsState()
    val cargandoAuth by authVm.cargando.collectAsState()
    val errorAuth by authVm.error.collectAsState()
    val erroresAuth by authVm.errores.collectAsState()
    val fotoRuta by authVm.fotoRuta.collectAsState()
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    val snackbar = remember { SnackbarHostState() }

    val esGestor = usuario?.rol == "GESTOR" || usuario?.rol == "ADMIN"

    fun navegar(destino: Pantalla) {
        authVm.limpiarMensajes()
        pantalla = when {
            destino in listOf(Pantalla.PERFIL, Pantalla.GESTION, Pantalla.MIS_SOLICITUDES)
                && usuario == null -> Pantalla.ACCESO
            destino == Pantalla.GESTION && !esGestor -> Pantalla.INICIO
            else -> destino
        }
    }

    LaunchedEffect(usuario?.id) {
        if (usuario != null && pantalla in listOf(Pantalla.REGISTRO, Pantalla.ACCESO)) {
            pantalla = Pantalla.INICIO
        }
        if (usuario == null && pantalla in listOf(Pantalla.GESTION, Pantalla.PERFIL,
                Pantalla.MIS_SOLICITUDES)) {
            pantalla = Pantalla.INICIO
        }
        if (usuario != null && !esGestor && pantalla == Pantalla.GESTION) {
            pantalla = Pantalla.INICIO
        }
    }
    LaunchedEffect(errorAuth) {
        val mensaje = errorAuth
        if (!mensaje.isNullOrBlank()) {
            snackbar.showSnackbar(mensaje)
            authVm.limpiarMensajes()
        }
    }
    BackHandler(enabled = pantalla != Pantalla.INICIO) {
        navegar(Pantalla.INICIO)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (pantalla == Pantalla.INICIO) "CORPALIV · Alba Lab" else pantalla.titulo)
                },
                navigationIcon = {
                    if (pantalla in listOf(Pantalla.REGISTRO, Pantalla.ACCESO,
                            Pantalla.COLABORAR, Pantalla.GESTION)) {
                        TextButton(onClick = { navegar(Pantalla.INICIO) }) { Text("←") }
                    }
                },
                actions = {
                    if (usuario == null) {
                        if (pantalla != Pantalla.ACCESO && pantalla != Pantalla.REGISTRO) {
                            TextButton(onClick = { navegar(Pantalla.ACCESO) }) { Text("Ingresar") }
                        }
                    } else {
                        TextButton(onClick = {
                            authVm.salir()
                            gestionVm.limpiarHistorial()
                            solicitudVm.limpiarMisSolicitudes()
                            pantalla = Pantalla.INICIO
                        }) { Text("Salir") }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (pantalla in listOf(Pantalla.INICIO, Pantalla.EXPLORAR,
                    Pantalla.GESTION, Pantalla.MIS_SOLICITUDES, Pantalla.PERFIL)) {
                NavigationBar {
                    NavigationBarItem(
                        selected = pantalla == Pantalla.INICIO,
                        onClick = { navegar(Pantalla.INICIO) },
                        icon = { Text("⌂") },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = pantalla == Pantalla.EXPLORAR,
                        onClick = { navegar(Pantalla.EXPLORAR) },
                        icon = { Text("◎") },
                        label = { Text("Explorar") }
                    )
                    if (esGestor) {
                        NavigationBarItem(
                            selected = pantalla == Pantalla.GESTION,
                            onClick = { navegar(Pantalla.GESTION) },
                            icon = { Text("▤") },
                            label = { Text("Gestión") }
                        )
                    }
                    if (usuario != null) {
                        NavigationBarItem(
                            selected = pantalla == Pantalla.MIS_SOLICITUDES,
                            onClick = { navegar(Pantalla.MIS_SOLICITUDES) },
                            icon = { Text("✓") },
                            label = { Text("Mis solicitudes") }
                        )
                    }
                    NavigationBarItem(
                        selected = pantalla == Pantalla.PERFIL,
                        onClick = { navegar(Pantalla.PERFIL) },
                        icon = { Text("◉") },
                        label = { Text("Perfil") }
                    )
                }
            }
        }
    ) { margen ->
        Box(Modifier.fillMaxSize().padding(margen)) {
            Crossfade(targetState = pantalla, label = "cambio de pantalla") { actual ->
                when (actual) {
                    Pantalla.INICIO -> InicioScreen(
                        nombre = usuario?.nombre,
                        viewModel = contenidosVm,
                        onExplorar = { navegar(Pantalla.EXPLORAR) },
                        onColaborar = { navegar(Pantalla.COLABORAR) },
                        onRegistro = { navegar(Pantalla.REGISTRO) }
                    )
                    Pantalla.EXPLORAR -> ExplorarScreen(
                        viewModel = contenidosVm,
                        onColaborar = { navegar(Pantalla.COLABORAR) }
                    )
                    Pantalla.ACCESO -> LoginScreen(
                        error = errorAuth,
                        errores = erroresAuth,
                        cargando = cargandoAuth,
                        onIngresar = authVm::ingresar,
                        onRegistro = { navegar(Pantalla.REGISTRO) },
                        onEditar = authVm::limpiarMensajes
                    )
                    Pantalla.REGISTRO -> RegistroScreen(
                        error = errorAuth,
                        errores = erroresAuth,
                        cargando = cargandoAuth,
                        onRegistrar = authVm::registrar,
                        onEditar = authVm::limpiarMensajes
                    )
                    Pantalla.COLABORAR -> SolicitudScreen(
                        viewModel = solicitudVm,
                        emailInicial = usuario?.email
                    )
                    Pantalla.GESTION -> GestionScreen(viewModel = gestionVm)
                    Pantalla.MIS_SOLICITUDES -> MisSolicitudesScreen(viewModel = solicitudVm)
                    Pantalla.PERFIL -> PerfilScreen(
                        usuario = usuario,
                        fotoRuta = fotoRuta,
                        onCambiarFoto = authVm::cambiarFoto,
                        onSalir = {
                            authVm.salir()
                            gestionVm.limpiarHistorial()
                            solicitudVm.limpiarMisSolicitudes()
                            pantalla = Pantalla.INICIO
                        }
                    )
                }
            }
        }
    }
}
