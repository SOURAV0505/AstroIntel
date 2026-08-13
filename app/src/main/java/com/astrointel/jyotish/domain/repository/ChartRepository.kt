package com.astrointel.jyotish.domain.repository

import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.LifeTopic
import kotlinx.coroutines.flow.Flow

data class SavedChartSummary(
    val id: String,
    val title: String,
    val placeName: String,
    val birthLabel: String,
    val createdAt: Long,
    val isFavorite: Boolean,
    val topics: List<LifeTopic>,
    val statusSummary: String?
)

data class SavedChartDetail(
    val summary: SavedChartSummary,
    val birth: BirthData,
    val topics: List<LifeTopic>
)

interface ChartRepository {
    fun observeRecent(limit: Int = 50): Flow<List<SavedChartSummary>>
    suspend fun get(id: String): SavedChartDetail?
    suspend fun save(
        birth: BirthData,
        topics: List<LifeTopic>,
        bundle: ChartBundle,
        id: String? = null
    ): String

    suspend fun delete(id: String)
    suspend fun deleteAll()
    suspend fun setFavorite(id: String, favorite: Boolean)
}
