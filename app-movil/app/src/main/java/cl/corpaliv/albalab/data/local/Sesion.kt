package cl.corpaliv.albalab.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Sesión del usuario. El token se guarda en SharedPreferences para no pedir
 * credenciales en cada arranque; la foto de perfil se queda en el dispositivo.
 */
object Sesion {

    private const val ARCHIVO = "corpaliv_sesion"
    private const val CLAVE_TOKEN = "token"
    private const val CLAVE_FOTO = "foto"

    private var prefs: SharedPreferences? = null

    fun iniciar(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        }
    }

    var token: String?
        get() = prefs?.getString(CLAVE_TOKEN, null)
        set(value) {
            val editor = prefs?.edit() ?: return
            if (value.isNullOrBlank()) editor.remove(CLAVE_TOKEN)
            else editor.putString(CLAVE_TOKEN, value)
            editor.apply()
        }

    var fotoRuta: String
        get() = prefs?.getString(CLAVE_FOTO, "").orEmpty()
        set(value) {
            val editor = prefs?.edit() ?: return
            if (value.isBlank()) editor.remove(CLAVE_FOTO)
            else editor.putString(CLAVE_FOTO, value)
            editor.apply()
        }

    fun autorizacion(): String = "Bearer ${token.orEmpty()}"

    fun limpiar() {
        token = null
        fotoRuta = ""
    }
}
