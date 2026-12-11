package com.example.sem16.data

import com.example.sem16.domain.GitHubUser
import retrofit2.http.GET
import retrofit2.http.Path

interface GitHubService {
    @GET("users/{username}") suspend fun user(@Path("username") username: String): GitHubUser
}
