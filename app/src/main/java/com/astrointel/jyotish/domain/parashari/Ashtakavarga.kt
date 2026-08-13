package com.astrointel.jyotish.domain.parashari

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.model.AshtakavargaChart
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition

/**
 * Classical Bhinnashtakavarga contribution tables (houses counted from each contributor).
 * Contributors: Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Lagna.
 */
object Ashtakavarga {

    private val CONTRIBUTORS = listOf(
        Planet.SUN, Planet.MOON, Planet.MARS, Planet.MERCURY,
        Planet.JUPITER, Planet.VENUS, Planet.SATURN
    )

    /** From each contributor (row planet), houses (1-based from contributor) that give a bindu to the column planet. */
    private val TABLES: Map<Planet, Map<Planet, Set<Int>>> = mapOf(
        Planet.SUN to mapOf(
            Planet.SUN to setOf(1, 2, 4, 7, 8, 9, 10, 11),
            Planet.MOON to setOf(3, 6, 10, 11),
            Planet.MARS to setOf(1, 2, 4, 7, 8, 9, 10, 11),
            Planet.MERCURY to setOf(3, 5, 6, 9, 10, 11, 12),
            Planet.JUPITER to setOf(5, 6, 9, 11),
            Planet.VENUS to setOf(6, 7, 12),
            Planet.SATURN to setOf(1, 2, 4, 7, 8, 9, 10, 11)
        ),
        Planet.MOON to mapOf(
            Planet.SUN to setOf(3, 6, 7, 8, 10, 11),
            Planet.MOON to setOf(1, 3, 6, 7, 10, 11),
            Planet.MARS to setOf(2, 3, 5, 6, 9, 10, 11),
            Planet.MERCURY to setOf(1, 3, 4, 5, 7, 8, 10, 11),
            Planet.JUPITER to setOf(1, 4, 7, 8, 10, 11, 12),
            Planet.VENUS to setOf(3, 4, 5, 7, 9, 10, 11),
            Planet.SATURN to setOf(3, 5, 6, 11)
        ),
        Planet.MARS to mapOf(
            Planet.SUN to setOf(3, 5, 6, 10, 11),
            Planet.MOON to setOf(3, 6, 11),
            Planet.MARS to setOf(1, 2, 4, 7, 8, 10, 11),
            Planet.MERCURY to setOf(3, 5, 6, 11),
            Planet.JUPITER to setOf(6, 10, 11, 12),
            Planet.VENUS to setOf(6, 8, 11, 12),
            Planet.SATURN to setOf(1, 4, 7, 8, 9, 10, 11)
        ),
        Planet.MERCURY to mapOf(
            Planet.SUN to setOf(5, 6, 9, 11, 12),
            Planet.MOON to setOf(2, 4, 6, 8, 10, 11),
            Planet.MARS to setOf(1, 2, 4, 7, 8, 9, 10, 11),
            Planet.MERCURY to setOf(1, 3, 5, 6, 9, 10, 11, 12),
            Planet.JUPITER to setOf(6, 8, 11, 12),
            Planet.VENUS to setOf(1, 2, 3, 4, 5, 8, 9, 11),
            Planet.SATURN to setOf(1, 2, 4, 7, 8, 9, 10, 11)
        ),
        Planet.JUPITER to mapOf(
            Planet.SUN to setOf(1, 2, 3, 4, 7, 8, 9, 10, 11),
            Planet.MOON to setOf(2, 5, 7, 9, 11),
            Planet.MARS to setOf(1, 2, 4, 7, 8, 10, 11),
            Planet.MERCURY to setOf(1, 2, 4, 5, 6, 9, 10, 11),
            Planet.JUPITER to setOf(1, 2, 3, 4, 7, 8, 10, 11),
            Planet.VENUS to setOf(2, 5, 6, 9, 10, 11),
            Planet.SATURN to setOf(3, 5, 6, 12)
        ),
        Planet.VENUS to mapOf(
            Planet.SUN to setOf(8, 11, 12),
            Planet.MOON to setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
            Planet.MARS to setOf(3, 5, 6, 9, 11, 12),
            Planet.MERCURY to setOf(3, 5, 6, 9, 11),
            Planet.JUPITER to setOf(5, 8, 9, 10, 11),
            Planet.VENUS to setOf(1, 2, 3, 4, 5, 8, 9, 10, 11),
            Planet.SATURN to setOf(3, 4, 5, 8, 9, 10, 11)
        ),
        Planet.SATURN to mapOf(
            Planet.SUN to setOf(1, 2, 4, 7, 8, 10, 11),
            Planet.MOON to setOf(3, 6, 11),
            Planet.MARS to setOf(3, 5, 6, 10, 11, 12),
            Planet.MERCURY to setOf(6, 8, 9, 10, 11, 12),
            Planet.JUPITER to setOf(5, 6, 11, 12),
            Planet.VENUS to setOf(6, 11, 12),
            Planet.SATURN to setOf(3, 5, 6, 11)
        )
    )

    /** Lagna contributions into each planet's BAV (houses from lagna). */
    private val LAGNA_TABLE: Map<Planet, Set<Int>> = mapOf(
        Planet.SUN to setOf(3, 4, 6, 10, 11, 12),
        Planet.MOON to setOf(3, 6, 10, 11),
        Planet.MARS to setOf(1, 3, 6, 10, 11),
        Planet.MERCURY to setOf(1, 2, 4, 6, 8, 10, 11),
        Planet.JUPITER to setOf(1, 2, 4, 5, 6, 7, 9, 10, 11),
        Planet.VENUS to setOf(1, 2, 3, 4, 5, 8, 9, 11),
        Planet.SATURN to setOf(1, 3, 4, 6, 10, 11)
    )

    fun compute(planets: List<PlanetPosition>, lagnaLon: Double): AshtakavargaChart {
        val byPlanet = planets.associateBy { it.planet }
        val lagnaSign = AstroMath.signIndex(lagnaLon)
        val bhinna = CONTRIBUTORS.associateWith { IntArray(12) }.toMutableMap()

        for (target in CONTRIBUTORS) {
            val points = bhinna.getValue(target)
            // from each planetary contributor
            for (contrib in CONTRIBUTORS) {
                val cPos = byPlanet[contrib] ?: continue
                val cSign = AstroMath.signIndex(cPos.longitude)
                val houses = TABLES[contrib]?.get(target) ?: emptySet()
                for (h in houses) {
                    val sign = (cSign + h - 1) % 12
                    points[sign]++
                }
            }
            // from lagna
            val lagHouses = LAGNA_TABLE[target] ?: emptySet()
            for (h in lagHouses) {
                val sign = (lagnaSign + h - 1) % 12
                points[sign]++
            }
        }

        val sav = IntArray(12)
        for (p in CONTRIBUTORS) {
            val arr = bhinna.getValue(p)
            for (i in 0 until 12) sav[i] += arr[i]
        }

        return AshtakavargaChart(bhinna = bhinna, sav = sav)
    }

    fun savForSign(chart: AshtakavargaChart, signIndex: Int): Int =
        chart.sav[Math.floorMod(signIndex, 12)]
}
