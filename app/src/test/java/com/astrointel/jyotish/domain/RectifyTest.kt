package com.astrointel.jyotish.domain

import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.rectify.BirthTimeRectifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RectifyTest {

    private val base = BirthData(
        year = 1990,
        month = 5,
        day = 15,
        hour = 10,
        minute = 30,
        second = 0,
        latitude = 28.6139,
        longitude = 77.2090,
        timezoneOffsetHours = 5.5,
        placeName = "New Delhi",
        precision = TimePrecision.APPROXIMATE,
        timezoneId = "Asia/Kolkata"
    )

    @Test
    fun scanReturnsRankedCandidates() {
        val result = BirthTimeRectifier.scan(
            base = base,
            events = listOf(
                BirthTimeRectifier.LifeEvent(2012, topic = LifeTopic.CAREER),
                BirthTimeRectifier.LifeEvent(2018, topic = LifeTopic.MARRIAGE)
            ),
            windowMinutes = 30,
            stepMinutes = 10,
            topN = 5
        )
        assertTrue(result.candidates.isNotEmpty())
        assertTrue(result.candidates.size <= 5)
        // Scores should be descending
        result.candidates.zipWithNext().forEach { (a, b) ->
            assertTrue(a.score + 1e-9 >= b.score)
        }
        val applied = BirthTimeRectifier.applyCandidate(base, result.candidates.first())
        assertEquals(TimePrecision.PRECISE, applied.precision)
    }

    @Test
    fun structureOnlyScanWorksWithoutEvents() {
        val result = BirthTimeRectifier.scan(
            base = base,
            events = emptyList(),
            windowMinutes = 20,
            stepMinutes = 10
        )
        assertTrue(result.candidates.isNotEmpty())
        assertTrue(result.candidates.first().lagna.isNotBlank())
    }
}
