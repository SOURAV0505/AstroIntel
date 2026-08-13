package com.astrointel.jyotish.domain.geo

import com.astrointel.jyotish.domain.model.BirthData
import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.zone.ZoneRulesException
import kotlin.math.abs
import kotlin.math.round

/**
 * Resolves civil birth time → UTC offset using IANA zone IDs (DST-aware).
 * Falls back to a fixed offset when the zone is missing or invalid.
 */
object TimezoneResolver {

    data class ResolvedOffset(
        val offsetHours: Double,
        val zoneId: String?,
        val isDst: Boolean,
        val label: String,
        val usedFallback: Boolean
    )

    fun resolve(
        zoneId: String?,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int = 0,
        fallbackOffsetHours: Double
    ): ResolvedOffset {
        val id = zoneId?.trim().orEmpty()
        if (id.isEmpty()) {
            return ResolvedOffset(
                offsetHours = fallbackOffsetHours,
                zoneId = null,
                isDst = false,
                label = formatOffsetLabel(fallbackOffsetHours) + " (fixed)",
                usedFallback = true
            )
        }
        return try {
            val zone = ZoneId.of(id)
            val ldt = LocalDateTime.of(year, month, day, hour, minute, second.coerceIn(0, 59))
            val zdt = ldt.atZone(zone)
            val offsetSec = zdt.offset.totalSeconds
            val hours = offsetSec / 3600.0
            val dst = zone.rules.isDaylightSavings(zdt.toInstant())
            ResolvedOffset(
                offsetHours = hours,
                zoneId = id,
                isDst = dst,
                label = buildString {
                    append(id)
                    append(" · ")
                    append(formatOffsetLabel(hours))
                    if (dst) append(" · DST")
                },
                usedFallback = false
            )
        } catch (_: DateTimeException) {
            ResolvedOffset(
                offsetHours = fallbackOffsetHours,
                zoneId = id,
                isDst = false,
                label = formatOffsetLabel(fallbackOffsetHours) + " (zone invalid → fixed)",
                usedFallback = true
            )
        } catch (_: ZoneRulesException) {
            ResolvedOffset(
                offsetHours = fallbackOffsetHours,
                zoneId = id,
                isDst = false,
                label = formatOffsetLabel(fallbackOffsetHours) + " (zone invalid → fixed)",
                usedFallback = true
            )
        }
    }

    fun effectiveOffsetHours(birth: BirthData): Double {
        if (birth.timezoneId.isBlank()) return birth.timezoneOffsetHours
        return resolve(
            zoneId = birth.timezoneId,
            year = birth.year,
            month = birth.month,
            day = birth.day,
            hour = birth.hour,
            minute = birth.minute,
            second = birth.second,
            fallbackOffsetHours = birth.timezoneOffsetHours
        ).offsetHours
    }

    fun describeBirth(birth: BirthData): String {
        if (birth.timezoneId.isBlank()) {
            return formatOffsetLabel(birth.timezoneOffsetHours) + " (fixed offset)"
        }
        return resolve(
            birth.timezoneId,
            birth.year, birth.month, birth.day,
            birth.hour, birth.minute, birth.second,
            birth.timezoneOffsetHours
        ).label
    }

    fun formatOffsetLabel(offsetHours: Double): String {
        val sign = if (offsetHours >= 0) "+" else "-"
        val abs = abs(offsetHours)
        val h = abs.toInt()
        val m = round((abs - h) * 60.0).toInt()
        return if (m == 0) "UTC$sign$h" else "UTC$sign$h:${"%02d".format(m)}"
    }

    /** Pretty offset for form field (e.g. 5.5, -4.0, 5.75). */
    fun formatOffsetField(offsetHours: Double): String {
        val rounded = round(offsetHours * 100.0) / 100.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}
