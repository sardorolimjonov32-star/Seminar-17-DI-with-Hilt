package com.example.sem16.domain

import android.util.Log
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

interface Logger { fun log(message: String) }
class LogcatLogger @Inject constructor() : Logger { override fun log(message: String) { Log.d("Seminar16", message) } }
class FileLogger @Inject constructor() : Logger { override fun log(message: String) { Log.i("Seminar16-File", "(demo only) $message") } }

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingModule {
    @Binds @Singleton abstract fun bindLogger(impl: LogcatLogger): Logger
}
