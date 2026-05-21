package com.weathersnap.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// WeatherRepository and ReportRepository use @Inject constructors, so Hilt
// auto-binds them. No explicit bindings needed.
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule
