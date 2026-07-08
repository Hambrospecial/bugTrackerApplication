package com.example.bugtrackerapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [IssueEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(SyncStatusConverter::class)
abstract class BugTrackerDatabase : RoomDatabase() {
    abstract fun issueDao(): IssueDao
}