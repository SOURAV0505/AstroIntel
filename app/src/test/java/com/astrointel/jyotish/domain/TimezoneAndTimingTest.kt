package com.astrointel.jyotish.domain

import com.astrointel.jyotish.domain.decision.TimingWindows
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.geo.TimezoneResolver
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.model.VimshottariPeriod
import com.astrointel.jyotish.domain.model.CharaDashaPeriod
import com.astrointel.jyotish.domain.model.Rashi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TimezoneAndTimingTest {

    @Test
    fun londonSummerUsesBstOffset() {
        // 15 Jul 1990 12:00 Europe/London should be UTC+1 (BST)
        val r = TimezoneResolver.resolve(
            zoneId = "Europe/London",
            year = 1990, month = 7, day = 15,
            hour = 12, minute = 0, second = 0,
            fallbackOffsetHours = 0.0
        )
        assertEquals(1.0, r.offsetHours, 0.01)
        assertTrue(r.isDst)
        assertTrue(!r.usedFallback)
    }

    @Test
    fun londonWinterUsesGmtOffset() {
        val r = TimezoneResolver.resolve(
            zoneId = "Europe/London",
            year = 1990, month = 1, day = 15,
            hour = 12, minute = 0, second = 0,
            fallbackOffsetHours = 0.0
        )
        assertEquals(0.0, r.offsetHours, 0.01)
        assertTrue(!r.isDst)
    }

    @Test
    fun newYorkSummerUsesEdt() {
        val r = TimezoneResolver.resolve(
            zoneId = "America/New_York",
            year = 2000, month = 7, day = 4,
            hour = 10, minute = 0, second = 0,
            fallbackOffsetHours = -5.0
        )
        assertEquals(-4.0, r.offsetHours, 0.01)
        assertTrue(r.isDst)
    }

    @Test
    fun kolkataStaysFixedFiveThirty() {
        val r = TimezoneResolver.resolve(
            zoneId = "Asia/Kolkata",
            year = 1990, month = 5, day = 15,
            hour = 10, minute = 30, second = 0,
            fallbackOffsetHours = 5.5
        )
        assertEquals(5.5, r.offsetHours, 0.01)
        assertTrue(!r.isDst)
    }

    @Test
    fun ganitaJdDiffersWhenDstOffsetWouldBeWrong() {
        // Same civil time: if we wrongly used UTC+0 in July London, JD should differ from BST+1
        val withZone = BirthData(
            year = 1990, month = 7, day = 15,
            hour = 12, minute = 0, second = 0,
            latitude = 51.5, longitude = -0.12,
            timezoneOffsetHours = 0.0, // stale fallback on purpose
            placeName = "London",
            precision = TimePrecision.PRECISE,
            timezoneId = "Europe/London"
        )
        val fixedWrong = withZone.copy(timezoneId = "", timezoneOffsetHours = 0.0)
        val jdZone = GanitaEngine.julianDayForBirth(withZone)
        val jdFixed = GanitaEngine.julianDayForBirth(fixedWrong)
        // 1 hour = 1/24 day
        assertTrue(abs(jdZone - jdFixed - (1.0 / 24.0)) < 1e-6 || abs(jdFixed - jdZone - (1.0 / 24.0)) < 1e-6)
    }

    @Test
    fun timingIntersectOverlaps() {
        val a = listOf(
            TimingWindows.Interval(100.0, 200.0, "Maha Ju"),
            TimingWindows.Interval(250.0, 300.0, "Maha Ve")
        )
        val b = listOf(
            TimingWindows.Interval(150.0, 180.0, "Chara Leo"),
            TimingWindows.Interval(260.0, 400.0, "Chara Virgo")
        )
        val hits = TimingWindows.intersect(a, b)
        assertEquals(2, hits.size)
        assertEquals(150.0, hits[0].startJd, 0.0)
        assertEquals(180.0, hits[0].endJd, 0.0)
        assertEquals(260.0, hits[1].startJd, 0.0)
        assertEquals(300.0, hits[1].endJd, 0.0)
    }

    @Test
    fun timingBuildLinesNonEmpty() {
        val now = System.currentTimeMillis() / 86400000.0 + 2440587.5
        val vim = listOf(
            VimshottariPeriod(
                lord = Planet.JUPITER,
                startJd = now - 100,
                endJd = now + 400,
                startLabel = "A",
                endLabel = "B",
                level = "maha"
            ),
            VimshottariPeriod(
                lord = Planet.VENUS,
                startJd = now,
                endJd = now + 50,
                startLabel = "C",
                endLabel = "D",
                level = "antar",
                parentLord = Planet.JUPITER
            )
        )
        val chara = listOf(
            CharaDashaPeriod(
                sign = Rashi.LEO,
                startJd = now - 10,
                endJd = now + 200,
                startLabel = "E",
                endLabel = "F"
            )
        )
        val lines = TimingWindows.buildLines(
            topic = com.astrointel.jyotish.domain.model.LifeTopic.CAREER,
            vim = vim,
            chara = chara,
            topicLords = listOf(Planet.JUPITER, Planet.SUN),
            precision = TimePrecision.PRECISE,
            status = "conditional",
            currentMaha = vim.first(),
            currentAntar = vim[1]
        )
        assertTrue(lines.any { it.contains("Multi-system") || it.contains("Supportive") })
        assertTrue(lines.size >= 4)
    }
}
