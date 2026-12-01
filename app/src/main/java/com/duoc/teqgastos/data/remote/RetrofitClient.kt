package com.duoc.teqgastos.data.remote

import com.duoc.teqgastos.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea UNA instancia de Retrofit por cada servidor (cada uno tiene su propia baseUrl).
 * "by lazy" = se crean la primera vez que se usan y despues se reutilizan.
 */
object RetrofitClient {

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC   // muestra metodo, URL y codigo en Logcat
        }
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val gastoApi: GastoApiService by lazy {
        crearRetrofit(BuildConfig.GASTOS_URL).create(GastoApiService::class.java)
    }

    val catalogoApi: CatalogoApiService by lazy {
        crearRetrofit(BuildConfig.CATALOGO_URL).create(CatalogoApiService::class.java)
    }

    val mindicadorApi: MindicadorApiService by lazy {
        crearRetrofit(BuildConfig.MINDICADOR_URL).create(MindicadorApiService::class.java)
    }
}
