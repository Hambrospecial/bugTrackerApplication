package com.example.bugtrackerapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.bugtrackerapplication.data.local.BugTrackerDatabase
import com.example.bugtrackerapplication.data.remote.RetrofitClient
import com.example.bugtrackerapplication.data.repository.IssueRepository
import com.example.bugtrackerapplication.ui.IssueViewModel
import com.example.bugtrackerapplication.ui.IssueViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            BugTrackerDatabase::class.java,
            "bug_tracker_database"
        ).build()
    }

    private val repository by lazy {
        IssueRepository(
            issueDao = database.issueDao(),
            apiService = RetrofitClient.apiService
        )
    }

    private val viewModel: IssueViewModel by viewModels {
        IssueViewModelFactory(repository)
    }

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etPriority: EditText
    private lateinit var etStatus: EditText
    private lateinit var btnCreateIssue: Button
    private lateinit var btnSyncIssues: Button
    private lateinit var tvIssues: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etPriority = findViewById(R.id.etPriority)
        etStatus = findViewById(R.id.etStatus)
        btnCreateIssue = findViewById(R.id.btnCreateIssue)
        btnSyncIssues = findViewById(R.id.btnSyncIssues)
        tvIssues = findViewById(R.id.tvIssues)

        btnCreateIssue.setOnClickListener {
            createIssue()
        }

        btnSyncIssues.setOnClickListener {
            viewModel.syncIssues()
        }

        observeIssues()
    }

    private fun createIssue() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val priority = etPriority.text.toString().trim()
        val status = etStatus.text.toString().trim()

        if (title.isEmpty() || description.isEmpty()) {
            tvIssues.text = "Title and description are required."
            return
        }

        viewModel.createIssue(
            title = title,
            description = description,
            priority = priority.ifEmpty { "Medium" },
            status = status.ifEmpty { "Open" }
        )

        etTitle.text.clear()
        etDescription.text.clear()
        etPriority.text.clear()
        etStatus.text.clear()
    }

    private fun observeIssues() {
        lifecycleScope.launch {
            viewModel.issues.collect { issues ->
                if (issues.isEmpty()) {
                    tvIssues.text = "No issues yet"
                } else {
                    tvIssues.text = issues.joinToString(separator = "\n\n") { issue ->
                        """
                        Title: ${issue.title}
                        Description: ${issue.description}
                        Priority: ${issue.priority}
                        Status: ${issue.status}
                        Sync: ${issue.syncStatus}
                        """.trimIndent()
                    }
                }
            }
        }
    }
}