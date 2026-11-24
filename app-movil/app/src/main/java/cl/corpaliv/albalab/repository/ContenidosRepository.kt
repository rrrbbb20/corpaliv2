package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.model.Historia
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.data.remote.ApiService
import cl.corpaliv.albalab.data.remote.RetrofitInstance

class ContenidosRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    suspend fun getProgramas(): List<Programa> {
        return api.getProgramas()
    }

    suspend fun getProductos(): List<Producto> {
        return api.getProductos()
    }

    suspend fun getHistorias(): List<Historia> {
        return api.getHistorias()
    }

    suspend fun getIndicadores(): List<Indicador> {
        return api.getIndicadores()
    }
}
