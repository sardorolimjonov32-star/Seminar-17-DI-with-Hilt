package com.example.sem16.domain

import com.example.sem16.data.GitHubService
import com.example.sem16.data.NoteDao
import com.example.sem16.data.NoteEntity
import com.example.sem16.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface NoteRepository {
    fun notes(): Flow<List<Note>>
    suspend fun add(title: String, body: String)
    suspend fun findGitHubUser(username: String): GitHubUser
}

@Singleton
class RoomNoteRepository @Inject constructor(
    private val dao: NoteDao,
    private val service: GitHubService,
    @IoDispatcher private val io: CoroutineDispatcher
) : NoteRepository {
    override fun notes(): Flow<List<Note>> = dao.observeNotes().map { rows -> rows.map { it.toDomain() } }
    override suspend fun add(title: String, body: String) = withContext(io) { dao.insert(NoteEntity(title = title, body = body)); Unit }
    override suspend fun findGitHubUser(username: String): GitHubUser = withContext(io) { service.user(username) }
}

class FakeNoteRepository : NoteRepository {
    private val items = mutableListOf(Note(1, "Welcome", "This sample comes from FakeNoteRepository."))
    override fun notes(): Flow<List<Note>> = kotlinx.coroutines.flow.flowOf(items.toList())
    override suspend fun add(title: String, body: String) { items.add(Note((items.size + 1).toLong(), title, body)) }
    override suspend fun findGitHubUser(username: String) = GitHubUser(username, 1)
}
