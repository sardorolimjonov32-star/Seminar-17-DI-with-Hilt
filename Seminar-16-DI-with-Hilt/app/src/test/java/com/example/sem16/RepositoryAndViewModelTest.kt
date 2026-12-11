package com.example.sem16

import androidx.lifecycle.SavedStateHandle
import com.example.sem16.data.GitHubService
import com.example.sem16.data.NoteDao
import com.example.sem16.data.NoteEntity
import com.example.sem16.domain.GitHubUser
import com.example.sem16.domain.Note
import com.example.sem16.domain.NoteRepository
import com.example.sem16.domain.RoomNoteRepository
import com.example.sem16.ui.NoteDetailViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

private class FakeDao : NoteDao {
    private val data = mutableListOf<NoteEntity>()
    override fun observeNotes(): Flow<List<NoteEntity>> = flowOf(data.toList())
    override suspend fun insert(note: NoteEntity): Long { val id = (data.size + 1).toLong(); data.add(note.copy(id = id)); return id }
    override suspend fun clear() { data.clear() }
}
private class FakeGitHubService : GitHubService {
    override suspend fun user(username: String) = GitHubUser(username, 42)
}

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryAndViewModelTest {
    @Test fun repositoryAddsNote() = runTest {
        val repo = RoomNoteRepository(FakeDao(), FakeGitHubService(), StandardTestDispatcher(testScheduler))
        val job = launch { repo.add("First", "Body") }
        advanceUntilIdle()
        job.join()
        assertEquals("First", repo.notes().first().first().title)
    }
    @Test fun repositoryLoadsGitHubUserThroughService() = runTest {
        val repo = RoomNoteRepository(FakeDao(), FakeGitHubService(), StandardTestDispatcher(testScheduler))
        assertEquals("octocat", repo.findGitHubUser("octocat").login)
    }
    @Test fun savedStateHandleProvidesNoteId() {
        val vm = NoteDetailViewModel(SavedStateHandle(mapOf("noteId" to 7L)), object : NoteRepository {
            override fun notes() = flowOf(emptyList<Note>())
            override suspend fun add(title: String, body: String) {}
            override suspend fun findGitHubUser(username: String) = GitHubUser(username, 1)
        })
        assertEquals(7L, vm.noteId)
    }
    @Test fun fakeServiceReturnsRequestedLogin() = runTest { assertEquals("bob", FakeGitHubService().user("bob").login) }
    @Test fun noteEntityMapsToDomain() { assertEquals(Note(3, "Title", "Text"), NoteEntity(3, "Title", "Text").toDomain()) }
    @Test fun fakeDaoStartsEmpty() = runTest { assertTrue(FakeDao().observeNotes().first().isEmpty()) }
    @Test fun fakeRepositoryAddsItem() = runTest {
        val repo = com.example.sem16.domain.FakeNoteRepository(); repo.add("Extra", "Text")
        var count = 0; repo.notes().collect { count = it.size }; assertEquals(2, count)
    }
    @Test fun noteEntityKeepsTitleAndBody() { val entity = NoteEntity(title = "A", body = "B"); assertEquals("A", entity.title); assertEquals("B", entity.body) }
    @Test fun fakeRepositoryProvidesSampleNote() = runTest {
        var title = ""; com.example.sem16.domain.FakeNoteRepository().notes().collect { title = it.first().title }; assertEquals("Welcome", title)
    }
    @Test fun detailViewModelReadsLongArgument() {
        val repo = com.example.sem16.domain.FakeNoteRepository()
        assertEquals(12L, NoteDetailViewModel(SavedStateHandle(mapOf("noteId" to 12L)), repo).noteId)
    }
}
