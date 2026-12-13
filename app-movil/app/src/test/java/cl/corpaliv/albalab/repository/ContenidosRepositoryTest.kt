package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.model.Historia
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.data.remote.ApiService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ContenidosRepositoryTest {

    private val api = mockk<ApiService>()
    private val repositorio = ContenidosRepository(api)

    private val programa = Programa(1, "Programa", null, null, null, null, null, null, null)
    private val producto = Producto(1, "Producto", null, null, null, true, true, null)
    private val historia = Historia(1, "Historia", null, null, null, true, false, null, null)
    private val indicador = Indicador(1, "Indicador", null, 10.0, "%", "2026", null, null, true)

    @Test
    fun getProgramasDevuelveLaListaDelApi() = runTest {
        coEvery { api.getProgramas() } returns listOf(programa)

        assertEquals(listOf(programa), repositorio.getProgramas())
    }

    @Test
    fun getProductosDevuelveLaListaDelApi() = runTest {
        coEvery { api.getProductos() } returns listOf(producto)

        assertEquals(listOf(producto), repositorio.getProductos())
    }

    @Test
    fun getHistoriasDevuelveLaListaDelApi() = runTest {
        coEvery { api.getHistorias() } returns listOf(historia)

        assertEquals(listOf(historia), repositorio.getHistorias())
    }

    @Test
    fun getIndicadoresDevuelveLaListaDelApi() = runTest {
        coEvery { api.getIndicadores() } returns listOf(indicador)

        assertEquals(listOf(indicador), repositorio.getIndicadores())
    }
}
