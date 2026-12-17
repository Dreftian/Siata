package com.siata.app.core.network

import com.siata.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

interface SiataSessionProvider {
    fun currentAuthHeader(): String?
    fun currentCookieHeader(): String?
}

object EmptySessionProvider : SiataSessionProvider {
    override fun currentAuthHeader(): String? = null
    override fun currentCookieHeader(): String? = null
}

object SiataNetwork {
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun createOkHttpClient(
        sessionProvider: SiataSessionProvider = EmptySessionProvider,
    ): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val builder = original.newBuilder()
                .header("Accept", "application/json")
            sessionProvider.currentAuthHeader()?.let { token ->
                builder.header("Authorization", token)
            }
            sessionProvider.currentCookieHeader()?.let { cookie ->
                builder.header("Cookie", cookie)
            }
            chain.proceed(builder.build())
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()
    }

    suspend inline fun <reified T> executeGet(
        client: OkHttpClient,
        url: String,
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ApiResult.Error(
                        message = "HTTP ${response.code}: ${response.message}",
                        code = response.code,
                    )
                }
                ApiResult.Success(json.decodeFromString<T>(body))
            }
        } catch (e: IOException) {
            ApiResult.Error(message = e.message ?: "Error de red")
        } catch (e: Exception) {
            ApiResult.Error(message = e.message ?: "Error al procesar respuesta")
        }
    }
}
