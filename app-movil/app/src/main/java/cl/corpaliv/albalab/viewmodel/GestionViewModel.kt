package cl.corpaliv.albalab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.repository.SolicitudesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Gestión de solicitudes para GESTOR/ADMIN: listar, filtrar, cambiar estado
 * y consultar historial. La autorización real la aplica el backend.
 */
class GestionViewModel(
    private val repository: SolicitudesRepository = SolicitudesRepository()
) : ViewModel() {

    private val _solicitudes = MutableStateFlow<List<SolicitudColaboracion>>(emptyList())
    val solicitudes: StateFlow<List<SolicitudColaboracion>> = _solicitudes

    private val _resumen = MutableStateFlow<Map<String, Long>>(emptyMap())
    val resumen: StateFlow<Map<String, Long>> = _resumen

    private val _filtro = MutableStateFlow<String?>(null)
    val filtro: StateFlow<String?> = _filtro

    private val _historial = MutableStateFlow<List<HistorialCambio>>(emptyList())
    val historial: StateFlow<List<HistorialCambio>> = _historial

    private val _seleccionada = MutableStateFlow<SolicitudColaboracion?>(null)
    val seleccionada: StateFlow<SolicitudColaboracion?> = _seleccionada

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun fetch() {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _solicitudes.value = repository.getSolicitudes(_filtro.value)
                _resumen.value = repository.getResumen()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudieron cargar las solicitudes"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun filtrar(estado: String?) {
        _filtro.value = estado
        fetch()
    }

    fun cambiarEstado(id: Long, estadoNuevo: String, observacion: String? = null) {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                repository.cambiarEstado(id, estadoNuevo, observacion)
                _mensaje.value = "Solicitud #$id actualizada a ${estadoNuevo.replace('_', ' ')}"
                _solicitudes.value = repository.getSolicitudes(_filtro.value)
                _resumen.value = repository.getResumen()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo cambiar el estado"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun verHistorial(solicitud: SolicitudColaboracion) {
        if (_cargando.value) return

        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _seleccionada.value = solicitud
                _historial.value = repository.getHistorial(solicitud.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo cargar el historial"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarHistorial() {
        _seleccionada.value = null
        _historial.value = emptyList()
    }

    fun limpiarMensajes() {
        _error.value = null
        _mensaje.value = null
    }
}
