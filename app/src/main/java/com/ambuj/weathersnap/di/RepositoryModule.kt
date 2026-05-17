// app/src/main/java/com/ambuj/weathersnap/di/RepositoryModule.kt
package com.ambuj.weathersnap.di

import com.ambuj.weathersnap.data.repository.ReportDraftRepositoryImpl
import com.ambuj.weathersnap.data.repository.ReportRepositoryImpl
import com.ambuj.weathersnap.data.repository.WeatherRepositoryImpl
import com.ambuj.weathersnap.domain.repository.ReportDraftRepository
import com.ambuj.weathersnap.domain.repository.ReportRepository
import com.ambuj.weathersnap.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(impl: ReportRepositoryImpl): ReportRepository

    @Binds
    @Singleton
    abstract fun bindReportDraftRepository(impl: ReportDraftRepositoryImpl): ReportDraftRepository
}
