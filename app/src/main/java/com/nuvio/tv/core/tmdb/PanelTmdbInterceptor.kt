package com.nuvio.tv.core.tmdb

import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keep the established Retrofit/Moshi metadata API and redirect its GET calls
 * through the authenticated panel RPC. The upstream API key stays on the server.
 */
@Singleton
class PanelTmdbInterceptor @Inject constructor(
    private val postgrest: Postgrest
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        if (request.method != "GET" || url.host != "api.themoviedb.org" ||
            url.pathSegments.firstOrNull() != "3") {
            return chain.proceed(request)
        }
        val endpoint = url.pathSegments.drop(1).joinToString("/")
        val params = buildJsonObject {
            put("p_endpoint", endpoint)
            put("p_query", buildJsonObject {
                url.queryParameterNames.filterNot { it == "api_key" }.forEach { name ->
                    url.queryParameter(name)?.let { value -> put(name, value) }
                }
            })
        }
        val payload: String? = try {
            runBlocking {
                postgrest.rpc("panel_tmdb", params).decodeAs<JsonObject>().toString()
            }
        } catch (_: Exception) {
            null
        }
        if (chain.call().isCanceled()) throw IOException("Metadata request cancelled")
        if (payload == null && !url.queryParameter("api_key").isNullOrBlank()) {
            // Preserve installations that still have their own build-time key.
            return chain.proceed(request)
        }
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(if (payload != null) 200 else 503)
            .message(if (payload != null) "OK" else "Panel TMDB metadata unavailable")
            .body((payload ?: """{"message":"Panel TMDB metadata unavailable"}""")
                .toResponseBody("application/json".toMediaType()))
            .build()
    }
}
