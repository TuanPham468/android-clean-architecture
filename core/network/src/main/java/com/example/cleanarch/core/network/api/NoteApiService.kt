package com.example.cleanarch.core.network.api

import com.example.cleanarch.core.network.dto.NoteDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface NoteApiService {

    @GET("notes")
    suspend fun getNotes(): List<NoteDto>

    @GET("notes/{id}")
    suspend fun getNoteById(@Path("id") id: Long): NoteDto

    @POST("notes")
    suspend fun createNote(@Body note: NoteDto): NoteDto

    @PUT("notes/{id}")
    suspend fun updateNote(@Path("id") id: Long, @Body note: NoteDto): NoteDto

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Long)
}
