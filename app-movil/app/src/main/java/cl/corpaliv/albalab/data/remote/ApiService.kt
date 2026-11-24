package cl.corpaliv.albalab.data.remote

import cl.corpaliv.albalab.data.model.EstadoRequest
import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.Historia
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.data.model.LoginRequest
import cl.corpaliv.albalab.data.model.LoginResponse
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.data.model.RegistroRequest
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.data.model.SolicitudRequest
import cl.corpaliv.albalab.data.model.TipoColaboracion
import cl.corpaliv.albalab.data.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET(value = "/api/programas")
    suspend fun getProgramas(): List<Programa>

    @GET(value = "/api/productos")
    suspend fun getProductos(): List<Producto>

    @GET(value = "/api/historias")
    suspend fun getHistorias(): List<Historia>

    @GET(value = "/api/indicadores")
    suspend fun getIndicadores(): List<Indicador>

    @GET(value = "/api/tipos-colaboracion")
    suspend fun getTiposColaboracion(): List<TipoColaboracion>

    @POST(value = "/api/solicitudes")
    suspend fun crearSolicitud(@Body request: SolicitudRequest): SolicitudColaboracion

    @GET(value = "/api/solicitudes/seguimiento/{codigo}")
    suspend fun getSeguimiento(@Path("codigo") codigo: String): SolicitudColaboracion

    @POST(value = "/api/auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST(value = "/api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): LoginResponse

    @GET(value = "/api/auth/me")
    suspend fun me(@Header("Authorization") autorizacion: String): Usuario

    @GET(value = "/api/solicitudes")
    suspend fun getSolicitudes(
        @Header("Authorization") autorizacion: String,
        @Query("estado") estado: String? = null
    ): List<SolicitudColaboracion>

    @GET(value = "/api/solicitudes/mias")
    suspend fun getMisSolicitudes(
        @Header("Authorization") autorizacion: String
    ): List<SolicitudColaboracion>

    @PATCH(value = "/api/solicitudes/{id}/cancelar")
    suspend fun cancelarSolicitud(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long
    ): SolicitudColaboracion

    @GET(value = "/api/solicitudes/resumen")
    suspend fun getResumen(@Header("Authorization") autorizacion: String): Map<String, Long>

    @PATCH(value = "/api/solicitudes/{id}/estado")
    suspend fun cambiarEstado(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body request: EstadoRequest
    ): SolicitudColaboracion

    @GET(value = "/api/solicitudes/{id}/historial")
    suspend fun getHistorial(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long
    ): List<HistorialCambio>
}
