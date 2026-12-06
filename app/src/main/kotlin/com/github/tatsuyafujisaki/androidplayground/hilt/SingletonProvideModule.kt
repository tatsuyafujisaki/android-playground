package com.github.tatsuyafujisaki.androidplayground.hilt

import com.github.tatsuyafujisaki.androidplayground.network.JsonPlaceholderService
import com.github.tatsuyafujisaki.androidplayground.network.createJsonPlaceholderService
import com.github.tatsuyafujisaki.androidplayground.network.createOkHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object SingletonProvideModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = createOkHttpClient()

    @Provides
    @Singleton
    fun provideJsonPlaceholderService(
        json: Json,
        okHttpClient: OkHttpClient,
    ): JsonPlaceholderService = createJsonPlaceholderService(json, okHttpClient)
}
