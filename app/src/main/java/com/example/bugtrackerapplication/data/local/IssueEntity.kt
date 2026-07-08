package com.example.bugtrackerapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bugtrackerapplication.data.SyncStatus

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,

    val remoteId: String? = null,

    val title: String,
    val description: String,
    val priority: String,
    val status: String,

    val createdAt: Long,
    val updatedAt: Long,

    val syncStatus: SyncStatus = SyncStatus.PENDING_SYNC
)