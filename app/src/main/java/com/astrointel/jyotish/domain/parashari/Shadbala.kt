package com.astrointel.jyotish.domain.parashari

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi
import com.astrointel.jyotish.domain.model.ShadbalaSnapshot

/**
 * Lightweight positional/directional strength snapshot (not full Shadbala virupas).
 * Useful for relative ranking in readings until Swiss-Ephemeris temporal factors land.
 */
object Shadbala {

    private val EXALTATION = mapOf(
        Planet.SUN to Rashi.ARIES,
        Planet.MOON to Rashi.TAURUS,
        Planet.MARS to Rashi.CAPRICORN,
        Planet.MERCURY to Rashi.VIRGO,
        Planet.JUPITER to Rashi.CANCER,
        Planet.VENUS to Rashi.PISCES,
        Planet.SATURN to Rashi.LIBRA
    )

    private val DEBILITATION = mapOf(
        Planet.SUN to Rashi.LIBRA,
        Planet.MOON to Rashi.SCORPIO,
        Planet.MARS to Rashi.CANCER,
        Planet.MERCURY to Rashi.PISCES,
        Planet.JUPITER to Rashi.CAPRICORN,
        Planet.VENUS to Rashi.VIRGO,
        Planet.SATURN to Rashi.ARIES
    )

    private val OWN_SIGNS = mapOf(
        Planet.SUN to setOf(Rashi.LEO),
        Planet.MOON to setOf(Rashi.CANCER),
        Planet.MARS to setOf(Rashi.ARIES, Rashi.SCORPIO),
        Planet.MERCURY to setOf(Rashi.GEMINI, Rashi.VIRGO),
        Planet.JUPITER to setOf(Rashi.SAGITTARIUS, Rashi.PISCES),
        Planet.VENUS to setOf(Rashi.TAURUS, Rashi.LIBRA),
        Planet.SATURN to setOf(Rashi.CAPRICORN, Rashi.AQUARIUS)
    )

    /** Digbala: strongest house for each planet */
    private val DIGBALA_HOUSE = mapOf(
        Planet.SUN to 10,
        Planet.MARS to 10,
        Planet.JUPITER to 1,
        Planet.MERCURY to 1,
        Planet.MOON to 4,
        Planet.VENUS to 4,
        Planet.SATURN to 7
    )

    fun compute(planets: List<PlanetPosition>): List<ShadbalaSnapshot> {
        return planets
            .filter { it.planet != Planet.RAHU && it.planet != Planet.KETU }
            .map { pos -> score(pos) }
            .sortedByDescending { it.total }
    }

    private fun score(pos: PlanetPosition): ShadbalaSnapshot {
        val notes = mutableListOf<String>()
        var total = 0.0
        val p = pos.planet

        // Sthana (positional)
        when {
            EXALTATION[p] == pos.rashi -> {
                total += 30.0
                notes += "Exalted in ${pos.rashi.displayName}"
            }
            DEBILITATION[p] == pos.rashi -> {
                total += 5.0
                notes += "Debilitated in ${pos.rashi.displayName}"
            }
            OWN_SIGNS[p]?.contains(pos.rashi) == true -> {
                total += 22.0
                notes += "Own sign ${pos.rashi.displayName}"
            }
            else -> {
                total += 12.0
                notes += "In ${pos.rashi.displayName}"
            }
        }

        // Digbala (directional)
        val best = DIGBALA_HOUSE[p] ?: 1
        val dig = 15.0 - 2.5 * minHouseDistance(pos.house, best)
        total += dig.coerceAtLeast(0.0)
        notes += "Digbala vs H$best → ${"%.1f".format(dig.coerceAtLeast(0.0))}"

        // Kendradi
        when (pos.house) {
            1, 4, 7, 10 -> {
                total += 12.0
                notes += "Kendra placement"
            }
            5, 9 -> {
                total += 10.0
                notes += "Trikona placement"
            }
            2, 11 -> {
                total += 7.0
                notes += "Panaphara / upachaya lean"
            }
            else -> total += 4.0
        }

        // Chesta-like: retrograde classical boost for non-luminaries
        if (pos.isRetrograde && p !in listOf(Planet.SUN, Planet.MOON)) {
            total += 8.0
            notes += "Retrograde (chesta-like boost)"
        }

        // Mild degree strength (mid-sign stronger than edge for MVP)
        val deg = pos.degreeInSign
        val degScore = 5.0 - kotlin.math.abs(deg - 15.0) / 3.0
        total += degScore.coerceAtLeast(0.0)

        return ShadbalaSnapshot(planet = p, total = total, notes = notes)
    }

    private fun minHouseDistance(a: Int, b: Int): Int {
        val d = kotlin.math.abs(a - b)
        return minOf(d, 12 - d)
    }

    fun isExalted(planet: Planet, rashi: Rashi) = EXALTATION[planet] == rashi
    fun isDebilitated(planet: Planet, rashi: Rashi) = DEBILITATION[planet] == rashi
}
