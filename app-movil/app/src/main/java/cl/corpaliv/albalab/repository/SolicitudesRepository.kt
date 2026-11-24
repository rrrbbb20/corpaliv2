package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.local.Sesion
import cl.corpaliv.albalab.data.model.EstadoRequest
import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.data.model.SolicitudRequest
import cl.corpaliv.albalab.data.model.TipoColaboracion
import cl.corpaliv.albalab.data.remote.ApiService
import cl.corpaliv.albalab.data.remote.RetrofitInstance

class SolicitudesRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    suspend fun getTiposColaboracion(): List<TipoColaboracion> {
        return api.getTiposColaboracion()
    }

    suspend fun crearSolicitud(request: SolicitudRequest): SolicitudColaboracion {
        return api.crearSolicitud(request)
    }

    suspend fun getSeguimiento(codigo: String): SolicitudColaboracion {
        return api.getSeguimiento(codigo)
    }

    // Gestión (GESTOR/ADMIN): el token viaja en el header Authorization.
    suspend fun getSolicitudes(estado: String? = null): List<SolicitudColaboracion> {
        return api.getSolicitudes(Sesion.autorizacion(), estado)
    }

    suspend fun getResumen(): Map<String, Long> {
        return api.getResumen(Sesion.autorizacion())
    }

    // Colaborador: sus propias solicitudes y cancelación.
    suspend fun getMisSolicitudes(): List<SolicitudColaboracion> {
        return api.getMisSolicitudes(Sesion.autorizacion())
    }

    suspend fun cancelarSolicitud(id: Long): SolicitudColaboracion {
        return api.cancelarSolicitud(Sesion.autorizacion(), id)
    }

    suspend fun cambiarEstado(
        id: Long,
        estadoNuevo: String,
        observacion: String? = null
    ): SolicitudColaboracion {
        return api.cambiarEstado(
            Sesion.autorizacion(),
            id,
            EstadoRequest(estadoNuevo, observacion)
        )
    }

    suspend fun getHistorial(id: Long): List<HistorialCambio> {
        return api.getHistorial(Sesion.autorizacion(), id)
    }
}
