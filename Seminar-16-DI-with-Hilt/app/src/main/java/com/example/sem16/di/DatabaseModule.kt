package com.example.sem16.di

import android.content.Context
import androidx.room.Room
import com.example.sem16.data.AppDatabase
import com.example.sem16.data.NoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "seminar16.db").build()
    @Provides fun noteDao(db: AppDatabase): NoteDao = db.noteDao()
}
