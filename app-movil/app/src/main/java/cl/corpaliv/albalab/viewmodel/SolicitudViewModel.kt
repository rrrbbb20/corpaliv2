package cl.corpaliv.albalab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.data.model.SolicitudRequest
import cl.corpaliv.albalab.data.model.TipoColaboracion
import cl.corpaliv.albalab.repository.SolicitudesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Espejo de PostViewModel: `init { fetch... }`, StateFlow y try/catch.
 * Agrega `error` para mostrar el mensaje real de Retrofit.
 */
class SolicitudViewModel(
    private val repository: SolicitudesRepository = SolicitudesRepository()
) : ViewModel() {

    private val _tipos = MutableStateFlow<List<TipoColaboracion>>(emptyList())
    val tipos: StateFlow<List<TipoColaboracion>> = _tipos

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _creada = MutableStateFlow<SolicitudColaboracion?>(null)
    val creada: StateFlow<SolicitudColaboracion?> = _creada

    private val _seguimiento = MutableStateFlow<SolicitudColaboracion?>(null)
    val seguimiento: StateFlow<SolicitudColaboracion?> = _seguimiento

    private val _misSolicitudes = MutableStateFlow<List<SolicitudColaboracion>>(emptyList())
    val misSolicitudes: StateFlow<List<SolicitudColaboracion>> = _misSolicitudes

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    init {
        fetchTipos()
    }

    fun fetchTipos() {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _tipos.value = repository.getTiposColaboracion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudieron cargar los tipos de colaboración"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun crearSolicitud(
        nombreContacto: String,
        organizacion: String,
        email: String,
        telefono: String,
        tipoColaboracionId: Long?,
        mensaje: String,
        aceptaPrivacidad: Boolean
    ) {
        if (_cargando.value) return

        val errorValidacion = validar(nombreContacto, email, telefono, tipoColaboracionId, aceptaPrivacidad)
        if (errorValidacion != null) {
            _error.value = errorValidacion
            return
        }

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _creada.value = null
            try {
                _creada.value = repository.crearSolicitud(
                    SolicitudRequest(
                        nombreContacto = nombreContacto.trim(),
                        organizacion = organizacion.trim().ifBlank { null },
                        email = email.trim().ifBlank { null },
                        telefono = telefono.trim().ifBlank { null },
                        tipoColaboracionId = tipoColaboracionId!!,
                        mensaje = mensaje.trim().ifBlank { null },
                        aceptaPrivacidad = aceptaPrivacidad
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo enviar la solicitud"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun consultarSeguimiento(codigo: String) {
        if (_cargando.value) return
        if (codigo.isBlank()) {
            _error.value = "Ingresa el código de seguimiento"
            return
        }

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _seguimiento.value = null
            try {
                _seguimiento.value = repository.getSeguimiento(codigo.trim())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No existe una solicitud con ese código"
            } finally {
                _cargando.value = false
            }
        }
    }

    /** Evita que el resultado anterior quede visible al editar el formulario. */
    fun limpiarResultados() {
        _creada.value = null
        _seguimiento.value = null
        _error.value = null
    }

    // --- "Mis solicitudes" (usuario autenticado) ---

    fun fetchMisSolicitudes() {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                _misSolicitudes.value = repository.getMisSolicitudes()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudieron cargar tus solicitudes"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cancelarSolicitud(id: Long) {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                repository.cancelarSolicitud(id)
                _mensaje.value = "Solicitud #$id cancelada"
                _misSolicitudes.value = repository.getMisSolicitudes()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo cancelar la solicitud"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarMisSolicitudes() {
        _misSolicitudes.value = emptyList()
        _mensaje.value = null
        _error.value = null
    }

    private fun validar(
        nombreContacto: String,
        email: String,
        telefono: String,
        tipoColaboracionId: Long?,
        aceptaPrivacidad: Boolean
    ): String? = when {
        nombreContacto.isBlank() -> "El nombre de contacto es obligatorio"
        tipoColaboracionId == null -> "Selecciona un tipo de colaboración"
        email.isBlank() && telefono.isBlank() ->
            "Indica al menos un email o un teléfono de contacto"
        email.isNotBlank() && !Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
            .matches(email.trim()) -> "El email no tiene un formato válido"
        !aceptaPrivacidad -> "Debes aceptar la política de privacidad"
        else -> null
    }
}
