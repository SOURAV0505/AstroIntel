package com.astrointel.jyotish.domain.kp

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.KpCuspRow
import com.astrointel.jyotish.domain.model.KpPlanetRow
import com.astrointel.jyotish.domain.model.KpSignificatorRow
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.Nakshatra
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.Rashi

/**
 * KP: sign/star/sub lords, significator tables, Golden Rule event support, ruling planets.
 */
object KpModule {

    private val SUB_ORDER = listOf(
        Planet.KETU, Planet.VENUS, Planet.SUN, Planet.MOON, Planet.MARS,
        Planet.RAHU, Planet.JUPITER, Planet.SATURN, Planet.MERCURY
    )

    private val SUB_YEARS = mapOf(
        Planet.KETU to 7.0,
        Planet.VENUS to 20.0,
        Planet.SUN to 6.0,
        Planet.MOON to 10.0,
        Planet.MARS to 7.0,
        Planet.RAHU to 18.0,
        Planet.JUPITER to 16.0,
        Planet.SATURN to 19.0,
        Planet.MERCURY to 17.0
    )

    private const val TOTAL = 120.0
    private const val NAK_SPAN = 360.0 / 27.0

    data class KpTable(
        val planets: List<KpPlanetRow>,
        val cusps: List<KpCuspRow>,
        val significators: List<KpSignificatorRow>
    )

    fun buildTable(birth: BirthData): KpTable {
        val (houses, planets) = GanitaEngine.computeKp(birth)
        val planetRows = planets.map { p ->
            val lords = lordsAt(p.longitude)
            KpPlanetRow(
                planet = p.planet,
                longitude = p.longitude,
                signLord = lords.signLord,
                starLord = lords.starLord,
                subLord = lords.subLord,
                nakshatra = lords.nakshatra,
                house = p.house
            )
        }
        val cuspRows = houses.map { h ->
            val lords = lordsAt(h.longitude)
            KpCuspRow(
                house = h.house,
                longitude = h.longitude,
                signLord = lords.signLord,
                starLord = lords.starLord,
                subLord = lords.subLord
            )
        }
        val significators = buildSignificators(planetRows, cuspRows)
        return KpTable(planetRows, cuspRows, significators)
    }

    data class Lords(
        val signLord: Planet,
        val starLord: Planet,
        val subLord: Planet,
        val nakshatra: Nakshatra
    )

    fun lordsAt(longitude: Double): Lords {
        val lon = AstroMath.norm360(longitude)
        val signLord = Rashi.fromIndex(AstroMath.signIndex(lon)).lord
        val np = GanitaEngine.nakshatraPada(lon)
        val starLord = np.nakshatra.lord
        val subLord = subLordAt(lon)
        return Lords(signLord, starLord, subLord, np.nakshatra)
    }

    fun subLordAt(longitude: Double): Planet {
        val lon = AstroMath.norm360(longitude)
        val nakIndex = (lon / NAK_SPAN).toInt().coerceIn(0, 26)
        val within = lon - nakIndex * NAK_SPAN
        val starLord = Nakshatra.fromIndex(nakIndex).lord

        var startIdx = SUB_ORDER.indexOf(starLord)
        if (startIdx < 0) startIdx = 0
        var cursor = 0.0
        repeat(9) { i ->
            val lord = SUB_ORDER[(startIdx + i) % 9]
            val width = NAK_SPAN * (SUB_YEARS.getValue(lord) / TOTAL)
            if (within < cursor + width) return lord
            cursor += width
        }
        return starLord
    }

    /**
     * Level-1..4 style significators:
     * 1) Occupants of house
     * 2) Planets in stars of occupants
     * 3) Lord of house
     * 4) Planets in stars of lord
     */
    fun buildSignificators(
        planets: List<KpPlanetRow>,
        cusps: List<KpCuspRow>
    ): List<KpSignificatorRow> {
        return (1..12).map { h ->
            val occupants = planets.filter { it.house == h }.map { it.planet }
            val byStarOcc = planets.filter { row ->
                occupants.any { occ -> row.starLord == occ }
            }.map { it.planet }.distinct()
            val lord = cusps.firstOrNull { it.house == h }?.signLord
            val byLord = listOfNotNull(lord)
            val byStarLord = if (lord != null) {
                planets.filter { it.starLord == lord }.map { it.planet }.distinct()
            } else emptyList()
            KpSignificatorRow(
                house = h,
                byOccupation = occupants,
                byStarOfOccupant = byStarOcc,
                byLordship = byLord,
                byStarOfLord = byStarLord
            )
        }
    }

    /**
     * KP Golden Rule: sub-lord of relevant cusp is final authority.
     * Support if sub is significator of fruitful houses and not solely of denial houses.
     */
    fun eventSupport(
        table: KpTable,
        eventHouses: List<Int>,
        denialHouses: List<Int> = listOf(6, 8, 12)
    ): Pair<Double, List<String>> {
        val notes = mutableListOf<String>()
        var score = 0.42
        var fruitfulHits = 0
        var denialHits = 0

        eventHouses.forEach { h ->
            val cusp = table.cusps.firstOrNull { it.house == h } ?: return@forEach
            val sub = cusp.subLord
            notes += "H$h cusp sub-lord: ${sub.displayName} (star ${cusp.starLord.shortName}, sign ${cusp.signLord.shortName})"

            val sigHouses = housesSignifiedBy(table, sub)
            notes += "  → ${sub.displayName} signifies houses: ${sigHouses.sorted().joinToString()}"

            val fruit = sigHouses.any { it in eventHouses }
            val deny = sigHouses.any { it in denialHouses } && sigHouses.none { it in eventHouses }

            when {
                fruit && !deny -> {
                    score += 0.14
                    fruitfulHits++
                    notes += "  ✓ Sub-lord fructifies event houses (Golden Rule support)"
                }
                fruit && deny -> {
                    score += 0.05
                    notes += "  ~ Mixed: sub signifies both fruit and denial houses"
                }
                deny -> {
                    score -= 0.12
                    denialHits++
                    notes += "  ✗ Sub-lord leans denial houses $denialHouses"
                }
                else -> notes += "  · Weak/indirect link for house $h"
            }
        }

        // Planet-level: if event-house star lords appear strong
        val starSupport = table.planets.count { it.house in eventHouses && it.subLord in table.planets.map { p -> p.planet } }
        if (starSupport > 0) score += 0.05

        score = score.coerceIn(0.0, 1.0)
        notes += "KP Golden Rule: planet shows promise, star gives direction, sub decides manifestation."
        notes += "Summary: fruitful=$fruitfulHits denial=$denialHits score=${"%.0f".format(score * 100)}%"
        return score to notes
    }

    fun housesSignifiedBy(table: KpTable, planet: Planet): Set<Int> {
        val result = mutableSetOf<Int>()
        table.significators.forEach { row ->
            if (planet in row.byOccupation || planet in row.byStarOfOccupant ||
                planet in row.byLordship || planet in row.byStarOfLord
            ) {
                result += row.house
            }
        }
        // also houses occupied
        table.planets.filter { it.planet == planet }.forEach { result += it.house }
        return result
    }

    /**
     * Ruling planets (day lord + lagna star/sub + moon star) — for horary/rectification later.
     */
    fun rulingPlanets(birth: BirthData, table: KpTable): List<String> {
        val localHours = birth.hour + birth.minute / 60.0 + birth.second / 3600.0
        // day of week from JD approx
        val jd = com.astrointel.jyotish.domain.ganita.AstroMath.julianDay(
            birth.year, birth.month, birth.day + (localHours - birth.timezoneOffsetHours) / 24.0
        )
        val dayLord = dayLordFromJd(jd)
        val lagnaCusp = table.cusps.firstOrNull { it.house == 1 }
        val moon = table.planets.firstOrNull { it.planet == Planet.MOON }
        return buildList {
            add("Day lord: ${dayLord.displayName}")
            if (lagnaCusp != null) {
                add("Lagna star: ${lagnaCusp.starLord.displayName}")
                add("Lagna sub: ${lagnaCusp.subLord.displayName}")
            }
            if (moon != null) {
                add("Moon star: ${moon.starLord.displayName}")
                add("Moon sub: ${moon.subLord.displayName}")
            }
        }
    }

    private fun dayLordFromJd(jd: Double): Planet {
        // JD 0 was Monday in some conventions; use known: JD 2451545 (2000-01-01) was Saturday
        val dayIndex = Math.floorMod((jd + 1.5).toInt(), 7)
        return listOf(
            Planet.SUN, Planet.MOON, Planet.MARS, Planet.MERCURY,
            Planet.JUPITER, Planet.VENUS, Planet.SATURN
        )[dayIndex]
    }

    fun housesForTopic(topic: LifeTopic): List<Int> = when (topic) {
        LifeTopic.CAREER -> listOf(10, 6, 2, 11)
        LifeTopic.MARRIAGE -> listOf(7, 2, 11)
        LifeTopic.HEALTH -> listOf(1, 6, 8)
        LifeTopic.FINANCE -> listOf(2, 11, 5, 9)
        LifeTopic.CHILDREN -> listOf(5, 2, 11)
        LifeTopic.FOREIGN_TRAVEL -> listOf(9, 12, 3, 7)
        LifeTopic.SPIRITUAL -> listOf(9, 12, 5, 1)
    }

    fun denialForTopic(topic: LifeTopic): List<Int> = when (topic) {
        LifeTopic.MARRIAGE -> listOf(6, 10, 12) // sometimes 10 delays
        LifeTopic.HEALTH -> listOf(6, 8, 12)
        LifeTopic.FOREIGN_TRAVEL -> listOf(4, 8) // strong roots / obstacles
        else -> listOf(6, 8, 12)
    }

    fun careerHouses() = housesForTopic(LifeTopic.CAREER)
    fun marriageHouses() = housesForTopic(LifeTopic.MARRIAGE)
}
