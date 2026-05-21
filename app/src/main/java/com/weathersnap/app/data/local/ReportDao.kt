package com.weathersnap.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.weathersnap.app.data.local.entity.ReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Insert
    suspend fun insertReport(report: ReportEntity): Long

    @Query("DELETE FROM weather_reports WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM weather_reports")
    suspend fun deleteAll()
}
