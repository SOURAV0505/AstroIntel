package com.astrointel.jyotish.domain.ganita

import com.astrointel.jyotish.domain.model.Planet
import swisseph.SweConst
import swisseph.SweDate
import swisseph.SwissEph
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Thread-safe Swiss Ephemeris facade (Thomas Mack Java port).
 *
 * Default calculation mode is **Moshier** (SEFLG_MOSEPH): pure analytic, offline,
 * no .se1 data files required. Accuracy is typically within arcminutes for major
 * planets — far better than the legacy Meeus fallback, suitable for multi-system
 * Jyotish structure and golden-chart regression.
 *
 * Optional SE ephemeris directory can be set via [configureEphePath] for SWIEPH mode
 * when sepl/semo files are later bundled.
 */
object SwissEphemeris {

    enum class EngineMode {
        /** Analytic Moshier — always available offline */
        MOSHIER,
        /** Swiss Ephemeris files (sepl_*.se1 etc.) when path is configured */
        SWISS_FILES
    }

    data class BodyState(
        val longitude: Double,
        val latitude: Double,
        val speedDegPerDay: Double,
        val isRetrograde: Boolean
    )

    data class HouseSystemResult(
        /** Cusps for houses 1..12 (index 0 unused — SE uses 1-based cusps[1..12]) */
        val cusps: List<Double>,
        val ascendant: Double,
        val mc: Double,
        val armc: Double,
        val vertex: Double
    )

    private val lock = Any()
    private val initialized = AtomicBoolean(false)
    private var engine: SwissEph? = null
    private var mode: EngineMode = EngineMode.MOSHIER
    private var ephePath: String? = null
    private var lastError: String? = null

    val isAvailable: Boolean
        get() = ensureEngine() != null

    val engineMode: EngineMode
        get() {
            ensureEngine()
            return mode
        }

    val version: String
        get() = synchronized(lock) {
            ensureEngine()?.swe_version() ?: "unavailable"
        }

    val lastErrorMessage: String?
        get() = lastError

    /**
     * Point to a directory containing sepl_*.se1 / semo_*.se1 for higher accuracy.
     * Call before first calculation (or will re-init on next [ensureEngine] after reset).
     */
    fun configureEphePath(path: String?) {
        synchronized(lock) {
            if (path == ephePath) return
            ephePath = path
            closeUnlocked()
            initialized.set(false)
        }
    }

    fun reset() {
        synchronized(lock) {
            closeUnlocked()
            initialized.set(false)
            lastError = null
        }
    }

    private fun closeUnlocked() {
        try {
            engine?.swe_close()
        } catch (_: Exception) {
        }
        engine = null
    }

    private fun ensureEngine(): SwissEph? {
        if (initialized.get() && engine != null) return engine
        synchronized(lock) {
            if (initialized.get() && engine != null) return engine
            return try {
                val path = ephePath
                val se = if (!path.isNullOrBlank() && File(path).isDirectory) {
                    SwissEph(path).also {
                        mode = EngineMode.SWISS_FILES
                    }
                } else {
                    SwissEph().also {
                        mode = EngineMode.MOSHIER
                    }
                }
                engine = se
                initialized.set(true)
                lastError = null
                se
            } catch (e: Exception) {
                lastError = e.message
                engine = null
                initialized.set(true)
                null
            }
        }
    }

    private fun iflag(): Int {
        val base = SweConst.SEFLG_SPEED
        return when (mode) {
            EngineMode.SWISS_FILES -> base or SweConst.SEFLG_SWIEPH
            EngineMode.MOSHIER -> base or SweConst.SEFLG_MOSEPH
        }
    }

    private fun seBody(planet: Planet): Int = when (planet) {
        Planet.SUN -> SweConst.SE_SUN
        Planet.MOON -> SweConst.SE_MOON
        Planet.MERCURY -> SweConst.SE_MERCURY
        Planet.VENUS -> SweConst.SE_VENUS
        Planet.MARS -> SweConst.SE_MARS
        Planet.JUPITER -> SweConst.SE_JUPITER
        Planet.SATURN -> SweConst.SE_SATURN
        Planet.RAHU -> SweConst.SE_TRUE_NODE
        Planet.KETU -> SweConst.SE_TRUE_NODE // opposite applied after
    }

    /**
     * Tropical geometric longitude/latitude/speed for [planet] at UT Julian day.
     */
    fun planetTropical(planet: Planet, jdUt: Double): BodyState? {
        val se = ensureEngine() ?: return null
        synchronized(lock) {
            return try {
                val xx = DoubleArray(6)
                val serr = StringBuffer()
                val body = seBody(planet)
                val rc = se.swe_calc_ut(jdUt, body, iflag(), xx, serr)
                if (rc < 0) {
                    lastError = serr.toString()
                    return null
                }
                var lon = AstroMath.norm360(xx[0])
                val lat = xx[1]
                var speed = xx[3]
                if (planet == Planet.KETU) {
                    lon = AstroMath.norm360(lon + 180.0)
                    // Ketu speed same magnitude, same retro sense as node
                }
                BodyState(
                    longitude = lon,
                    latitude = if (planet == Planet.KETU) -lat else lat,
                    speedDegPerDay = speed,
                    isRetrograde = speed < 0.0
                )
            } catch (e: Exception) {
                lastError = e.message
                null
            }
        }
    }

    fun allPlanetsTropical(jdUt: Double): Map<Planet, BodyState>? {
        val map = LinkedHashMap<Planet, BodyState>()
        for (p in Planet.entries) {
            map[p] = planetTropical(p, jdUt) ?: return null
        }
        return map
    }

    /**
     * Sidereal ayanamsa degrees (SE official mode).
     */
    fun ayanamsa(jdUt: Double, mode: Ayanamsa.Mode): Double? {
        val se = ensureEngine() ?: return null
        synchronized(lock) {
            return try {
                val sidm = when (mode) {
                    Ayanamsa.Mode.LAHIRI -> SweConst.SE_SIDM_LAHIRI
                    Ayanamsa.Mode.KP -> SweConst.SE_SIDM_KRISHNAMURTI
                }
                se.swe_set_sid_mode(sidm)
                se.swe_get_ayanamsa_ut(jdUt)
            } catch (e: Exception) {
                lastError = e.message
                null
            }
        }
    }

    /**
     * Tropical Placidus house cusps + angles.
     * [geoLon] east-positive degrees, [geoLat] north-positive.
     */
    fun placidusHouses(jdUt: Double, geoLat: Double, geoLon: Double): HouseSystemResult? {
        val se = ensureEngine() ?: return null
        synchronized(lock) {
            return try {
                val cuspsArr = DoubleArray(13)
                val ascmc = DoubleArray(10)
                // iflag for houses: ephemeris selection only (no SPEED)
                val hflag = when (mode) {
                    EngineMode.SWISS_FILES -> SweConst.SEFLG_SWIEPH
                    EngineMode.MOSHIER -> SweConst.SEFLG_MOSEPH
                }
                // hsys 'P' = Placidus (SE_HSYS_PLACIDUS == 80)
                val rc = se.swe_houses(
                    jdUt,
                    hflag,
                    geoLat,
                    geoLon,
                    SweConst.SE_HSYS_PLACIDUS,
                    cuspsArr,
                    ascmc
                )
                // swe_houses returns OK as 0; negative is error in some ports
                if (rc < 0) {
                    lastError = "swe_houses rc=$rc"
                    return null
                }
                val list = (1..12).map { AstroMath.norm360(cuspsArr[it]) }
                HouseSystemResult(
                    cusps = list,
                    ascendant = AstroMath.norm360(ascmc[0]),
                    mc = AstroMath.norm360(ascmc[1]),
                    armc = AstroMath.norm360(ascmc[2]),
                    vertex = AstroMath.norm360(ascmc[3])
                )
            } catch (e: Exception) {
                lastError = e.message
                null
            }
        }
    }

    /** Tropical ascendant (Lagna) via Placidus house calculation. */
    fun ascendant(jdUt: Double, geoLat: Double, geoLon: Double): Double? =
        placidusHouses(jdUt, geoLat, geoLon)?.ascendant

    /**
     * Convert civil UTC date-time to Julian Day UT via Swiss Date (Gregorian).
     * [hourUt] is decimal hours UT (0–24).
     */
    fun julianDayUt(year: Int, month: Int, day: Int, hourUt: Double): Double {
        return SweDate.getJulDay(year, month, day, hourUt, SweDate.SE_GREG_CAL)
    }

    /**
     * Local civil time → UT Julian Day.
     * [timezoneOffsetHours] east-of-Greenwich positive (IST = +5.5).
     */
    fun julianDayFromLocal(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        timezoneOffsetHours: Double
    ): Double {
        val localHours = hour + minute / 60.0 + second / 3600.0
        var utHours = localHours - timezoneOffsetHours
        var y = year
        var m = month
        var d = day
        // Normalize day overflow/underflow
        while (utHours < 0.0) {
            utHours += 24.0
            val prev = previousCalendarDay(y, m, d)
            y = prev.first
            m = prev.second
            d = prev.third
        }
        while (utHours >= 24.0) {
            utHours -= 24.0
            val next = nextCalendarDay(y, m, d)
            y = next.first
            m = next.second
            d = next.third
        }
        return julianDayUt(y, m, d, utHours)
    }

    private fun previousCalendarDay(y: Int, m: Int, d: Int): Triple<Int, Int, Int> {
        val jd = SweDate.getJulDay(y, m, d, 12.0, SweDate.SE_GREG_CAL) - 1.0
        val sd = SweDate(jd, SweDate.SE_GREG_CAL)
        return Triple(sd.year, sd.month, sd.day)
    }

    private fun nextCalendarDay(y: Int, m: Int, d: Int): Triple<Int, Int, Int> {
        val jd = SweDate.getJulDay(y, m, d, 12.0, SweDate.SE_GREG_CAL) + 1.0
        val sd = SweDate(jd, SweDate.SE_GREG_CAL)
        return Triple(sd.year, sd.month, sd.day)
    }
}
