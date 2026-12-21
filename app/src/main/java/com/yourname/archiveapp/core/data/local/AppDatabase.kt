package com.yourname.archiveapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yourname.archiveapp.core.model.ArchiveRecord

@Database(entities = [ArchiveRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun archiveDao(): ArchiveDao
}
