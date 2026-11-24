package cl.corpaliv.albalab.repository

import cl.corpaliv.albalab.data.local.Sesion
import cl.corpaliv.albalab.data.model.LoginRequest
import cl.corpaliv.albalab.data.model.LoginResponse
import cl.corpaliv.albalab.data.model.RegistroRequest
import cl.corpaliv.albalab.data.model.Usuario
import cl.corpaliv.albalab.data.remote.ApiService
import cl.corpaliv.albalab.data.remote.RetrofitInstance

class AuthRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    suspend fun login(email: String, password: String): LoginResponse {
        val respuesta = api.login(LoginRequest(email, password))
        Sesion.token = respuesta.accessToken
        return respuesta
    }

    suspend fun registrar(nombre: String, email: String, password: String): LoginResponse {
        val respuesta = api.registrar(RegistroRequest(nombre, email, password))
        Sesion.token = respuesta.accessToken
        return respuesta
    }

    suspend fun me(): Usuario = api.me(Sesion.autorizacion())

    fun salir() {
        Sesion.limpiar()
    }
}
