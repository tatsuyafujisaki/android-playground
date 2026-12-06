package com.github.tatsuyafujisaki.androidplayground.network

import com.github.tatsuyafujisaki.androidplayground.BuildConfig
import com.github.tatsuyafujisaki.androidplayground.sample.OkHttpSample.addExtraHeadersInterceptor
import com.github.tatsuyafujisaki.androidplayground.sample.OkHttpSample.addLoggingInterceptor
import com.github.tatsuyafujisaki.androidplayground.sample.OkHttpSample.addPeekingRequestInterceptor
import com.github.tatsuyafujisaki.androidplayground.sample.OkHttpSample.addPeekingResponseInterceptor
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

fun createOkHttpClient(): OkHttpClient =
    OkHttpClient
        .Builder()
        .addExtraHeadersInterceptor()
        .apply {
            if (BuildConfig.DEBUG) {
                addLoggingInterceptor()
                addPeekingResponseInterceptor()
                addPeekingRequestInterceptor()
            }
        }
        .build()

fun createJsonPlaceholderService(
    json: Json,
    okHttpClient: OkHttpClient,
): JsonPlaceholderService =
    Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create<JsonPlaceholderService>()
