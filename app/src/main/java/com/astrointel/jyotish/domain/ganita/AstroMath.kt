package com.astrointel.jyotish.domain.ganita

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/** Shared astronomical helpers (degrees-based). */
object AstroMath {
    const val DEG = PI / 180.0
    const val RAD = 180.0 / PI

    fun norm360(x: Double): Double {
        var v = x % 360.0
        if (v < 0) v += 360.0
        return v
    }

    fun norm180(x: Double): Double {
        var v = norm360(x)
        if (v > 180.0) v -= 360.0
        return v
    }

    fun dsin(d: Double) = sin(d * DEG)
    fun dcos(d: Double) = cos(d * DEG)
    fun dtan(d: Double) = tan(d * DEG)

    fun julianDay(year: Int, month: Int, dayFraction: Double): Double {
        var y = year
        var m = month
        val d = dayFraction
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            d + b - 1524.5
    }

    fun jdToCalendar(jd: Double): Triple<Int, Int, Double> {
        val z = floor(jd + 0.5)
        val f = jd + 0.5 - z
        val a = if (z < 2299161) {
            z
        } else {
            val alpha = floor((z - 1867216.25) / 36524.25)
            z + 1 + alpha - floor(alpha / 4.0)
        }
        val b = a + 1524
        val c = floor((b - 122.1) / 365.25)
        val d = floor(365.25 * c)
        val e = floor((b - d) / 30.6001)
        val day = b - d - floor(30.6001 * e) + f
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715
        return Triple(year.toInt(), month.toInt(), day)
    }

    fun formatJdDate(jd: Double): String {
        val (y, m, d) = jdToCalendar(jd)
        val dayInt = floor(d).toInt()
        return "%04d-%02d-%02d".format(y, m, dayInt)
    }

    fun obliquity(t: Double): Double {
        // Mean obliquity of ecliptic (degrees), T centuries from J2000
        return 23.439291 - 0.0130042 * t
    }

    fun equatorialToEcliptic(ra: Double, dec: Double, obl: Double): Pair<Double, Double> {
        val x = dcos(ra) * dcos(dec)
        val y = dsin(ra) * dcos(dec) * dcos(obl) + dsin(dec) * dsin(obl)
        val z = dsin(dec) * dcos(obl) - dsin(ra) * dcos(dec) * dsin(obl)
        val lon = norm360(atan2(y, x) * RAD)
        val lat = atan2(z, sqrt(x * x + y * y)) * RAD
        return lon to lat
    }

    /** Local sidereal time in degrees. */
    fun localSiderealTime(jd: Double, longitude: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        var gmst = 280.46061837 + 360.98564736629 * (jd - 2451545.0) +
            0.000387933 * t * t - t * t * t / 38710000.0
        gmst = norm360(gmst)
        return norm360(gmst + longitude)
    }

    fun houseFromLagna(planetLon: Double, lagnaLon: Double): Int {
        val diff = norm360(planetLon - lagnaLon)
        return (floor(diff / 30.0).toInt() % 12) + 1
    }

    fun signIndex(lon: Double): Int = (floor(norm360(lon) / 30.0).toInt()) % 12

    fun degreeInSign(lon: Double): Double = norm360(lon) % 30.0

    fun angularDistance(a: Double, b: Double): Double = abs(norm180(a - b))
}
