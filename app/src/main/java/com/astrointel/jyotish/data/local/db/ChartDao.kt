package com.astrointel.jyotish.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChartDao {
    @Query("SELECT * FROM saved_charts ORDER BY isFavorite DESC, updatedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<SavedChartEntity>>

    @Query("SELECT * FROM saved_charts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavedChartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedChartEntity)

    @Query("DELETE FROM saved_charts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM saved_charts")
    suspend fun deleteAll()

    @Query("UPDATE saved_charts SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean, updatedAt: Long)
}
