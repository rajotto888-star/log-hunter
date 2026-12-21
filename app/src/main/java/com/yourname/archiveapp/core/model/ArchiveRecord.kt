package com.yourname.archiveapp.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "archive_records")
data class ArchiveRecord(
    @PrimaryKey
    val id: String,
    val timestamp: String,
    val app: String,
    val sender: String,
    val direction: String, // incoming / outgoing
    val type: String,      // text / media / call / sms
    val body: String?,
    val mediaPath: String?,
    val simSlot: Int?,
    val durationSec: Int?,
    val urgent: Boolean,
    val sha256: String,
    val syncStatus: String // pending / synced
)
