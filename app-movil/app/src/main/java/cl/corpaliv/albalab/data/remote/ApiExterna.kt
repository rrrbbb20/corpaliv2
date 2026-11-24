package cl.corpaliv.albalab.data.remote

import cl.corpaliv.albalab.data.model.Feriado
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/**
 * API externa (IE 3.1.4). No comparte baseUrl con el backend y no lleva token.
 * Si falla, la app muestra un texto de respaldo: nunca un crash.
 */
object ApiExterna {

    private const val BASE_URL = "https://date.nager.at/api/v3/"

    private interface Servicio {
        @GET("NextPublicHolidays/CL")
        suspend fun proximosFeriados(): List<Feriado>
    }

    private val servicio: Servicio by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Servicio::class.java)
    }

    suspend fun proximoFeriado(): Feriado? = servicio.proximosFeriados().firstOrNull()
}
