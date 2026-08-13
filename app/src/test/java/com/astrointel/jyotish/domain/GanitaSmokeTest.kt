package com.astrointel.jyotish.domain

import com.astrointel.jyotish.domain.decision.DecisionEngine
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.geo.PlaceDatabase
import com.astrointel.jyotish.domain.jaimini.JaiminiModule
import com.astrointel.jyotish.domain.kp.KpModule
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.CharaKaraka
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.nadi.NadiModule
import com.astrointel.jyotish.domain.parashari.Ashtakavarga
import com.astrointel.jyotish.domain.parashari.ParashariModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GanitaSmokeTest {

    private val sample = BirthData(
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
        precision = TimePrecision.PRECISE
    )

    @Test
    fun computeProducesTwelveHousesAndNinePlanets() {
        val core = GanitaEngine.compute(sample)
        assertEquals(12, core.houses.size)
        assertEquals(9, core.planets.size)
        assertTrue(core.ayanamsa in 20.0..28.0)
        assertTrue(core.lagna in 0.0..360.0)
        core.planets.forEach {
            assertTrue(it.longitude in 0.0..360.0)
            assertTrue(it.house in 1..12)
            assertTrue(it.nakshatraPada.pada in 1..4)
        }
    }

    @Test
    fun vargasIncludeShodashaSet() {
        val core = GanitaEngine.compute(sample)
        listOf("D1", "D2", "D3", "D4", "D7", "D9", "D10", "D12", "D16", "D20", "D24", "D27", "D30", "D40", "D45", "D60")
            .forEach { name ->
                assertTrue("missing $name", core.vargas.containsKey(name))
                assertEquals(9, core.vargas.getValue(name).positions.size)
            }
    }

    @Test
    fun fullReadingHasAllTopicsAndModules() {
        val bundle = DecisionEngine.fullReading(sample, LifeTopic.entries)
        assertEquals(LifeTopic.entries.size, bundle.readings.size)
        assertTrue(bundle.vimshottari.any { it.level == "maha" })
        assertEquals(9, bundle.kpPlanets.size)
        assertEquals(12, bundle.kpSignificators.size)
        assertTrue(bundle.yogas.isNotEmpty())
        assertNotNull(bundle.jaimini)
        assertNotNull(bundle.nadi)
        assertNotNull(bundle.ashtakavarga)
        assertTrue(bundle.shadbala.isNotEmpty())
        assertTrue(bundle.gochara.isNotEmpty())
        assertTrue(bundle.vargas.size >= 16)
        assertEquals(Planet.entries.size, bundle.planets.size)
        bundle.readings.values.forEach { r ->
            assertTrue(r.promise.isNotEmpty())
            assertTrue(r.obstacles.isNotEmpty())
            assertTrue(r.timing.isNotEmpty())
            assertTrue(r.remedies.isNotEmpty())
            assertEquals(4, r.systemSupports.size)
            assertTrue(r.status in setOf("strong", "conditional", "unlikely"))
        }
    }

    @Test
    fun jaiminiHasSevenKarakasAndArudhas() {
        val core = GanitaEngine.compute(sample)
        val j = JaiminiModule.analyze(core.planets, core.lagna, core.d9, core.jd)
        assertEquals(7, j.charaKarakas.size)
        assertTrue(j.charaKarakas.containsKey(CharaKaraka.AK))
        assertTrue(j.charaKarakas.containsKey(CharaKaraka.DK))
        assertEquals(12, j.arudhas.size)
        assertTrue(j.charaDasha.isNotEmpty())
        assertTrue(j.rashiDrishti.isNotEmpty())
    }

    @Test
    fun nadiChainsAndPatterns() {
        val core = GanitaEngine.compute(sample)
        val n = NadiModule.analyze(core.planets, core.houses, core.d9, core.lagna)
        assertEquals(9, n.chains.size)
        n.chains.forEach { assertTrue(it.steps.isNotEmpty()) }
        assertTrue(n.patterns.isNotEmpty())
    }

    @Test
    fun kpSignificatorsCoverTwelveHouses() {
        val table = KpModule.buildTable(sample)
        assertEquals(12, table.significators.size)
        assertEquals(12, table.cusps.size)
        val (score, notes) = KpModule.eventSupport(table, KpModule.careerHouses())
        assertTrue(score in 0.0..1.0)
        assertTrue(notes.isNotEmpty())
    }

    @Test
    fun ashtakavargaSavReasonable() {
        val core = GanitaEngine.compute(sample)
        val sav = Ashtakavarga.compute(core.planets, core.lagna)
        val total = sav.sav.sum()
        // 7 planets × 8 contributors max roughly; SAV total classically ~337
        assertTrue("SAV total $total out of range", total in 250..400)
        sav.sav.forEach { assertTrue(it in 10..50) }
    }

    @Test
    fun yogasIncludeBhangaFields() {
        val core = GanitaEngine.compute(sample)
        val yogas = ParashariModule.detectYogas(core.planets, core.lagna)
        assertTrue(yogas.size >= 10)
        assertTrue(yogas.any { it.name.contains("Gaja") })
        assertTrue(yogas.any { it.name.contains("Ruchaka") || it.name.contains("Hamsa") || it.name.contains("Shasha") })
    }

    @Test
    fun placeDatabaseSearchFindsDelhi() {
        val hits = PlaceDatabase.search("delhi")
        assertTrue(hits.isNotEmpty())
        assertTrue(hits.any { it.name.contains("Delhi", ignoreCase = true) })
        val mumbai = PlaceDatabase.search("Mum").first()
        assertTrue(mumbai.latitude in 18.0..20.0)
        assertEquals(5.5, mumbai.timezoneOffsetHours, 0.01)
    }
}
