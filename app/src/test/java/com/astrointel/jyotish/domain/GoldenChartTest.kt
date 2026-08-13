package com.astrointel.jyotish.domain

import com.astrointel.jyotish.domain.ganita.Ayanamsa
import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.ganita.Ephemeris
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.ganita.SwissEphemeris
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.TimePrecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

/**
 * Golden-chart regression suite.
 *
 * Anchors are tropical longitudes and Lahiri ayanamsa computed with the same
 * Swiss Ephemeris Moshier engine (Thomas Mack 2.01.00). Tolerances allow tiny
 * floating drift but will fail if the backend regresses or falls back to the
 * crude Meeus approximation for these epochs.
 *
 * When SE .se1 files are later bundled, re-generate anchors against SWIEPH.
 */
class GoldenChartTest {

    @Before
    fun requireSwiss() {
        Assume.assumeTrue(
            "Swiss Ephemeris JAR not on classpath",
            SwissEphemeris.isAvailable
        )
    }

    private fun angDiff(a: Double, b: Double): Double =
        abs(AstroMath.norm180(a - b))

    private fun assertLon(
        expected: Double,
        actual: Double,
        label: String,
        tolArcmin: Double = 1.0
    ) {
        val err = angDiff(expected, actual)
        val tolDeg = tolArcmin / 60.0
        assertTrue(
            "$label: expected $expected got $actual (err=${err * 60}′ > ${tolArcmin}′)",
            err <= tolDeg
        )
    }

    // ── Swiss backend smoke ────────────────────────────────────────────────

    @Test
    fun swissBackendIsMoshierByDefault() {
        assertTrue(SwissEphemeris.isAvailable)
        assertEquals(SwissEphemeris.EngineMode.MOSHIER, SwissEphemeris.engineMode)
        assertTrue(SwissEphemeris.version.startsWith("2."))
    }

    // ── J2000.0 UT noon (JD 2451545.0) ────────────────────────────────────

    @Test
    fun j2000TropicalBodiesWithinArcminute() {
        val jd = 2451545.0
        // Anchors from SwissEph Moshier swe_calc_ut
        val expected = mapOf(
            Planet.SUN to 280.368918,
            Planet.MOON to 223.323773,
            Planet.MARS to 327.963312,
            Planet.JUPITER to 25.253028,
            Planet.SATURN to 40.395637,
            Planet.RAHU to 123.952912
        )
        expected.forEach { (p, exp) ->
            val state = SwissEphemeris.planetTropical(p, jd)
            assertNotNull(state)
            assertLon(exp, state!!.longitude, "J2000 $p", tolArcmin = 0.5)
        }
        // Ketu = Rahu + 180
        val ketu = SwissEphemeris.planetTropical(Planet.KETU, jd)!!
        assertLon(123.952912 + 180.0, ketu.longitude, "J2000 KETU", tolArcmin = 0.5)
    }

    @Test
    fun j2000AyanamsaLahiriAndKp() {
        val jd = 2451545.0
        assertLon(23.857054, Ayanamsa.value(jd, Ayanamsa.Mode.LAHIRI), "Lahiri ayanamsa", 0.1)
        assertLon(23.760470, Ayanamsa.value(jd, Ayanamsa.Mode.KP), "KP ayanamsa", 0.1)
        // KP and Lahiri must differ by more than a trivial epsilon
        val d = abs(
            Ayanamsa.value(jd, Ayanamsa.Mode.LAHIRI) -
                Ayanamsa.value(jd, Ayanamsa.Mode.KP)
        )
        assertTrue("KP should differ from Lahiri (got Δ=$d°)", d > 0.05)
    }

    @Test
    fun j2000SunSiderealLahiri() {
        val jd = 2451545.0
        val sun = SwissEphemeris.planetTropical(Planet.SUN, jd)!!.longitude
        val aya = Ayanamsa.value(jd, Ayanamsa.Mode.LAHIRI)
        val sid = AstroMath.norm360(sun - aya)
        // 280.368918 - 23.857054 ≈ 256.511864 → Sagittarius
        assertLon(256.511864, sid, "J2000 Sun sidereal Lahiri", 0.5)
    }

    // ── India Independence chart: 1947-08-15 00:00 IST, New Delhi ────────

    @Test
    fun indiaIndependenceChartSidereal() {
        // 00:00 IST = 18:30 UT previous day
        val birth = BirthData(
            year = 1947, month = 8, day = 15,
            hour = 0, minute = 0, second = 0,
            latitude = 28.6139, longitude = 77.2090,
            timezoneOffsetHours = 5.5,
            placeName = "New Delhi",
            precision = TimePrecision.PRECISE
        )
        val jd = GanitaEngine.julianDayForBirth(birth)
        assertTrue("JD UT expected ~2432412.2708 got $jd", abs(jd - 2432412.270833) < 1e-4)

        val core = GanitaEngine.compute(birth)
        assertTrue(Ephemeris.lastUsedSwiss)

        // Sidereal anchors (tropical − Lahiri from same SE run)
        assertLon(23.125413, core.ayanamsa, "1947 ayanamsa", 0.2)
        assertLon(117.985428, core.planets.first { it.planet == Planet.SUN }.longitude, "1947 Sun sid", 1.0)
        assertLon(93.979939, core.planets.first { it.planet == Planet.MOON }.longitude, "1947 Moon sid", 1.0)
        assertLon(37.728678, core.lagna, "1947 Lagna sid", 2.0) // Lagna sensitive to geo

        // Structural: Independence midnight chart often cited with Cancer/Leo themes —
        // we only assert SE consistency + rashi of Sun (Cancer sidereal ~117°)
        val sunRashi = core.planets.first { it.planet == Planet.SUN }.rashi
        assertEquals("Cancer", sunRashi.displayName)
    }

    @Test
    fun indiaIndependencePlacidusCusps() {
        val jd = SwissEphemeris.julianDayFromLocal(1947, 8, 15, 0, 0, 0, 5.5)
        val houses = SwissEphemeris.placidusHouses(jd, 28.6139, 77.2090)
        assertNotNull(houses)
        assertLon(60.854091, houses!!.ascendant, "1947 ASC trop", 1.0)
        assertLon(314.575081, houses.mc, "1947 MC trop", 1.0)
        assertLon(60.854091, houses.cusps[0], "1947 cusp1", 1.0)
        assertLon(314.575081, houses.cusps[9], "1947 cusp10", 1.0)
        // 12 cusps, ascending sequence wrapping
        assertEquals(12, houses.cusps.size)
    }

    // ── App sample: Delhi 1990-05-15 10:30 IST ────────────────────────────

    @Test
    fun delhi1990SampleMatchesSwissAnchors() {
        val birth = BirthData(
            year = 1990, month = 5, day = 15,
            hour = 10, minute = 30, second = 0,
            latitude = 28.6139, longitude = 77.2090,
            timezoneOffsetHours = 5.5,
            placeName = "New Delhi",
            precision = TimePrecision.PRECISE
        )
        val jd = GanitaEngine.julianDayForBirth(birth)
        assertTrue(abs(jd - 2448026.708333) < 1e-4)

        val core = GanitaEngine.compute(birth)
        assertTrue("Engine should use Swiss", Ephemeris.lastUsedSwiss)
        assertLon(23.722501, core.ayanamsa, "1990 ayanamsa", 0.2)

        val byP = core.planets.associateBy { it.planet }
        // Sidereal = tropical − aya (anchors from GoldRef)
        assertLon(30.392370, byP.getValue(Planet.SUN).longitude, "1990 Sun", 1.0)
        assertLon(269.845528, byP.getValue(Planet.MOON).longitude, "1990 Moon", 1.0)
        assertLon(99.887950, core.lagna, "1990 Lagna", 2.0)

        // Mercury should be retrograde at this epoch per SE speed
        assertTrue(
            "Mercury expected retrograde around this date",
            byP.getValue(Planet.MERCURY).isRetrograde
        )
    }

    @Test
    fun ephemerisFacadeUsesSwissNotFallback() {
        val jd = 2451545.0
        val swissSun = SwissEphemeris.planetTropical(Planet.SUN, jd)!!.longitude
        val facadeSun = Ephemeris.planetTropical(Planet.SUN, jd).longitude
        assertLon(swissSun, facadeSun, "Facade vs Swiss sun", 0.05)
        assertTrue(Ephemeris.lastUsedSwiss)
    }

    @Test
    fun kpUsesPlacidusAndKrishnamurtiAyanamsa() {
        val birth = BirthData(
            year = 1990, month = 5, day = 15,
            hour = 10, minute = 30, second = 0,
            latitude = 28.6139, longitude = 77.2090,
            timezoneOffsetHours = 5.5,
            placeName = "New Delhi"
        )
        val (cusps, planets) = GanitaEngine.computeKp(birth)
        assertEquals(12, cusps.size)
        assertEquals(9, planets.size)
        // KP ayanamsa differs from Lahiri on same JD
        val jd = GanitaEngine.julianDayForBirth(birth)
        val lahiri = Ayanamsa.value(jd, Ayanamsa.Mode.LAHIRI)
        val kp = Ayanamsa.value(jd, Ayanamsa.Mode.KP)
        assertTrue(abs(lahiri - kp) > 0.05)
        // Placidus cusp 1 should match Swiss ASC sidereal under KP aya
        val houses = SwissEphemeris.placidusHouses(jd, 28.6139, 77.2090)!!
        val ascSidKp = AstroMath.norm360(houses.ascendant - kp)
        assertLon(ascSidKp, cusps[0].longitude, "KP ASC", 1.0)
    }

    @Test
    fun swissBetterThanLegacyMeeusForOuterPlanets() {
        // Sanity: SE Saturn at J2000 should be ~40.4°, not wildly off
        val jd = 2451545.0
        val sat = Ephemeris.planetTropical(Planet.SATURN, jd).longitude
        assertLon(40.395637, sat, "Saturn accuracy gate", 2.0)
    }
}
