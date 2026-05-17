// app/src/main/java/com/ambuj/weathersnap/data/local/AppDatabase.kt
package com.ambuj.weathersnap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ambuj.weathersnap.data.local.entity.ReportDraftEntity
import com.ambuj.weathersnap.data.local.entity.ReportEntity

@Database(
    entities = [ReportEntity::class, ReportDraftEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
    abstract fun reportDraftDao(): ReportDraftDao
}
