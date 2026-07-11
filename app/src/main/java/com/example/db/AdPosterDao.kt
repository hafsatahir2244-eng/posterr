package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AdPosterDao {
    @Query("SELECT * FROM ad_poster_configs ORDER BY timestamp DESC")
    fun getAllConfigs(): Flow<List<AdPosterConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: AdPosterConfig): Long

    @Delete
    suspend fun deleteConfig(config: AdPosterConfig)

    @Query("DELETE FROM ad_poster_configs")
    suspend fun deleteAllConfigs()
}
