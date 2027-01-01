package com.github.tatsuyafujisaki.androidplayground.network

import kotlin.time.Duration.Companion.hours
import kotlin.time.TimeMark
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

private val JSON_MEDIA_TYPE = "application/json".toMediaType()

// Consider using OkHttp's built-in cache, instead.
// https://lysine.dev/okhttp/recipes/#response-caching-kt-java
class CacheInterceptor(
    private val cache: Set<Triple<String, String, TimeMark>>,
    private val upsert: (String, String) -> Unit,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()
        val cachedResponseJson =
            cache.firstOrNull { (cachedUrl, _, createdAt) ->
                cachedUrl == url && isLessThan1HourOld(createdAt)
            }?.second

        return if (cachedResponseJson != null) {
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_2) // You must specify a protocol or the "java.lang.IllegalStateException: protocol == null" error will be thrown.
                .code(200) // You must specify a code or the "java.lang.IllegalStateException: code < 0: -1" error will be thrown.
                .message("") // You must specify a message or the "java.lang.IllegalStateException: message == null" will be thrown.
                .body(cachedResponseJson.toResponseBody(JSON_MEDIA_TYPE))
                .build()
        } else {
            chain.proceed(request).apply {
                if (isSuccessful) {
                    upsert(url, peekBody(Long.MAX_VALUE).string())
                }
            }
        }
    }

    private fun isLessThan1HourOld(createdAt: TimeMark) =
        createdAt.elapsedNow() < 1.hours
}
