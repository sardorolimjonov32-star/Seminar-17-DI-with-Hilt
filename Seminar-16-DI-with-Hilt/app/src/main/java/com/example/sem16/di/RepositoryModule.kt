package com.example.sem16.di

import com.example.sem16.domain.NoteRepository
import com.example.sem16.domain.RoomNoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindNoteRepository(impl: RoomNoteRepository): NoteRepository
}
