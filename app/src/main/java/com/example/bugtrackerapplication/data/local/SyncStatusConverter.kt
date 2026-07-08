package com.example.bugtrackerapplication.data.local

import androidx.room.TypeConverter
import com.example.bugtrackerapplication.data.SyncStatus

class SyncStatusConverter {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus {
        return SyncStatus.valueOf(value)
    }
}