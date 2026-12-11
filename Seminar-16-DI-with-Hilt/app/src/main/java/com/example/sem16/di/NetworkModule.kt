package com.example.sem16.di

import com.example.sem16.data.GitHubService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton @ApiClient fun apiClient(): OkHttpClient =
        OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build().also { println("created API client") }

    @Provides @Singleton @DownloadClient fun downloadClient(): OkHttpClient =
        OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build().also { println("created download client") }

    @Provides @BaseUrl fun baseUrl(): String = "https://api.github.com/"
    @Provides @IoDispatcher fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides @Singleton fun retrofit(@ApiClient client: OkHttpClient, @BaseUrl baseUrl: String): Retrofit =
        Retrofit.Builder().baseUrl(baseUrl).client(client).addConverterFactory(GsonConverterFactory.create()).build()
            .also { println("created Retrofit") }

    @Provides @Singleton fun githubService(retrofit: Retrofit): GitHubService = retrofit.create(GitHubService::class.java)
}
