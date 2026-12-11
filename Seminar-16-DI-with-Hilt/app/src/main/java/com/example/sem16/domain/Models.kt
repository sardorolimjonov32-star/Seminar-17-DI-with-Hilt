package com.example.sem16.domain

data class GitHubUser(val login: String, val id: Long, val avatarUrl: String? = null)
data class Note(val id: Long, val title: String, val body: String)
