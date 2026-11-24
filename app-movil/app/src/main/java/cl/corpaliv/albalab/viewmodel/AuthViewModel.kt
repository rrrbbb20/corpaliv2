package cl.corpaliv.albalab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.corpaliv.albalab.data.local.Sesion
import cl.corpaliv.albalab.data.model.Usuario
import cl.corpaliv.albalab.repository.AuthRepository
import cl.corpaliv.albalab.util.RegistroDatos
import cl.corpaliv.albalab.util.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Espejo de PostViewModel: StateFlow para usuario, cargando y error.
 * `errores` guarda los mensajes por campo y `error` el mensaje del backend.
 */
class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errores = MutableStateFlow<Map<String, String>>(emptyMap())
    val errores: StateFlow<Map<String, String>> = _errores

    private val _fotoRuta = MutableStateFlow(Sesion.fotoRuta)
    val fotoRuta: StateFlow<String> = _fotoRuta

    init {
        restaurarSesion()
    }

    /** Si hay token guardado, recupera el perfil con /api/auth/me. */
    private fun restaurarSesion() {
        if (Sesion.token.isNullOrBlank()) return

        viewModelScope.launch {
            _cargando.value = true
            try {
                _usuario.value = repository.me()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                repository.salir()
                _usuario.value = null
            } finally {
                _cargando.value = false
            }
        }
    }

    fun ingresar(correo: String, clave: String) {
        val errores = Validaciones.login(correo, clave)
        if (errores.isNotEmpty()) {
            _error.value = null
            _errores.value = errores
            return
        }
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _errores.value = emptyMap()
            try {
                _usuario.value = repository.login(correo.trim().lowercase(), clave).usuario
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo iniciar sesión"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrar(datos: RegistroDatos) {
        val errores = Validaciones.registro(datos)
        if (errores.isNotEmpty()) {
            _error.value = null
            _errores.value = errores
            return
        }
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _errores.value = emptyMap()
            try {
                _usuario.value = repository.registrar(
                    nombre = datos.nombre.trim(),
                    email = datos.correo.trim().lowercase(),
                    password = datos.clave
                ).usuario
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo crear la cuenta"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cambiarFoto(ruta: String) {
        Sesion.fotoRuta = ruta
        _fotoRuta.value = ruta
    }

    fun salir() {
        repository.salir()
        _usuario.value = null
        _fotoRuta.value = ""
        _error.value = null
        _errores.value = emptyMap()
    }

    fun limpiarMensajes() {
        _error.value = null
        _errores.value = emptyMap()
    }
}
