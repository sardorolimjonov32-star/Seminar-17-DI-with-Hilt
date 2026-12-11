package com.example.sem16.di

import javax.inject.Qualifier
import kotlin.annotation.AnnotationRetention.BINARY

@Qualifier @Retention(BINARY) annotation class ApiClient
@Qualifier @Retention(BINARY) annotation class DownloadClient
@Qualifier @Retention(BINARY) annotation class BaseUrl
@Qualifier @Retention(BINARY) annotation class IoDispatcher
