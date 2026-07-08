package com.example.bugtrackerapplication.data.remote

data class IssueDto(
    val id: String? = null,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)