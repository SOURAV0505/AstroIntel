package com.astrointel.jyotish.domain.parashari

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.ganita.Ayanamsa
import com.astrointel.jyotish.domain.ganita.Ephemeris
import com.astrointel.jyotish.domain.model.AshtakavargaChart
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi
import com.astrointel.jyotish.domain.model.TransitHit

/**
 * Current gochara relative to natal Lagna and Moon, with SAV overlay.
 */
object Gochara {

    fun current(
        natalPlanets: List<PlanetPosition>,
        lagnaLon: Double,
        ashtakavarga: AshtakavargaChart?,
        nowJd: Double = System.currentTimeMillis() / 86400000.0 + 2440587.5
    ): List<TransitHit> {
        val moon = natalPlanets.firstOrNull { it.planet == Planet.MOON } ?: return emptyList()
        val tropical = Ephemeris.allPlanetsTropical(nowJd)
        return Planet.entries.map { p ->
            val trop = tropical.getValue(p)
            val lon = Ayanamsa.toSidereal(trop.longitude, nowJd, Ayanamsa.Mode.LAHIRI)
            val fromLagna = AstroMath.houseFromLagna(lon, lagnaLon)
            val fromMoon = AstroMath.houseFromLagna(lon, moon.longitude)
            val sign = AstroMath.signIndex(lon)
            val sav = ashtakavarga?.let { Ashtakavarga.savForSign(it, sign) } ?: 0
            val note = when {
                sav >= 30 -> "Strong SAV ($sav) in transit sign"
                sav in 25..29 -> "Average–good SAV ($sav)"
                sav > 0 -> "Low SAV ($sav) — transit softer"
                else -> "Transit H$fromLagna from Lagna / H$fromMoon from Moon"
            }
            TransitHit(
                planet = p,
                natalHouseFromLagna = fromLagna,
                natalHouseFromMoon = fromMoon,
                transitRashi = Rashi.fromIndex(sign),
                savPoints = sav,
                note = note
            )
        }
    }
}
