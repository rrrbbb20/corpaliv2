package cl.corpaliv.albalab.data.model

// Modelos de vinculación: mismos nombres y campos que el backend.
// `Solicitud` (Room) se mantiene aparte hasta la Fase 3.

data class TipoColaboracion(
    val id: Long,
    val codigo: String,
    val nombre: String,
    val descripcion: String?,
    val activo: Boolean
)

data class SolicitudRequest(
    val nombreContacto: String,
    val organizacion: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val tipoColaboracionId: Long,
    val programaId: Long? = null,
    val productoId: Long? = null,
    val mensaje: String? = null,
    val aceptaPrivacidad: Boolean
)

data class SolicitudColaboracion(
    val id: Long,
    val codigoSeguimiento: String,
    val nombreContacto: String,
    val organizacion: String?,
    val email: String?,
    val telefono: String?,
    val tipoColaboracion: TipoColaboracion?,
    val programaId: Long?,
    val productoId: Long?,
    val mensaje: String?,
    val aceptaPrivacidad: Boolean,
    val estado: String,
    val fechaCreacion: String?,
    val fechaActualizacion: String?
)

/** Cuerpo de PATCH /api/solicitudes/{id}/estado (GESTOR/ADMIN). */
data class EstadoRequest(
    val estadoNuevo: String,
    val observacionInterna: String? = null
)

/** Registro del historial que devuelve /api/solicitudes/{id}/historial. */
data class HistorialCambio(
    val id: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val observacionInterna: String?,
    val usuarioGestor: String?,
    val fechaCambio: String?
)
