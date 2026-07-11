package com.example.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AdPosterConfig::class], version = 3, exportSchema = false)
abstract class AdPosterDatabase : RoomDatabase() {
    abstract fun adPosterDao(): AdPosterDao

    companion object {
        @Volatile
        private var INSTANCE: AdPosterDatabase? = null

        fun getDatabase(context: Context): AdPosterDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AdPosterDatabase::class.java,
                    "ad_poster_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
