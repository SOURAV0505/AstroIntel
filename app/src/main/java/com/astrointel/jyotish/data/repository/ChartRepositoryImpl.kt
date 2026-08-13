package com.astrointel.jyotish.data.repository

import com.astrointel.jyotish.data.local.db.ChartDao
import com.astrointel.jyotish.data.local.db.SavedChartEntity
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.repository.ChartRepository
import com.astrointel.jyotish.domain.repository.SavedChartDetail
import com.astrointel.jyotish.domain.repository.SavedChartSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChartRepositoryImpl @Inject constructor(
    private val dao: ChartDao
) : ChartRepository {

    override fun observeRecent(limit: Int): Flow<List<SavedChartSummary>> =
        dao.observeRecent(limit).map { list -> list.map { it.toSummary() } }

    override suspend fun get(id: String): SavedChartDetail? {
        val e = dao.getById(id) ?: return null
        return SavedChartDetail(
            summary = e.toSummary(),
            birth = e.toBirth(),
            topics = e.topicsCsv.toTopics()
        )
    }

    override suspend fun save(
        birth: BirthData,
        topics: List<LifeTopic>,
        bundle: ChartBundle,
        id: String?
    ): String {
        val now = System.currentTimeMillis()
        val chartId = id ?: UUID.randomUUID().toString()
        val existing = dao.getById(chartId)
        val title = "${birth.placeName} · ${birth.day}/${birth.month}/${birth.year}"
        val status = bundle.readings.values.joinToString(" · ") {
            val label = when (it.status.lowercase()) {
                "strong" -> "Indicated"
                "conditional" -> "Mixed"
                else -> "Unclear"
            }
            "${it.topic.displayName}: $label"
        }.take(200)
        dao.upsert(
            SavedChartEntity(
                id = chartId,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                title = title,
                placeName = birth.placeName,
                year = birth.year,
                month = birth.month,
                day = birth.day,
                hour = birth.hour,
                minute = birth.minute,
                second = birth.second,
                latitude = birth.latitude,
                longitude = birth.longitude,
                timezoneOffsetHours = birth.timezoneOffsetHours,
                timezoneId = birth.timezoneId,
                precision = birth.precision.name,
                chartStyle = birth.chartStyle.name,
                topicsCsv = topics.joinToString(",") { it.name },
                isFavorite = existing?.isFavorite ?: false,
                statusSummary = status.ifBlank { null }
            )
        )
        return chartId
    }

    override suspend fun delete(id: String) {
        dao.delete(id)
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        dao.setFavorite(id, favorite, System.currentTimeMillis())
    }

    private fun SavedChartEntity.toSummary() = SavedChartSummary(
        id = id,
        title = title,
        placeName = placeName,
        birthLabel = "%02d/%02d/%04d %02d:%02d".format(day, month, year, hour, minute),
        createdAt = createdAt,
        isFavorite = isFavorite,
        topics = topicsCsv.toTopics(),
        statusSummary = statusSummary
    )

    private fun SavedChartEntity.toBirth() = BirthData(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        second = second,
        latitude = latitude,
        longitude = longitude,
        timezoneOffsetHours = timezoneOffsetHours,
        placeName = placeName,
        precision = runCatching { TimePrecision.valueOf(precision) }.getOrDefault(TimePrecision.PRECISE),
        chartStyle = runCatching { ChartStyle.valueOf(chartStyle) }.getOrDefault(ChartStyle.NORTH),
        timezoneId = timezoneId
    )

    private fun String.toTopics(): List<LifeTopic> =
        split(",").mapNotNull { name ->
            runCatching { LifeTopic.valueOf(name.trim()) }.getOrNull()
        }.ifEmpty { listOf(LifeTopic.CAREER) }
}
