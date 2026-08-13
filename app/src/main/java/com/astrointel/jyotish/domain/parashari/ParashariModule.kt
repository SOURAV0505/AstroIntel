package com.astrointel.jyotish.domain.parashari

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi
import com.astrointel.jyotish.domain.model.VimshottariPeriod
import com.astrointel.jyotish.domain.model.YogaResult

/**
 * Parashari: Vimshottari maha/antar + expanded classical yoga set with bhanga notes.
 */
object ParashariModule {

    private val DASHA_YEARS = linkedMapOf(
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

    private val ORDER = DASHA_YEARS.keys.toList()
    private const val TOTAL_YEARS = 120.0
    private const val DAYS_PER_YEAR = 365.2425

    fun vimshottari(moonLon: Double, birthJd: Double, yearsForward: Int = 80): List<VimshottariPeriod> {
        val np = GanitaEngine.nakshatraPada(moonLon)
        val lord = np.nakshatra.lord
        val span = 360.0 / 27.0
        val elapsedInNak = np.degreeInNakshatra
        val fractionElapsed = elapsedInNak / span
        val lordYears = DASHA_YEARS.getValue(lord)
        val balanceYears = lordYears * (1.0 - fractionElapsed)

        val periods = mutableListOf<VimshottariPeriod>()
        var start = birthJd
        var end = birthJd + balanceYears * DAYS_PER_YEAR
        periods += VimshottariPeriod(
            lord = lord,
            startJd = start,
            endJd = end,
            startLabel = AstroMath.formatJdDate(start),
            endLabel = AstroMath.formatJdDate(end),
            level = "maha"
        )

        var idx = ORDER.indexOf(lord)
        var covered = balanceYears
        while (covered < yearsForward) {
            idx = (idx + 1) % ORDER.size
            val nextLord = ORDER[idx]
            val yrs = DASHA_YEARS.getValue(nextLord)
            start = end
            end = start + yrs * DAYS_PER_YEAR
            periods += VimshottariPeriod(
                lord = nextLord,
                startJd = start,
                endJd = end,
                startLabel = AstroMath.formatJdDate(start),
                endLabel = AstroMath.formatJdDate(end),
                level = "maha"
            )
            covered += yrs
        }

        val antars = mutableListOf<VimshottariPeriod>()
        periods.take(4).forEach { maha ->
            antars += antardashas(maha)
        }
        return periods + antars
    }

    private fun antardashas(maha: VimshottariPeriod): List<VimshottariPeriod> {
        val result = mutableListOf<VimshottariPeriod>()
        var start = maha.startJd
        var idx = ORDER.indexOf(maha.lord)
        repeat(9) {
            val antarLord = ORDER[idx]
            val antarYears = ((maha.endJd - maha.startJd) / DAYS_PER_YEAR) *
                (DASHA_YEARS.getValue(antarLord) / TOTAL_YEARS)
            val end = start + antarYears * DAYS_PER_YEAR
            result += VimshottariPeriod(
                lord = antarLord,
                startJd = start,
                endJd = end.coerceAtMost(maha.endJd),
                startLabel = AstroMath.formatJdDate(start),
                endLabel = AstroMath.formatJdDate(end.coerceAtMost(maha.endJd)),
                level = "antar",
                parentLord = maha.lord
            )
            start = end
            idx = (idx + 1) % ORDER.size
        }
        return result
    }

    fun detectYogas(planets: List<PlanetPosition>, lagnaLon: Double): List<YogaResult> {
        val byPlanet = planets.associateBy { it.planet }
        val results = mutableListOf<YogaResult>()

        fun houseOf(p: Planet) = byPlanet[p]?.house
        fun rashiOf(p: Planet) = byPlanet[p]?.rashi
        fun lonOf(p: Planet) = byPlanet[p]?.longitude ?: 0.0
        fun isKendra(h: Int) = h in listOf(1, 4, 7, 10)
        fun isTrikona(h: Int) = h in listOf(1, 5, 9)
        fun sameSign(a: Planet, b: Planet) = rashiOf(a) == rashiOf(b)
        fun houseFrom(a: Int, b: Int) = ((b - a + 12) % 12) + 1

        val moonH = houseOf(Planet.MOON) ?: 1
        val jupH = houseOf(Planet.JUPITER) ?: 1
        val jupFromMoon = houseFrom(moonH, jupH)
        val gaja = isKendra(jupFromMoon)
        val jupDeb = Shadbala.isDebilitated(Planet.JUPITER, rashiOf(Planet.JUPITER) ?: Rashi.ARIES)
        results += YogaResult(
            name = "Gaja-Kesari Yoga",
            present = gaja && !jupDeb,
            description = "Jupiter in a kendra from the Moon — wisdom, dignity, and support.",
            strengthNote = if (gaja) "Present from Moon chart" else "Not formed",
            bhangaNote = if (gaja && jupDeb) "Weakened: Jupiter debilitated" else if (gaja) "Check combustion & affliction for full strength" else ""
        )

        val budha = sameSign(Planet.SUN, Planet.MERCURY)
        results += YogaResult(
            name = "Budha-Aditya Yoga",
            present = budha,
            description = "Sun and Mercury conjoined — intellect, communication, skill.",
            strengthNote = if (budha) "Conjunction in ${rashiOf(Planet.SUN)?.displayName}" else "Not formed",
            bhangaNote = if (budha) "If Mercury combust tightly, speech/skill may strain" else ""
        )

        val chandraMangala = sameSign(Planet.MOON, Planet.MARS)
        results += YogaResult(
            name = "Chandra-Mangala Yoga",
            present = chandraMangala,
            description = "Moon with Mars — enterprise, drive, and material push.",
            strengthNote = if (chandraMangala) "Present" else "Not formed"
        )

        val raja = planets.any { p ->
            planets.any { q ->
                p.planet != q.planet &&
                    p.rashi == q.rashi &&
                    (isKendra(p.house) && isTrikona(q.house) || isTrikona(p.house) && isKendra(q.house))
            }
        }
        results += YogaResult(
            name = "Kendra-Trikona Rajayoga (simple)",
            present = raja,
            description = "Linkage of angular and trinal strength — classical rise indicator.",
            strengthNote = if (raja) "Conjunction pattern found" else "No clear conjunction pattern",
            bhangaNote = if (raja) "Bhanga if lords combust, defeated, or in dusthana with heavy affliction" else ""
        )

        val moonSign = rashiOf(Planet.MOON)
        val companions = planets.filter {
            it.planet != Planet.MOON && it.planet != Planet.RAHU && it.planet != Planet.KETU &&
                it.rashi == moonSign
        }
        val secondFromMoon = planets.any {
            it.planet != Planet.MOON && houseFrom(moonH, it.house) == 2
        }
        val twelfthFromMoon = planets.any {
            it.planet != Planet.MOON && houseFrom(moonH, it.house) == 12
        }
        val jupiterKendraFromMoon = isKendra(jupFromMoon)
        val kemadrumaRaw = companions.isEmpty() && !secondFromMoon && !twelfthFromMoon
        val kemadruma = kemadrumaRaw && !jupiterKendraFromMoon
        results += YogaResult(
            name = "Kemadruma Yoga",
            present = kemadruma,
            description = "Moon isolated — emotional austerity theme.",
            strengthNote = if (kemadruma) "Possible isolation pattern" else "Not indicated / cancelled",
            bhangaNote = when {
                kemadrumaRaw && jupiterKendraFromMoon -> "Bhanga: Gaja-Kesari / Jupiter kendra from Moon cancels"
                companions.isNotEmpty() -> "Bhanga: planets with Moon"
                secondFromMoon || twelfthFromMoon -> "Bhanga: planets in 2nd/12th from Moon"
                else -> ""
            }
        )

        val dusthanaHouses = setOf(6, 8, 12)
        val viparita = planets.count {
            it.house in dusthanaHouses && it.planet in setOf(Planet.MARS, Planet.SATURN, Planet.RAHU)
        } >= 2
        results += YogaResult(
            name = "Viparita pattern (hint)",
            present = viparita,
            description = "Multiple natural malefics in dusthanas — reverse strength after struggle.",
            strengthNote = if (viparita) "Pattern present" else "Not strong"
        )

        val has9 = planets.any { it.house == 9 }
        val has10 = planets.any { it.house == 10 }
        results += YogaResult(
            name = "Dharma-Karma occupancy (hint)",
            present = has9 && has10,
            description = "Occupancy strength in 9th and 10th — purpose meets action.",
            strengthNote = if (has9 && has10) "Both houses occupied" else "Partial / absent"
        )

        // Pancha Mahapurusha
        fun mahaPurusha(name: String, planet: Planet, signs: Set<Rashi>, desc: String) {
            val pos = byPlanet[planet] ?: return
            val ok = isKendra(pos.house) && pos.rashi in signs
            results += YogaResult(
                name = name,
                present = ok,
                description = desc,
                strengthNote = if (ok) "${planet.displayName} in ${pos.rashi.displayName} H${pos.house}" else "Not formed",
                bhangaNote = if (ok) "Full strength needs non-combustion and support from lagna/moon" else ""
            )
        }
        mahaPurusha(
            "Ruchaka Yoga", Planet.MARS,
            setOf(Rashi.ARIES, Rashi.SCORPIO, Rashi.CAPRICORN),
            "Mars in kendra in own/exalt — courage, command, engineering drive."
        )
        mahaPurusha(
            "Bhadra Yoga", Planet.MERCURY,
            setOf(Rashi.GEMINI, Rashi.VIRGO),
            "Mercury in kendra in own/exalt — intellect, commerce, speech."
        )
        mahaPurusha(
            "Hamsa Yoga", Planet.JUPITER,
            setOf(Rashi.SAGITTARIUS, Rashi.PISCES, Rashi.CANCER),
            "Jupiter in kendra in own/exalt — wisdom, dharma, dignity."
        )
        mahaPurusha(
            "Malavya Yoga", Planet.VENUS,
            setOf(Rashi.TAURUS, Rashi.LIBRA, Rashi.PISCES),
            "Venus in kendra in own/exalt — grace, arts, comfort, alliances."
        )
        mahaPurusha(
            "Shasha Yoga", Planet.SATURN,
            setOf(Rashi.CAPRICORN, Rashi.AQUARIUS, Rashi.LIBRA),
            "Saturn in kendra in own/exalt — authority, structure, long-term gains."
        )

        // Budha-Aditya already; add Guru-Mangala, Shasha-related
        results += YogaResult(
            name = "Guru-Mangala Yoga",
            present = sameSign(Planet.JUPITER, Planet.MARS),
            description = "Jupiter with Mars — energetic dharma, initiative with ethics.",
            strengthNote = if (sameSign(Planet.JUPITER, Planet.MARS)) "Conjunction present" else "Not formed"
        )

        results += YogaResult(
            name = "Shiva Yoga (hint)",
            present = run {
                val l9 = planets.firstOrNull { it.house == 9 }
                val l10 = planets.firstOrNull { it.house == 10 }
                // Simplified: 9th and 10th lords association via same sign occupancy of those houses' lords
                val ninthLord = Rashi.fromIndex(AstroMath.signIndex(lagnaLon + 8 * 30)).lord
                val tenthLord = Rashi.fromIndex(AstroMath.signIndex(lagnaLon + 9 * 30)).lord
                val nPos = byPlanet[ninthLord]
                val tPos = byPlanet[tenthLord]
                nPos != null && tPos != null && (nPos.rashi == tPos.rashi || nPos.house == 10 || tPos.house == 9)
            },
            description = "9th–10th lord connection — dharma and karma unite (simplified).",
            strengthNote = "Structural hint only"
        )

        // Lakshmi yoga hint: 9th lord strong in kendra/trikona
        val ninthLord = Rashi.fromIndex(AstroMath.signIndex(lagnaLon + 8 * 30.0)).lord
        val nLordPos = byPlanet[ninthLord]
        val lakshmi = nLordPos != null && (isKendra(nLordPos.house) || isTrikona(nLordPos.house)) &&
            (Shadbala.isExalted(ninthLord, nLordPos.rashi) || nLordPos.rashi.lord == ninthLord)
        results += YogaResult(
            name = "Lakshmi Yoga (simplified)",
            present = lakshmi,
            description = "Strong 9th lord in angular/trinal dignity — fortune and grace.",
            strengthNote = if (lakshmi) "9th lord ${ninthLord.displayName} well placed" else "Not clearly formed"
        )

        // Adhi yoga: benefics in 6/7/8 from Moon
        val benefics = listOf(Planet.MERCURY, Planet.JUPITER, Planet.VENUS)
        val adhiCount = benefics.count { p ->
            val h = houseOf(p) ?: return@count false
            houseFrom(moonH, h) in listOf(6, 7, 8)
        }
        results += YogaResult(
            name = "Adhi Yoga",
            present = adhiCount >= 2,
            description = "Benefics in 6/7/8 from Moon — leadership and protection themes.",
            strengthNote = if (adhiCount >= 2) "$adhiCount benefics participate" else "Weak/absent ($adhiCount)"
        )

        // Kahala yoga simplified: 4th and 9th lords related
        val fourthLord = Rashi.fromIndex(AstroMath.signIndex(lagnaLon + 3 * 30.0)).lord
        val fPos = byPlanet[fourthLord]
        val kahala = fPos != null && nLordPos != null &&
            (isKendra(fPos.house) || isTrikona(fPos.house)) &&
            (isKendra(nLordPos.house) || isTrikona(nLordPos.house))
        results += YogaResult(
            name = "Kahala Yoga (hint)",
            present = kahala,
            description = "4th/9th strength linkage — resolve and status (simplified).",
            strengthNote = if (kahala) "Angular/trinal lords strong" else "Not indicated"
        )

        // Neecha bhanga hint for any debilitated planet with cancellation
        planets.filter { it.planet != Planet.RAHU && it.planet != Planet.KETU }.forEach { pos ->
            if (Shadbala.isDebilitated(pos.planet, pos.rashi)) {
                val exaltLord = pos.rashi.lord
                val exaltLordPos = byPlanet[exaltLord]
                val cancel = exaltLordPos != null && isKendra(exaltLordPos.house)
                results += YogaResult(
                    name = "Neecha-Bhanga check: ${pos.planet.displayName}",
                    present = cancel,
                    description = "${pos.planet.displayName} debilitated in ${pos.rashi.displayName}; cancellation if exalt-lord strong.",
                    strengthNote = if (cancel) "Possible neecha-bhanga via ${exaltLord.displayName} in kendra" else "Debility active — verify full bhanga rules",
                    bhangaNote = "Classical neecha-bhanga has multiple conditions; this is one common test only."
                )
            }
        }

        // Parivartana (exchange) of houses
        for (i in planets.indices) {
            for (j in i + 1 until planets.size) {
                val a = planets[i]
                val b = planets[j]
                if (a.planet in setOf(Planet.RAHU, Planet.KETU) || b.planet in setOf(Planet.RAHU, Planet.KETU)) continue
                if (a.rashi.lord == b.planet && b.rashi.lord == a.planet) {
                    results += YogaResult(
                        name = "Parivartana: ${a.planet.shortName}-${b.planet.shortName}",
                        present = true,
                        description = "Sign exchange between ${a.planet.displayName} and ${b.planet.displayName} (H${a.house}↔H${b.house}).",
                        strengthNote = "Mutual reception strengthens both portfolios"
                    )
                }
            }
        }

        return results
    }

    fun currentMaha(periods: List<VimshottariPeriod>): VimshottariPeriod? {
        val nowJd = System.currentTimeMillis() / 86400000.0 + 2440587.5
        return periods.firstOrNull { it.level == "maha" && nowJd >= it.startJd && nowJd < it.endJd }
    }

    fun currentAntar(periods: List<VimshottariPeriod>): VimshottariPeriod? {
        val nowJd = System.currentTimeMillis() / 86400000.0 + 2440587.5
        return periods.firstOrNull { it.level == "antar" && nowJd >= it.startJd && nowJd < it.endJd }
    }

    fun dashaInterpretation(lord: Planet, house: Int?, yogas: List<YogaResult>): String {
        val yogaBoost = yogas.any {
            it.present && (it.name.contains(lord.displayName, true) ||
                (lord == Planet.JUPITER && it.name.contains("Gaja")) ||
                (lord == Planet.SATURN && it.name.contains("Shasha")) ||
                (lord == Planet.MARS && it.name.contains("Ruchaka")))
        }
        val houseNote = house?.let { "Natal house $it colors results" } ?: "Judge from lordship"
        return buildString {
            append("${lord.displayName} dasha: $houseNote.")
            if (yogaBoost) append(" Linked yoga support active.")
            append(" Effort and ethics still steer outcomes.")
        }
    }
}
