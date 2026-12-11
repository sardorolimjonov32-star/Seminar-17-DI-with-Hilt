package com.example.sem16.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.sem16.domain.Note

@Entity(tableName = "notes")
data class NoteEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String) {
    fun toDomain() = Note(id, title, body)
}
