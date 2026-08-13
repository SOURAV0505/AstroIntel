package com.astrointel.jyotish.domain.ganita

import com.astrointel.jyotish.domain.model.Planet
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Ephemeris facade: **Swiss Ephemeris (Moshier)** primary, pure-Kotlin Meeus fallback.
 *
 * All longitudes returned as tropical geometric longitudes (degrees).
 * Convert to sidereal with [Ayanamsa].
 */
object Ephemeris {

    data class BodyState(
        val longitude: Double,
        val latitude: Double,
        val speedDegPerDay: Double,
        val isRetrograde: Boolean
    )

    /** True when Swiss backend answered the last full-planet request. */
    @Volatile
    var lastUsedSwiss: Boolean = false
        private set

    fun planetTropical(planet: Planet, jd: Double): BodyState {
        val swiss = SwissEphemeris.planetTropical(planet, jd)
        if (swiss != null) {
            lastUsedSwiss = true
            return BodyState(swiss.longitude, swiss.latitude, swiss.speedDegPerDay, swiss.isRetrograde)
        }
        lastUsedSwiss = false
        return fallbackPlanet(planet, jd)
    }

    fun allPlanetsTropical(jd: Double): Map<Planet, BodyState> {
        val swiss = SwissEphemeris.allPlanetsTropical(jd)
        if (swiss != null) {
            lastUsedSwiss = true
            return swiss.mapValues {
                BodyState(it.value.longitude, it.value.latitude, it.value.speedDegPerDay, it.value.isRetrograde)
            }
        }
        lastUsedSwiss = false
        return Planet.entries.associateWith { fallbackPlanet(it, jd) }
    }

    /** Tropical ascendant — Swiss Placidus preferred. */
    fun ascendant(jd: Double, latitude: Double, longitude: Double): Double {
        SwissEphemeris.ascendant(jd, latitude, longitude)?.let {
            lastUsedSwiss = true
            return it
        }
        lastUsedSwiss = false
        return fallbackAscendant(jd, latitude, longitude)
    }

    fun equalHouseCusps(lagna: Double): List<Double> =
        (0 until 12).map { AstroMath.norm360(lagna + it * 30.0) }

    /**
     * Placidus cusps (tropical). Swiss Ephemeris preferred; falls back to approximation.
     */
    fun placidusCusps(jd: Double, latitude: Double, longitude: Double): List<Double> {
        SwissEphemeris.placidusHouses(jd, latitude, longitude)?.let {
            lastUsedSwiss = true
            return it.cusps
        }
        lastUsedSwiss = false
        return placidusApproxCusps(jd, latitude, longitude)
    }

    /** @deprecated use [placidusCusps] */
    fun placidusApproxCusps(jd: Double, latitude: Double, longitude: Double): List<Double> {
        val asc = fallbackAscendant(jd, latitude, longitude)
        val lst = AstroMath.localSiderealTime(jd, longitude)
        val t = (jd - 2451545.0) / 36525.0
        val eps = AstroMath.obliquity(t)
        val y = AstroMath.dsin(lst)
        val x = AstroMath.dcos(lst) * AstroMath.dcos(eps)
        val mc = AstroMath.norm360(atan2(y, x) * AstroMath.RAD)
        val cusps = MutableList(12) { 0.0 }
        cusps[0] = asc
        cusps[9] = mc
        for (i in 0 until 12) {
            if (i != 0 && i != 9) {
                cusps[i] = AstroMath.norm360(asc + i * 30.0)
            }
        }
        val arc = AstroMath.norm360(asc - mc)
        cusps[10] = AstroMath.norm360(mc + arc / 3.0)
        cusps[11] = AstroMath.norm360(mc + 2 * arc / 3.0)
        cusps[1] = AstroMath.norm360(asc + (AstroMath.norm360(mc + 180 - asc)) / 3.0)
        cusps[2] = AstroMath.norm360(asc + 2 * (AstroMath.norm360(mc + 180 - asc)) / 3.0)
        return cusps
    }

    // ── Fallback Meeus-style (legacy) ──────────────────────────────────────

    private fun fallbackPlanet(planet: Planet, jd: Double): BodyState {
        return when (planet) {
            Planet.SUN -> sun(jd)
            Planet.MOON -> moon(jd)
            Planet.MERCURY -> planetKepler(jd, MERCURY)
            Planet.VENUS -> planetKepler(jd, VENUS)
            Planet.MARS -> planetKepler(jd, MARS)
            Planet.JUPITER -> planetKepler(jd, JUPITER)
            Planet.SATURN -> planetKepler(jd, SATURN)
            Planet.RAHU -> rahu(jd)
            Planet.KETU -> {
                val r = rahu(jd)
                r.copy(longitude = AstroMath.norm360(r.longitude + 180.0))
            }
        }
    }

    private fun fallbackAscendant(jd: Double, latitude: Double, longitude: Double): Double {
        val lst = AstroMath.localSiderealTime(jd, longitude)
        val t = (jd - 2451545.0) / 36525.0
        val eps = AstroMath.obliquity(t)
        val ramc = lst
        val y = -AstroMath.dcos(ramc)
        val x = AstroMath.dsin(ramc) * AstroMath.dcos(eps) +
            AstroMath.dtan(latitude) * AstroMath.dsin(eps)
        return AstroMath.norm360(atan2(y, x) * AstroMath.RAD)
    }

    private fun sun(jd: Double): BodyState {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = AstroMath.norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = AstroMath.norm360(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * AstroMath.dsin(m) +
            (0.019993 - 0.000101 * t) * AstroMath.dsin(2 * m) +
            0.000289 * AstroMath.dsin(3 * m)
        val trueLon = AstroMath.norm360(l0 + c)
        val speed = 0.9856 + 0.0167 * AstroMath.dcos(m)
        return BodyState(trueLon, 0.0, speed, false)
    }

    private fun moon(jd: Double): BodyState {
        val t = (jd - 2451545.0) / 36525.0
        val lp = AstroMath.norm360(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = AstroMath.norm360(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = AstroMath.norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
        val mp = AstroMath.norm360(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
        val f = AstroMath.norm360(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)

        var lon = lp +
            6.289 * AstroMath.dsin(mp) +
            1.274 * AstroMath.dsin(2 * d - mp) +
            0.658 * AstroMath.dsin(2 * d) +
            0.214 * AstroMath.dsin(2 * mp) -
            0.186 * AstroMath.dsin(m) -
            0.114 * AstroMath.dsin(2 * f) +
            0.059 * AstroMath.dsin(2 * d - 2 * mp) +
            0.057 * AstroMath.dsin(2 * d - m - mp) +
            0.053 * AstroMath.dsin(2 * d + mp) +
            0.046 * AstroMath.dsin(2 * d - m) +
            0.041 * AstroMath.dsin(mp - m) -
            0.035 * AstroMath.dsin(d) -
            0.031 * AstroMath.dsin(mp + m)

        val lat = 5.128 * AstroMath.dsin(f) +
            0.280 * AstroMath.dsin(mp + f) +
            0.277 * AstroMath.dsin(mp - f) +
            0.173 * AstroMath.dsin(2 * d - f)

        lon = AstroMath.norm360(lon)
        val speed = 13.176 + 0.5 * AstroMath.dcos(mp)
        return BodyState(lon, lat, speed, false)
    }

    private fun rahu(jd: Double): BodyState {
        val t = (jd - 2451545.0) / 36525.0
        val omega = AstroMath.norm360(
            125.0445479 - 1934.1362891 * t + 0.0020754 * t * t
        )
        return BodyState(omega, 0.0, -0.05295, true)
    }

    private data class Elements(
        val a: Double,
        val e0: Double,
        val i0: Double,
        val L0: Double,
        val wbar0: Double,
        val node0: Double,
        val de: Double,
        val di: Double,
        val dL: Double,
        val dwbar: Double,
        val dnode: Double
    )

    private val MERCURY = Elements(
        0.387098, 0.205635, 7.005, 252.251, 77.456, 48.332,
        0.000020, -0.0059, 149472.674, 0.1605, -0.1254
    )
    private val VENUS = Elements(
        0.723330, 0.006773, 3.395, 181.980, 131.603, 76.680,
        -0.000041, 0.0009, 58517.815, 0.0047, -0.2777
    )
    private val MARS = Elements(
        1.523688, 0.093405, 1.850, 355.433, 336.060, 49.558,
        0.000091, -0.0074, 19140.299, 0.4444, -0.2921
    )
    private val JUPITER = Elements(
        5.20256, 0.048498, 1.303, 34.351, 14.331, 100.464,
        0.000163, -0.00198, 3034.906, 0.2125, 0.2067
    )
    private val SATURN = Elements(
        9.55475, 0.055546, 2.489, 50.077, 93.057, 113.666,
        -0.000346, 0.00168, 1222.114, 0.4514, -0.2887
    )

    private fun planetKepler(jd: Double, el: Elements): BodyState {
        val t = (jd - 2451545.0) / 36525.0
        val a = el.a
        val e = el.e0 + el.de * t
        val i = el.i0 + el.di * t
        val L = AstroMath.norm360(el.L0 + el.dL * t)
        val wbar = AstroMath.norm360(el.wbar0 + el.dwbar * t)
        val node = AstroMath.norm360(el.node0 + el.dnode * t)
        val w = AstroMath.norm360(wbar - node)
        val M = AstroMath.norm360(L - wbar)

        var E = M
        repeat(8) {
            E = M + e * AstroMath.RAD * AstroMath.dsin(E)
        }
        val xv = a * (AstroMath.dcos(E) - e)
        val yv = a * sqrt(1 - e * e) * AstroMath.dsin(E)
        val v = atan2(yv, xv) * AstroMath.RAD
        val r = sqrt(xv * xv + yv * yv)

        val xh = r * (AstroMath.dcos(node) * AstroMath.dcos(v + w) -
            AstroMath.dsin(node) * AstroMath.dsin(v + w) * AstroMath.dcos(i))
        val yh = r * (AstroMath.dsin(node) * AstroMath.dcos(v + w) +
            AstroMath.dcos(node) * AstroMath.dsin(v + w) * AstroMath.dcos(i))
        val zh = r * (AstroMath.dsin(v + w) * AstroMath.dsin(i))

        val sunLon = sun(jd).longitude
        val xe = -AstroMath.dcos(sunLon)
        val ye = -AstroMath.dsin(sunLon)

        val x = xh + xe
        val y = yh + ye
        val z = zh
        val lon = AstroMath.norm360(atan2(y, x) * AstroMath.RAD)
        val lat = atan2(z, sqrt(x * x + y * y)) * AstroMath.RAD

        val lon2 = planetKeplerLonOnly(jd + 0.5, el)
        val lon1 = planetKeplerLonOnly(jd - 0.5, el)
        val speed = AstroMath.norm180(lon2 - lon1)
        return BodyState(lon, lat, speed, speed < 0)
    }

    private fun planetKeplerLonOnly(jd: Double, el: Elements): Double {
        val t = (jd - 2451545.0) / 36525.0
        val a = el.a
        val e = el.e0 + el.de * t
        val i = el.i0 + el.di * t
        val L = AstroMath.norm360(el.L0 + el.dL * t)
        val wbar = AstroMath.norm360(el.wbar0 + el.dwbar * t)
        val node = AstroMath.norm360(el.node0 + el.dnode * t)
        val w = AstroMath.norm360(wbar - node)
        val M = AstroMath.norm360(L - wbar)
        var E = M
        repeat(6) { E = M + e * (180.0 / PI) * sin(E * PI / 180.0) }
        val xv = a * (cos(E * PI / 180.0) - e)
        val yv = a * sqrt(1 - e * e) * sin(E * PI / 180.0)
        val v = atan2(yv, xv) * 180.0 / PI
        val r = sqrt(xv * xv + yv * yv)
        val xh = r * (cos(node * PI / 180) * cos((v + w) * PI / 180) -
            sin(node * PI / 180) * sin((v + w) * PI / 180) * cos(i * PI / 180))
        val yh = r * (sin(node * PI / 180) * cos((v + w) * PI / 180) +
            cos(node * PI / 180) * sin((v + w) * PI / 180) * cos(i * PI / 180))
        val sunLon = sun(jd).longitude
        val x = xh - cos(sunLon * PI / 180)
        val y = yh - sin(sunLon * PI / 180)
        return AstroMath.norm360(atan2(y, x) * 180.0 / PI)
    }
}
