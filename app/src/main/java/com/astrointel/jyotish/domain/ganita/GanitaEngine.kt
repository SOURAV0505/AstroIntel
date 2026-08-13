package com.astrointel.jyotish.domain.ganita

import com.astrointel.jyotish.domain.geo.TimezoneResolver
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.DivisionalChart
import com.astrointel.jyotish.domain.model.HouseCusp
import com.astrointel.jyotish.domain.model.Nakshatra
import com.astrointel.jyotish.domain.model.NakshatraPada
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi

/**
 * Core Ganita layer: birth → sidereal longitudes, houses, nakshatra, vargas.
 */
object GanitaEngine {

    data class CoreChart(
        val jd: Double,
        val ayanamsa: Double,
        val ayanamsaName: String,
        val lagna: Double,
        val lagnaRashi: Rashi,
        val planets: List<PlanetPosition>,
        val houses: List<HouseCusp>,
        val d1: DivisionalChart,
        val d9: DivisionalChart,
        val vargas: Map<String, DivisionalChart>
    )

    fun julianDayForBirth(birth: BirthData): Double {
        val offset = TimezoneResolver.effectiveOffsetHours(birth)
        return SwissEphemeris.julianDayFromLocal(
            birth.year, birth.month, birth.day,
            birth.hour, birth.minute, birth.second,
            offset
        )
    }

    fun compute(birth: BirthData, ayanamsaMode: Ayanamsa.Mode = Ayanamsa.Mode.LAHIRI): CoreChart {
        val jd = julianDayForBirth(birth)

        val aya = Ayanamsa.value(jd, ayanamsaMode)
        val ayaName = Ayanamsa.name(ayanamsaMode) +
            if (SwissEphemeris.isAvailable) " · ${SwissEphemeris.engineMode}" else " · fallback"

        val tropicalBodies = Ephemeris.allPlanetsTropical(jd)
        val lagnaTrop = Ephemeris.ascendant(jd, birth.latitude, birth.longitude)
        val lagna = Ayanamsa.toSidereal(lagnaTrop, jd, ayanamsaMode)

        // Classical Parashari: equal houses from Lagna
        val equalCusps = Ephemeris.equalHouseCusps(lagna)
        val houses = equalCusps.mapIndexed { i, lon ->
            HouseCusp(
                house = i + 1,
                longitude = lon,
                rashi = Rashi.fromIndex(AstroMath.signIndex(lon)),
                degreeInSign = AstroMath.degreeInSign(lon)
            )
        }

        val planets = Planet.entries.map { p ->
            val state = tropicalBodies.getValue(p)
            val lon = Ayanamsa.toSidereal(state.longitude, jd, ayanamsaMode)
            toPlanetPosition(p, lon, lagna, state.isRetrograde)
        }

        val d1 = DivisionalChart("D1", planets.associateBy { it.planet })
        val vargas = buildVargas(planets, lagna)
        val d9 = vargas.getValue("D9")

        return CoreChart(
            jd = jd,
            ayanamsa = aya,
            ayanamsaName = ayaName,
            lagna = lagna,
            lagnaRashi = Rashi.fromIndex(AstroMath.signIndex(lagna)),
            planets = planets,
            houses = houses,
            d1 = d1,
            d9 = d9,
            vargas = vargas
        )
    }

    fun computeKp(birth: BirthData): Pair<List<HouseCusp>, List<PlanetPosition>> {
        val jd = julianDayForBirth(birth)
        val mode = Ayanamsa.Mode.KP
        val tropicalBodies = Ephemeris.allPlanetsTropical(jd)
        // True Placidus tropical cusps via Swiss Ephemeris (fallback approx inside Ephemeris)
        val cuspsTrop = Ephemeris.placidusCusps(jd, birth.latitude, birth.longitude)
        val lagnaTrop = cuspsTrop[0]
        val lagna = Ayanamsa.toSidereal(lagnaTrop, jd, mode)
        val houses = cuspsTrop.mapIndexed { i, tropLon ->
            val lon = Ayanamsa.toSidereal(tropLon, jd, mode)
            HouseCusp(
                house = i + 1,
                longitude = lon,
                rashi = Rashi.fromIndex(AstroMath.signIndex(lon)),
                degreeInSign = AstroMath.degreeInSign(lon)
            )
        }
        val planets = Planet.entries.map { p ->
            val state = tropicalBodies.getValue(p)
            val lon = Ayanamsa.toSidereal(state.longitude, jd, mode)
            // KP house from Placidus cusps (not equal)
            val house = houseFromCusps(lon, cuspsTrop.map { Ayanamsa.toSidereal(it, jd, mode) })
            GanitaEngine.toPlanetPosition(p, lon, lagna, state.isRetrograde).copy(house = house)
        }
        return houses to planets
    }

    /** Whole-sign-like placement within Placidus: planet belongs to cusp i until next cusp. */
    fun houseFromCusps(planetLon: Double, cuspLons: List<Double>): Int {
        if (cuspLons.size < 12) return AstroMath.houseFromLagna(planetLon, cuspLons.firstOrNull() ?: 0.0)
        val lon = AstroMath.norm360(planetLon)
        for (i in 0 until 12) {
            val a = AstroMath.norm360(cuspLons[i])
            val b = AstroMath.norm360(cuspLons[(i + 1) % 12])
            val inHouse = if (a <= b) lon >= a && lon < b else lon >= a || lon < b
            if (inHouse) return i + 1
        }
        return 1
    }

    fun nakshatraPada(longitude: Double): NakshatraPada {
        val lon = AstroMath.norm360(longitude)
        val span = 360.0 / 27.0 // 13°20'
        val idx = (lon / span).toInt().coerceIn(0, 26)
        val within = lon - idx * span
        val pada = (within / (span / 4.0)).toInt().coerceIn(0, 3) + 1
        return NakshatraPada(
            nakshatra = Nakshatra.fromIndex(idx),
            pada = pada,
            degreeInNakshatra = within
        )
    }

    /**
     * Navamsa longitude mapping (Parashari).
     * Each sign divided into 9 parts of 3°20'; mapped by movable/fixed/dual rules.
     */
    fun navamsaLongitude(rashiLon: Double): Double {
        val lon = AstroMath.norm360(rashiLon)
        val sign = AstroMath.signIndex(lon)
        val deg = AstroMath.degreeInSign(lon)
        val part = (deg / (30.0 / 9.0)).toInt().coerceIn(0, 8)
        val start = when (sign % 3) {
            0 -> sign          // movable: start same sign
            1 -> (sign + 8) % 12 // fixed: start 9th from sign
            else -> (sign + 4) % 12 // dual: start 5th
        }
        val navSign = (start + part) % 12
        val navDeg = (deg % (30.0 / 9.0)) * 9.0
        return navSign * 30.0 + navDeg
    }

    /** Generic harmonic-style varga: N equal parts per sign with classical start offsets. */
    fun vargaLongitude(rashiLon: Double, division: Int, startRule: (Int) -> Int): Double {
        val lon = AstroMath.norm360(rashiLon)
        val sign = AstroMath.signIndex(lon)
        val deg = AstroMath.degreeInSign(lon)
        val partWidth = 30.0 / division
        val part = (deg / partWidth).toInt().coerceIn(0, division - 1)
        val start = startRule(sign)
        val vSign = (start + part) % 12
        val vDeg = (deg % partWidth) * division
        return vSign * 30.0 + vDeg
    }

    fun buildVargas(planets: List<PlanetPosition>, lagna: Double): Map<String, DivisionalChart> {
        fun chart(name: String, mapper: (Double) -> Double): DivisionalChart {
            val map = planets.associate { pos ->
                pos.planet to toPlanetPosition(pos.planet, mapper(pos.longitude), lagna, pos.isRetrograde)
            }
            return DivisionalChart(name, map)
        }

        // D2 Hora: odd signs Sun half 0-15 / Moon 15-30; even reverse
        val d2 = chart("D2") { lon ->
            val sign = AstroMath.signIndex(lon)
            val deg = AstroMath.degreeInSign(lon)
            val sunHalf = if (sign % 2 == 0) deg < 15 else deg >= 15
            val hSign = if (sunHalf) 4 else 3 // Leo / Cancer
            hSign * 30.0 + (deg % 15.0) * 2.0
        }

        // D3 Drekkana: 0-10 same, 10-20 5th, 20-30 9th
        val d3 = chart("D3") { lon ->
            val sign = AstroMath.signIndex(lon)
            val deg = AstroMath.degreeInSign(lon)
            val part = (deg / 10.0).toInt().coerceIn(0, 2)
            val dSign = (sign + part * 4) % 12
            dSign * 30.0 + (deg % 10.0) * 3.0
        }

        // D4 Chaturthamsa: 0-7.5 same, +4 each
        val d4 = chart("D4") { lon ->
            vargaLongitude(lon, 4) { sign -> sign }
        }

        // D7 Saptamsa: odd from same, even from 7th
        val d7 = chart("D7") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = if (sign % 2 == 0) sign else (sign + 6) % 12
            vargaLongitude(lon, 7) { start }
        }

        // D9 Navamsa
        val d9 = chart("D9") { navamsaLongitude(it) }

        // D10 Dashamsa: odd from same, even from 9th
        val d10 = chart("D10") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = if (sign % 2 == 0) sign else (sign + 8) % 12
            vargaLongitude(lon, 10) { start }
        }

        // D12 Dwadasamsa: from same sign, 12 parts
        val d12 = chart("D12") { lon ->
            vargaLongitude(lon, 12) { sign -> sign }
        }

        // D16 Shodasamsa simplified harmonic from Aries for odd / Libra for even
        val d16 = chart("D16") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = if (sign % 2 == 0) 0 else 6
            vargaLongitude(lon, 16) { start }
        }

        // D20 Vimsamsa simplified
        val d20 = chart("D20") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = when (sign % 3) {
                0 -> 0
                1 -> 8
                else -> 4
            }
            vargaLongitude(lon, 20) { start }
        }

        // D24 Siddhamsa simplified
        val d24 = chart("D24") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = if (sign % 2 == 0) 4 else 3
            vargaLongitude(lon, 24) { start }
        }

        // D27 Nakshatramsa
        val d27 = chart("D27") { lon ->
            val sign = AstroMath.signIndex(lon)
            val start = if (sign % 2 == 0) 0 else 3
            vargaLongitude(lon, 27) { start }
        }

        // D30 Trimsamsa classical unequal parts approximated by 30 equal for structure
        val d30 = chart("D30") { lon ->
            val sign = AstroMath.signIndex(lon)
            val deg = AstroMath.degreeInSign(lon)
            // Classical unequal: use degree bands → lord signs
            val (tSign, tDeg) = if (sign % 2 == 0) {
                // odd rashis: 0-5 Ma, 5-10 Sa, 10-18 Ju, 18-25 Me, 25-30 Ve
                when {
                    deg < 5 -> 0 to deg / 5.0 * 30
                    deg < 10 -> 9 to (deg - 5) / 5.0 * 30
                    deg < 18 -> 8 to (deg - 10) / 8.0 * 30
                    deg < 25 -> 2 to (deg - 18) / 7.0 * 30
                    else -> 1 to (deg - 25) / 5.0 * 30
                }
            } else {
                // even: reverse order Ve Me Ju Sa Ma
                when {
                    deg < 5 -> 1 to deg / 5.0 * 30
                    deg < 12 -> 2 to (deg - 5) / 7.0 * 30
                    deg < 20 -> 8 to (deg - 12) / 8.0 * 30
                    deg < 25 -> 9 to (deg - 20) / 5.0 * 30
                    else -> 0 to (deg - 25) / 5.0 * 30
                }
            }
            tSign * 30.0 + tDeg
        }

        // D40, D45, D60 simplified harmonics (structural scaffolding)
        val d40 = chart("D40") { lon ->
            vargaLongitude(lon, 40) { sign -> if (sign % 2 == 0) 0 else 6 }
        }
        val d45 = chart("D45") { lon ->
            vargaLongitude(lon, 45) { sign -> sign }
        }
        val d60 = chart("D60") { lon ->
            val deg = AstroMath.degreeInSign(lon)
            val part = (deg / 0.5).toInt().coerceIn(0, 59)
            val sign = AstroMath.signIndex(lon)
            ((sign + part) % 12) * 30.0 + (deg % 0.5) * 60.0
        }

        return linkedMapOf(
            "D1" to DivisionalChart("D1", planets.associateBy { it.planet }),
            "D2" to d2,
            "D3" to d3,
            "D4" to d4,
            "D7" to d7,
            "D9" to d9,
            "D10" to d10,
            "D12" to d12,
            "D16" to d16,
            "D20" to d20,
            "D24" to d24,
            "D27" to d27,
            "D30" to d30,
            "D40" to d40,
            "D45" to d45,
            "D60" to d60
        )
    }

    fun toPlanetPosition(
        planet: Planet,
        lon: Double,
        lagna: Double,
        retro: Boolean
    ): PlanetPosition {
        val n = nakshatraPada(lon)
        return PlanetPosition(
            planet = planet,
            longitude = AstroMath.norm360(lon),
            rashi = Rashi.fromIndex(AstroMath.signIndex(lon)),
            degreeInSign = AstroMath.degreeInSign(lon),
            house = AstroMath.houseFromLagna(lon, lagna),
            nakshatraPada = n,
            isRetrograde = retro
        )
    }
}
