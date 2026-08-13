package com.astrointel.jyotish.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_charts")
data class SavedChartEntity(
    @PrimaryKey val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val title: String,
    val placeName: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double,
    /** IANA zone id; empty for legacy rows. */
    val timezoneId: String = "",
    val precision: String,
    val chartStyle: String,
    val topicsCsv: String,
    val isFavorite: Boolean,
    val statusSummary: String?
)
