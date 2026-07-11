package com.example.db

import kotlinx.coroutines.flow.Flow

class AdPosterRepository(private val adPosterDao: AdPosterDao) {
    val allConfigs: Flow<List<AdPosterConfig>> = adPosterDao.getAllConfigs()

    suspend fun insert(config: AdPosterConfig): Long {
        return adPosterDao.insertConfig(config)
    }

    suspend fun delete(config: AdPosterConfig) {
        adPosterDao.deleteConfig(config)
    }

    suspend fun deleteAll() {
        adPosterDao.deleteAllConfigs()
    }
}
