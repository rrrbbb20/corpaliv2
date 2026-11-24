package cl.corpaliv.albalab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.corpaliv.albalab.data.model.Feriado
import cl.corpaliv.albalab.data.model.Historia
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.data.remote.ApiExterna
import cl.corpaliv.albalab.repository.ContenidosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Espejo de PostViewModel: un StateFlow por lista, `init { fetch... }` y try/catch.
 * Se agregan `cargando` y `error` para no mostrar una pantalla vacía si falla la red.
 */
class ContenidosViewModel(
    private val repository: ContenidosRepository = ContenidosRepository()
) : ViewModel() {

    private val _programaList = MutableStateFlow<List<Programa>>(emptyList())
    val programaList: StateFlow<List<Programa>> = _programaList

    private val _productoList = MutableStateFlow<List<Producto>>(emptyList())
    val productoList: StateFlow<List<Producto>> = _productoList

    private val _historiaList = MutableStateFlow<List<Historia>>(emptyList())
    val historiaList: StateFlow<List<Historia>> = _historiaList

    private val _indicadorList = MutableStateFlow<List<Indicador>>(emptyList())
    val indicadorList: StateFlow<List<Indicador>> = _indicadorList

    private val _feriado = MutableStateFlow<Feriado?>(null)
    val feriado: StateFlow<Feriado?> = _feriado

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _errorFeriado = MutableStateFlow(false)
    val errorFeriado: StateFlow<Boolean> = _errorFeriado

    init {
        fetchTodo()
    }

    fun fetchTodo() {
        if (_cargando.value) return

        fetchFeriado()
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _programaList.value = repository.getProgramas()
                _productoList.value = repository.getProductos()
                _historiaList.value = repository.getHistorias()
                _indicadorList.value = repository.getIndicadores()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "No se pudo conectar con el backend"
            } finally {
                _cargando.value = false
            }
        }
    }

    private fun fetchFeriado() {
        viewModelScope.launch {
            try {
                _feriado.value = ApiExterna.proximoFeriado()
                _errorFeriado.value = _feriado.value == null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _feriado.value = null
                _errorFeriado.value = true
            }
        }
    }
}
