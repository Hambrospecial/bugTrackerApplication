package com.example.bugtrackerapplication.kt

import com.example.bugtrackerapplication.data.SyncStatus
import com.example.bugtrackerapplication.data.local.IssueEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class IssueRepositoryTest {

    @Test
    fun newIssueShouldHavePendingSyncStatus() {
        val issue = IssueEntity(
            title = "Login bug",
            description = "Login button is not responding",
            priority = "High",
            status = "Open",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        assertEquals(SyncStatus.PENDING_SYNC, issue.syncStatus)
    }

    @Test
    fun issueCanBeMarkedAsSynced() {
        val issue = IssueEntity(
            title = "Crash on launch",
            description = "App crashes when opened",
            priority = "Critical",
            status = "Open",
            createdAt = 1000L,
            updatedAt = 1000L,
            syncStatus = SyncStatus.PENDING_SYNC
        )

        val syncedIssue = issue.copy(
            remoteId = "server-123",
            syncStatus = SyncStatus.SYNCED
        )

        assertEquals("server-123", syncedIssue.remoteId)
        assertEquals(SyncStatus.SYNCED, syncedIssue.syncStatus)
    }

    @Test
    fun deletedRemoteIssueShouldBeMarkedForSync() {
        val issue = IssueEntity(
            localId = 1L,
            remoteId = "server-456",
            title = "UI bug",
            description = "Button overlaps text",
            priority = "Medium",
            status = "Open",
            createdAt = 1000L,
            updatedAt = 1000L,
            syncStatus = SyncStatus.SYNCED
        )

        val deletedIssue = issue.copy(
            syncStatus = SyncStatus.DELETED_PENDING_SYNC
        )

        assertEquals(SyncStatus.DELETED_PENDING_SYNC, deletedIssue.syncStatus)
    }

    @Test
    fun failedSyncIssueShouldBeMarkedAsFailedSync() {
        val issue = IssueEntity(
            title = "Network bug",
            description = "Sync fails without internet",
            priority = "High",
            status = "Open",
            createdAt = 1000L,
            updatedAt = 1000L,
            syncStatus = SyncStatus.PENDING_SYNC
        )

        val failedIssue = issue.copy(
            syncStatus = SyncStatus.FAILED_SYNC
        )

        assertEquals(SyncStatus.FAILED_SYNC, failedIssue.syncStatus)
    }
}