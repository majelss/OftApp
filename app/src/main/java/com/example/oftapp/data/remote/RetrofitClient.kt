package com.example.oftapp.data.remote

import android.os.Build
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Proveedor singleton de clientes Retrofit para:
 * 1. Microservicio propio Spring Boot (10.0.2.2:8080 en emulador, 127.0.0.1:8080 vía adb reverse en teléfono físico).
 * 2. API REST Externa Pública HAPI FHIR R4 (https://hapi.fhir.org/baseR4/).
 */
object RetrofitClient {

    private fun esEmulador(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty()
        val model = Build.MODEL.orEmpty()
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val product = Build.PRODUCT.orEmpty()
        return (fingerprint.startsWith("generic")
            || fingerprint.startsWith("unknown")
            || model.contains("google_sdk")
            || model.contains("Emulator")
            || model.contains("Android SDK built for x86")
            || manufacturer.contains("Genymotion")
            || product.contains("sdk_gphone"))
    }

    @Volatile
    var backendBaseUrl: String = if (esEmulador()) {
        "http://10.0.2.2:8080/"
    } else {
        "http://127.0.0.1:8080/"
    }

    private const val FHIR_EXTERNAL_BASE_URL = "https://hapi.fhir.org/baseR4/"

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    private val backendOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(2500, TimeUnit.MILLISECONDS)
            .readTimeout(3000, TimeUnit.MILLISECONDS)
            .writeTimeout(3000, TimeUnit.MILLISECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val externalOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5000, TimeUnit.MILLISECONDS)
            .readTimeout(5000, TimeUnit.MILLISECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val oftAppApi: OftAppApiService
        get() = Retrofit.Builder()
            .baseUrl(backendBaseUrl)
            .client(backendOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OftAppApiService::class.java)

    val fhirExternalApi: FhirExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FHIR_EXTERNAL_BASE_URL)
            .client(externalOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FhirExternalApiService::class.java)
    }
}
