package cl.corpaliv.albalab.data.model

// Modelos espejo de Post.kt: data classes planas, sin anotaciones.
// Los campos opcionales son nullable porque el backend puede omitirlos.

data class Categoria(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val tipo: String?
)

data class Programa(
    val id: Long,
    val nombre: String,
    val resumen: String?,
    val descripcion: String?,
    val imagenUrl: String?,
    val categoria: Categoria?,
    val estadoPublicacion: String?,
    val fechaCreacion: String?,
    val fechaActualizacion: String?
)

data class Producto(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val imagenUrl: String?,
    val modalidadConsulta: String?,
    val disponible: Boolean,
    val publicado: Boolean,
    val categoria: Categoria?
)

data class Historia(
    val id: Long,
    val titulo: String,
    val resumen: String?,
    val contenido: String?,
    val imagenUrl: String?,
    val autorizada: Boolean,
    val anonimizada: Boolean,
    val estadoPublicacion: String?,
    val fechaPublicacion: String?
)

data class Indicador(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val valor: Double,
    val unidad: String,
    val periodo: String,
    val fuente: String?,
    val fechaActualizacion: String?,
    val publicado: Boolean
)

/** Respuesta de Nager.Date: https://date.nager.at/api/v3/NextPublicHolidays/CL */
data class Feriado(
    val date: String,
    val localName: String,
    val name: String
)
