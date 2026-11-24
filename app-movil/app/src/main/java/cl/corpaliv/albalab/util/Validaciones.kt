package cl.corpaliv.albalab.util

// La validación vive fuera de los Composables: es fácil probarla y modificarla.
// Solo se valida lo que el usuario escribe; el backend repite las reglas.
data class RegistroDatos(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = ""
)

object Validaciones {
    fun registro(d: RegistroDatos): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (d.nombre.trim().length < 3) errores["nombre"] = "Ingresa al menos 3 caracteres."
        if (!Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(d.correo.trim()))
            errores["correo"] = "Ingresa un correo válido."
        if (d.clave.length < 8)
            errores["clave"] = "La contraseña debe tener al menos 8 caracteres."
        if (d.confirmar != d.clave) errores["confirmar"] = "Las contraseñas no coinciden."
        return errores
    }

    fun login(correo: String, clave: String): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (correo.isBlank() || !correo.contains('@')) errores["correo"] = "Ingresa tu correo."
        if (clave.isBlank()) errores["clave"] = "Ingresa tu contraseña."
        return errores
    }
}
