package cl.corpaliv.albalab.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // Emulador: 10.0.2.2 apunta al PC.
    // Teléfono físico: cambiar por 127.0.0.1 y ejecutar `adb reverse tcp:9090 tcp:9090`.
    private const val BASE_URL = "http://10.0.2.2:9090"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
