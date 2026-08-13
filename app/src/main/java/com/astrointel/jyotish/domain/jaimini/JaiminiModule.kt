package com.astrointel.jyotish.domain.jaimini

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.model.CharaDashaPeriod
import com.astrointel.jyotish.domain.model.CharaKaraka
import com.astrointel.jyotish.domain.model.DivisionalChart
import com.astrointel.jyotish.domain.model.JaiminiBundle
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi

/**
 * Jaimini engine: Chara karakas, Arudhas, Rashi drishti, Argala, Karakamsha, Chara dasha.
 */
object JaiminiModule {

    private val KARAKA_ORDER = listOf(
        CharaKaraka.AK, CharaKaraka.AMK, CharaKaraka.BK,
        CharaKaraka.MK, CharaKaraka.PK, CharaKaraka.GK, CharaKaraka.DK
    )

    private const val DAYS_PER_YEAR = 365.2425

    fun analyze(
        planets: List<PlanetPosition>,
        lagnaLon: Double,
        d9: DivisionalChart,
        birthJd: Double
    ): JaiminiBundle {
        val karakas = charaKarakas(planets)
        val arudhas = allArudhas(planets, lagnaLon)
        val alSign = Rashi.fromIndex(arudhas.getValue(1))
        val ulSign = Rashi.fromIndex(arudhas.getValue(12))
        val ak = karakas[CharaKaraka.AK]
        val karakamsha = if (ak != null) {
            d9.positions[ak]?.rashi ?: Rashi.fromIndex(0)
        } else Rashi.fromIndex(0)

        return JaiminiBundle(
            charaKarakas = karakas,
            arudhas = arudhas,
            arudhaLagnaSign = alSign,
            upapadaSign = ulSign,
            karakamshaSign = karakamsha,
            rashiDrishti = rashiDrishtiMap(),
            argala = argalaNotes(planets, lagnaLon),
            charaDasha = charaDasha(planets, lagnaLon, birthJd)
        )
    }

    /**
     * 7-karaka scheme by descending degree-in-sign (Rahu/Ketu excluded).
     * Tie-break: higher absolute longitude wins.
     */
    fun charaKarakas(planets: List<PlanetPosition>): Map<CharaKaraka, Planet> {
        val ranked = planets
            .filter { it.planet != Planet.RAHU && it.planet != Planet.KETU }
            .sortedWith(
                compareByDescending<PlanetPosition> { it.degreeInSign }
                    .thenByDescending { it.longitude }
            )
        return KARAKA_ORDER.zip(ranked.map { it.planet }).toMap()
    }

    /**
     * Arudha of house H: from house, count as many signs as from house to its lord.
     * Exception: if Arudha falls in same or opposite house as lord, take 10th from that.
     */
    fun arudhaOfHouse(house: Int, planets: List<PlanetPosition>, lagnaLon: Double): Int {
        val houseSign = Math.floorMod(AstroMath.signIndex(lagnaLon) + house - 1, 12)
        val lord = Rashi.fromIndex(houseSign).lord
        val lordPos = planets.firstOrNull { it.planet == lord }
        val lordSign = lordPos?.let { AstroMath.signIndex(it.longitude) } ?: houseSign
        val count = Math.floorMod(lordSign - houseSign, 12)
        var arudhaSign = Math.floorMod(lordSign + count, 12)
        // Exception: not same or 7th from house sign
        val fromHouse = Math.floorMod(arudhaSign - houseSign, 12)
        if (fromHouse == 0 || fromHouse == 6) {
            arudhaSign = Math.floorMod(arudhaSign + 9, 12) // 10th from computed
        }
        return arudhaSign
    }

    fun allArudhas(planets: List<PlanetPosition>, lagnaLon: Double): Map<Int, Int> =
        (1..12).associateWith { arudhaOfHouse(it, planets, lagnaLon) }

    /** Movable aspects all fixed except adjacent; fixed aspect all movable except adjacent; dual aspect dual. */
    fun rashiAspects(from: Rashi): List<Rashi> {
        val i = from.ordinal
        return when (i % 3) {
            0 -> { // movable: aspects fixed signs except the one next to it
                Rashi.entries.filter { it.ordinal % 3 == 1 && Math.floorMod(it.ordinal - i, 12) !in listOf(1, 11) }
            }
            1 -> { // fixed → movable except adjacent
                Rashi.entries.filter { it.ordinal % 3 == 0 && Math.floorMod(it.ordinal - i, 12) !in listOf(1, 11) }
            }
            else -> { // dual → other duals
                Rashi.entries.filter { it.ordinal % 3 == 2 && it != from }
            }
        }
    }

    fun rashiDrishtiMap(): Map<Rashi, List<Rashi>> =
        Rashi.entries.associateWith { rashiAspects(it) }

    /**
     * Primary argala: 2nd, 4th, 11th from sign.
     * Secondary: 5th, 8th.
     * Obstruction: 12th, 10th, 3rd (and 9th vs secondary).
     */
    fun argalaNotes(planets: List<PlanetPosition>, lagnaLon: Double): Map<Rashi, List<String>> {
        val bySign = planets.groupBy { it.rashi }
        return Rashi.entries.associateWith { sign ->
            val idx = sign.ordinal
            fun occupants(offset: Int): List<Planet> {
                val s = Rashi.fromIndex(idx + offset - 1)
                return bySign[s]?.map { it.planet } ?: emptyList()
            }
            val notes = mutableListOf<String>()
            val primary = listOf(2, 4, 11).flatMap { occupants(it) }
            val secondary = listOf(5, 8).flatMap { occupants(it) }
            val obstruct = listOf(12, 10, 3).flatMap { occupants(it) }
            if (primary.isNotEmpty()) notes += "Primary argala: ${primary.joinToString { it.shortName }}"
            if (secondary.isNotEmpty()) notes += "Secondary argala: ${secondary.joinToString { it.shortName }}"
            if (obstruct.isNotEmpty()) notes += "Obstructing: ${obstruct.joinToString { it.shortName }}"
            if (notes.isEmpty()) notes += "No clear planetary argala"
            notes
        }
    }

    /**
     * Chara dasha: years = count from dasha sign to its lord (inclusive rules simplified).
     * Direction: odd signs forward, even backward from lagna (Parashara-Jaimini hybrid MVP).
     */
    fun charaDasha(
        planets: List<PlanetPosition>,
        lagnaLon: Double,
        birthJd: Double,
        cycles: Int = 1
    ): List<CharaDashaPeriod> {
        val lagnaSign = AstroMath.signIndex(lagnaLon)
        val oddLagna = lagnaSign % 2 == 0 // Aries=0 odd in 1-based; 0-based even index = odd rashi
        val order = (0 until 12).map { offset ->
            val s = if (oddLagna) Math.floorMod(lagnaSign + offset, 12)
            else Math.floorMod(lagnaSign - offset, 12)
            Rashi.fromIndex(s)
        }

        val periods = mutableListOf<CharaDashaPeriod>()
        var cursor = birthJd
        repeat(cycles) {
            for (sign in order) {
                val years = dashaYearsForSign(sign, planets)
                val end = cursor + years * DAYS_PER_YEAR
                periods += CharaDashaPeriod(
                    sign = sign,
                    startJd = cursor,
                    endJd = end,
                    startLabel = AstroMath.formatJdDate(cursor),
                    endLabel = AstroMath.formatJdDate(end)
                )
                cursor = end
            }
        }
        return periods
    }

    private fun dashaYearsForSign(sign: Rashi, planets: List<PlanetPosition>): Double {
        val lord = sign.lord
        val lordPos = planets.firstOrNull { it.planet == lord } ?: return 7.0
        val lordSign = AstroMath.signIndex(lordPos.longitude)
        var count = Math.floorMod(lordSign - sign.ordinal, 12)
        // Inclusive count classical tweak: if lord in own sign → 12 years
        if (count == 0) count = 12
        // Dual signs sometimes reverse count — simplified fixed years 1–12
        return count.toDouble().coerceIn(1.0, 12.0)
    }

    fun supportScoreForTopic(
        bundle: JaiminiBundle,
        topicHouses: List<Int>,
        planets: List<PlanetPosition>
    ): Pair<Double, List<String>> {
        val notes = mutableListOf<String>()
        var score = 0.45
        val ak = bundle.charaKarakas[CharaKaraka.AK]
        val akPos = planets.firstOrNull { it.planet == ak }
        if (akPos != null && akPos.house in topicHouses + listOf(1, 5, 9)) {
            score += 0.12
            notes += "AK ${ak?.displayName} supports via H${akPos.house}"
        }
        val alHouse = planets.firstOrNull()?.let {
            // AL sign relative house from lagna
            1
        }
        notes += "Arudha Lagna: ${bundle.arudhaLagnaSign.displayName}"
        notes += "Upapada: ${bundle.upapadaSign.displayName}"
        notes += "Karakamsha: ${bundle.karakamshaSign.displayName}"

        val nowJd = System.currentTimeMillis() / 86400000.0 + 2440587.5
        val current = bundle.charaDasha.firstOrNull { nowJd >= it.startJd && nowJd < it.endJd }
        if (current != null) {
            notes += "Chara dasha: ${current.sign.displayName} until ${current.endLabel}"
            val signLord = current.sign.lord
            val lordHouse = planets.firstOrNull { it.planet == signLord }?.house
            if (lordHouse != null && lordHouse in topicHouses) {
                score += 0.15
                notes += "Dasha sign lord in topic house $lordHouse"
            } else {
                score += 0.05
            }
        }
        // AL in topic-related signs: if any arudha of topic houses is occupied
        topicHouses.forEach { h ->
            val arSign = bundle.arudhas[h] ?: return@forEach
            val occ = planets.filter { AstroMath.signIndex(it.longitude) == arSign }
            if (occ.isNotEmpty()) {
                score += 0.06
                notes += "A$h (${Rashi.fromIndex(arSign).displayName}) occupied by ${occ.joinToString { it.planet.shortName }}"
            }
        }
        return score.coerceIn(0.0, 1.0) to notes
    }
}
