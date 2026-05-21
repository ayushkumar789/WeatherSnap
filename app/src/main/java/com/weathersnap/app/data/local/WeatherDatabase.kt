package com.weathersnap.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.weathersnap.app.data.local.entity.ReportEntity

@Database(entities = [ReportEntity::class], version = 1, exportSchema = false)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
}
