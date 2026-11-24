package cl.corpaliv.albalab.util

/** Nombre visible de los estados que devuelve el backend. */
fun estadoLegible(estado: String): String = when (estado) {
    "RECIBIDA" -> "Recibida"
    "EN_REVISION" -> "En revisión"
    "CONTACTADO" -> "Contactado"
    "CONCRETADO" -> "Concretado"
    "DESCARTADO" -> "Descartado"
    "CANCELADA" -> "Cancelada"
    else -> estado
}

/** Fecha ISO del backend (`2026-11-23T21:30:00Z`) en formato corto y legible. */
fun fechaLegible(fecha: String?): String =
    fecha?.replace("T", " ")?.take(16) ?: "sin fecha"
