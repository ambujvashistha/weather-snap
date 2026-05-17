// app/src/main/java/com/ambuj/weathersnap/di/DatabaseModule.kt
package com.ambuj.weathersnap.di

import android.content.Context
import androidx.room.Room
import com.ambuj.weathersnap.data.local.AppDatabase
import com.ambuj.weathersnap.data.local.ReportDao
import com.ambuj.weathersnap.data.local.ReportDraftDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "weathersnap_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideReportDao(db: AppDatabase): ReportDao = db.reportDao()

    @Provides
    fun provideReportDraftDao(db: AppDatabase): ReportDraftDao = db.reportDraftDao()
}
