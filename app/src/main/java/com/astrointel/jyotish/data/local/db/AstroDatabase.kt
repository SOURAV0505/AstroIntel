package com.astrointel.jyotish.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SavedChartEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AstroDatabase : RoomDatabase() {
    abstract fun chartDao(): ChartDao
}
