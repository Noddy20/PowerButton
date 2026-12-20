package com.core.networkclient.clientfactory

import com.core.networkclient.BuildConfig
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

internal class NetworkClientFactoryImpl @Inject constructor() : NetworkClientFactory {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder().apply {
        if (BuildConfig.DEBUG) {
            addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
        }
        addInterceptor(AuthInterceptor())
        connectTimeout(CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }.build()

    override fun <T> create(baseUrl: String, clientService: Class<T>): T = Retrofit.Builder()
        .client(okHttpClient)
        .baseUrl(baseUrl)
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(clientService)

    companion object {
        private const val CONNECTION_TIMEOUT_SECONDS = 60L
        private const val READ_TIMEOUT_SECONDS = 60L
        private const val WRITE_TIMEOUT_SECONDS = 15L
    }
}
