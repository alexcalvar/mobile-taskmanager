package esei.uvigo.taskcontroller.api

import com.squareup.moshi.KotlinJsonAdapterFactory
import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

// TAREA 04. Implementación de Retrofit como un singleton
// Retrofit es un objeto costoso de crear y debería usarse como singleton.
object RetrofitClient {
    // TAREA 04.01. URL Base para la API
    private const val BASE_URL = "https://crudcrud.com/api/e2afd383aa8b48b6a4ffc00ca8c084f3/"

    // TAREA 04.02. Crear una nueva instancia de Moshi usando el constructor (builder)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).add(LocalDateAdapter()).build()

    // TAREA 04.03. Crear una nueva instancia de Retrofit usando el constructor.
    // Necesitamos adjuntar un convertidor a la instancia de Retrofit para que sepa cómo
    // convertir la respuesta JSON en un objeto Kotlin.
    val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(MoshiConverterFactory.create(moshi))

        .baseUrl(BASE_URL)
        .build()

    // TAREA 04.04. Crear una nueva instancia de la interfaz CountriesApi
    // usando la instancia de Retrofit.
    val taskApi: TaskApiService by lazy {
        retrofit.create(TaskApiService::class.java)
    }
}