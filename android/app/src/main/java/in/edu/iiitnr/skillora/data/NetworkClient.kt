package `in`.edu.iiitnr.skillora.data

import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class NetworkClient(private val tokenStore: TokenStore) {
    private var currentBaseUrl: String = ""
    private var cachedApi: SkilloraApi? = null

    fun api(): SkilloraApi {
        val targetUrl = ensureTrailingSlash(tokenStore.getServerUrl())
        if (cachedApi != null && currentBaseUrl == targetUrl) {
            return cachedApi!!
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttp = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = tokenStore.getToken()
                val reqBuilder = chain.request().newBuilder()
                    .header("Content-Type", "application/json")
                if (!token.isNullOrBlank()) {
                    reqBuilder.header("Authorization", "Bearer $token")
                }
                chain.proceed(reqBuilder.build())
            }
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(targetUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        currentBaseUrl = targetUrl
        cachedApi = retrofit.create(SkilloraApi::class.java)
        return cachedApi!!
    }

    fun invalidate() {
        cachedApi = null
    }

    private fun ensureTrailingSlash(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    companion object {
        fun <T> extractErrorMessage(response: Response<T>): String {
            return try {
                val raw = response.errorBody()?.string() ?: return "Request failed (${response.code()})"
                val obj = JsonParser.parseString(raw).asJsonObject
                when {
                    obj.has("message") && !obj.get("message").isJsonNull -> obj.get("message").asString
                    obj.has("errors") && obj.get("errors").isJsonArray -> {
                        val arr = obj.getAsJsonArray("errors")
                        if (arr.size() > 0 && arr[0].asJsonObject.has("msg")) {
                            arr[0].asJsonObject.get("msg").asString
                        } else {
                            "Validation failed (${response.code()})"
                        }
                    }
                    else -> "Error ${response.code()}"
                }
            } catch (_: Exception) {
                "Server error (${response.code()})"
            }
        }
    }
}
