package com.example.bugtrackerapplication.data.repository

import com.example.bugtrackerapplication.data.SyncStatus
import com.example.bugtrackerapplication.data.local.IssueDao
import com.example.bugtrackerapplication.data.local.IssueEntity
import com.example.bugtrackerapplication.data.remote.IssueApiService
import com.example.bugtrackerapplication.data.remote.IssueDto

class IssueRepository(
    private val issueDao: IssueDao,
    private val apiService: IssueApiService
) {

    fun getAllIssues() = issueDao.getAllIssues()

    suspend fun createIssue(
        title: String,
        description: String,
        priority: String,
        status: String
    ) {
        val now = System.currentTimeMillis()

        val issue = IssueEntity(
            title = title,
            description = description,
            priority = priority,
            status = status,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_SYNC
        )

        issueDao.insertIssue(issue)
    }

    suspend fun updateIssue(issue: IssueEntity) {
        val updated = issue.copy(
            updatedAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING_SYNC
        )

        issueDao.updateIssue(updated)
    }

    suspend fun deleteIssue(issue: IssueEntity) {
        if (issue.remoteId == null) {
            issueDao.deleteIssue(issue)
        } else {
            issueDao.updateIssue(
                issue.copy(syncStatus = SyncStatus.DELETED_PENDING_SYNC)
            )
        }
    }

    suspend fun syncIssues() {
        val pendingIssues = issueDao.getIssuesPendingSync()

        for (issue in pendingIssues) {
            try {
                when (issue.syncStatus) {
                    SyncStatus.PENDING_SYNC,
                    SyncStatus.FAILED_SYNC -> syncCreateOrUpdate(issue)

                    SyncStatus.DELETED_PENDING_SYNC -> syncDelete(issue)

                    SyncStatus.SYNCED -> Unit
                }
            } catch (exception: Exception) {
                issueDao.updateSyncStatus(issue.localId, SyncStatus.FAILED_SYNC)
            }
        }
    }

    private suspend fun syncCreateOrUpdate(issue: IssueEntity) {
        val dto = IssueDto(
            id = issue.remoteId,
            title = issue.title,
            description = issue.description,
            priority = issue.priority,
            status = issue.status,
            createdAt = issue.createdAt,
            updatedAt = issue.updatedAt
        )

        val response = if (issue.remoteId == null) {
            apiService.createIssue(dto)
        } else {
            apiService.updateIssue(issue.remoteId, dto)
        }

        issueDao.updateIssue(
            issue.copy(
                remoteId = response.id,
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    private suspend fun syncDelete(issue: IssueEntity) {
        issue.remoteId?.let {
            apiService.deleteIssue(it)
        }

        issueDao.deleteIssue(issue)
    }
}