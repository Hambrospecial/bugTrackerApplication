package com.example.bugtrackerapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bugtrackerapplication.data.local.IssueEntity
import com.example.bugtrackerapplication.data.repository.IssueRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueViewModel(
    private val repository: IssueRepository
) : ViewModel() {

    val issues = repository.getAllIssues()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun createIssue(
        title: String,
        description: String,
        priority: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.createIssue(
                title = title,
                description = description,
                priority = priority,
                status = status
            )
        }
    }

    fun deleteIssue(issue: IssueEntity) {
        viewModelScope.launch {
            repository.deleteIssue(issue)
        }
    }

    fun syncIssues() {
        viewModelScope.launch {
            repository.syncIssues()
        }
    }
}