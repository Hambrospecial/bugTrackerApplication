package com.example.bugtrackerapplication.data.local

import androidx.room.*
import com.example.bugtrackerapplication.data.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {

    @Query("SELECT * FROM issues WHERE syncStatus != 'DELETED_PENDING_SYNC' ORDER BY createdAt DESC")
    fun getAllIssues(): Flow<List<IssueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: IssueEntity): Long

    @Update
    suspend fun updateIssue(issue: IssueEntity)

    @Delete
    suspend fun deleteIssue(issue: IssueEntity)

    @Query("SELECT * FROM issues WHERE syncStatus IN ('PENDING_SYNC', 'FAILED_SYNC', 'DELETED_PENDING_SYNC')")
    suspend fun getIssuesPendingSync(): List<IssueEntity>

    @Query("UPDATE issues SET syncStatus = :status WHERE localId = :localId")
    suspend fun updateSyncStatus(localId: Long, status: SyncStatus)
}