package com.example.cleanarch.core.network.dto

import com.google.gson.annotations.SerializedName

data class NoteDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("is_pinned") val isPinned: Boolean,
)
