package com.astrointel.jyotish.domain.ganita

/**
 * Sidereal ayanamsa modes.
 * Lahiri (Chitrapaksha) is default for Parashari / Jaimini / Nadi.
 * KP (Krishnamurti) ayanamsa used only inside KP module.
 *
 * When Swiss Ephemeris is available, official SE sidereal modes are used:
 * SE_SIDM_LAHIRI and SE_SIDM_KRISHNAMURTI. Otherwise analytic fallback.
 */
object Ayanamsa {

    enum class Mode { LAHIRI, KP }

    fun value(jd: Double, mode: Mode = Mode.LAHIRI): Double {
        SwissEphemeris.ayanamsa(jd, mode)?.let { return it }
        return when (mode) {
            Mode.LAHIRI -> lahiriFallback(jd)
            Mode.KP -> kpFallback(jd)
        }
    }

    fun name(mode: Mode): String = when (mode) {
        Mode.LAHIRI -> "Lahiri (Chitrapaksha / SE)"
        Mode.KP -> "KP Krishnamurti (SE)"
    }

    /** Linear fallback if Swiss is unavailable. */
    private fun lahiriFallback(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.852333 + 1.39604166 * t + 0.00030833 * t * t
    }

    private fun kpFallback(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.76047 + 1.39604166 * t + 0.00030833 * t * t
    }

    fun toSidereal(tropicalLon: Double, jd: Double, mode: Mode = Mode.LAHIRI): Double {
        return AstroMath.norm360(tropicalLon - value(jd, mode))
    }
}
