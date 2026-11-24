package cl.corpaliv.albalab.data.model

// Modelos de autenticación: mismos nombres y campos que el backend (ms-admin).
// Ya no son entidades Room: la cuenta vive en el backend y el token en Sesion.

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String
)

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val activo: Boolean,
    val fechaCreacion: String?
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Long,
    val usuario: Usuario
)
