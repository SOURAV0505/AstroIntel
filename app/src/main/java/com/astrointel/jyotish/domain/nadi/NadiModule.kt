package com.astrointel.jyotish.domain.nadi

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.model.DivisionalChart
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.NadiBundle
import com.astrointel.jyotish.domain.model.NadiChain
import com.astrointel.jyotish.domain.model.NadiInterlink
import com.astrointel.jyotish.domain.model.NadiPattern
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi

/**
 * Nadi-style depositor chains, interlinks, Pushkara navamsa, topic patterns.
 */
object NadiModule {

    /**
     * Pushkara navamsa degrees (simplified classical bands per sign).
     * Uses known pushkara ranges: specific padas — MVP uses degree windows.
     */
    private val PUSHKARA_WINDOWS: Map<Rashi, List<ClosedFloatingPointRange<Double>>> = mapOf(
        Rashi.ARIES to listOf(16.0..20.0),
        Rashi.TAURUS to listOf(6.0..10.0, 16.0..20.0),
        Rashi.GEMINI to listOf(6.0..10.0, 12.0..16.0),
        Rashi.CANCER to listOf(6.0..10.0, 16.0..20.0),
        Rashi.LEO to listOf(16.0..20.0),
        Rashi.VIRGO to listOf(6.0..10.0, 12.0..16.0),
        Rashi.LIBRA to listOf(16.0..20.0),
        Rashi.SCORPIO to listOf(6.0..10.0, 16.0..20.0),
        Rashi.SAGITTARIUS to listOf(6.0..10.0, 12.0..16.0),
        Rashi.CAPRICORN to listOf(6.0..10.0, 16.0..20.0),
        Rashi.AQUARIUS to listOf(16.0..20.0),
        Rashi.PISCES to listOf(6.0..10.0, 12.0..16.0)
    )

    fun analyze(
        planets: List<PlanetPosition>,
        houses: List<com.astrointel.jyotish.domain.model.HouseCusp>,
        d9: DivisionalChart,
        lagnaLon: Double
    ): NadiBundle {
        val chains = Planet.entries.map { depositorChain(it, planets) }
        val interlinks = buildInterlinks(planets)
        val pushkara = planets.filter { isPushkara(it) }.map { it.planet }
        val patterns = detectPatterns(planets, houses, chains, interlinks, pushkara, lagnaLon)
        return NadiBundle(
            chains = chains,
            interlinks = interlinks,
            patterns = patterns,
            pushkara = pushkara
        )
    }

    fun depositorChain(planet: Planet, planets: List<PlanetPosition>, maxDepth: Int = 5): NadiChain {
        val byPlanet = planets.associateBy { it.planet }
        val steps = mutableListOf<Planet>()
        var current = planet
        val seen = mutableSetOf<Planet>()
        repeat(maxDepth) {
            if (!seen.add(current)) return@repeat
            steps += current
            val pos = byPlanet[current] ?: return@repeat
            val lord = pos.rashi.lord
            if (lord == current) return@repeat
            current = lord
        }
        return NadiChain(planet = planet, steps = steps)
    }

    fun isPushkara(pos: PlanetPosition): Boolean {
        val windows = PUSHKARA_WINDOWS[pos.rashi] ?: return false
        return windows.any { pos.degreeInSign in it }
    }

    private fun buildInterlinks(planets: List<PlanetPosition>): List<NadiInterlink> {
        val links = mutableListOf<NadiInterlink>()
        val byPlanet = planets.associateBy { it.planet }

        // Conjunctions
        for (i in planets.indices) {
            for (j in i + 1 until planets.size) {
                val a = planets[i]
                val b = planets[j]
                if (a.rashi == b.rashi) {
                    links += NadiInterlink(
                        a.planet, b.planet, "conjunction",
                        "Together in ${a.rashi.displayName}"
                    )
                }
                // Mutual aspect (Parashari 7th always; specials simplified)
                val hDist = Math.floorMod(b.house - a.house, 12)
                if (hDist == 6) {
                    links += NadiInterlink(
                        a.planet, b.planet, "opposition",
                        "7th house mutual glance"
                    )
                }
                // Shared depositor
                if (a.rashi.lord == b.rashi.lord && a.rashi != b.rashi) {
                    links += NadiInterlink(
                        a.planet, b.planet, "shared_depositor",
                        "Both deposit to ${a.rashi.lord.displayName}"
                    )
                }
            }
        }

        // Mutual reception already as interlink if exchange
        for (p in planets) {
            if (p.planet in setOf(Planet.RAHU, Planet.KETU)) continue
            val lord = p.rashi.lord
            val lordPos = byPlanet[lord] ?: continue
            if (lordPos.rashi.lord == p.planet && lord != p.planet) {
                links += NadiInterlink(
                    p.planet, lord, "mutual_reception",
                    "Sign exchange ${p.planet.shortName}↔${lord.shortName}"
                )
            }
        }

        return links.distinctBy { setOf(it.a, it.b) to it.kind }
    }

    private fun detectPatterns(
        planets: List<PlanetPosition>,
        houses: List<com.astrointel.jyotish.domain.model.HouseCusp>,
        chains: List<NadiChain>,
        interlinks: List<NadiInterlink>,
        pushkara: List<Planet>,
        lagnaLon: Double
    ): List<NadiPattern> {
        val byPlanet = planets.associateBy { it.planet }
        fun houseLord(h: Int): Planet = houses.first { it.house == h }.rashi.lord
        fun linked(a: Planet, b: Planet): Boolean =
            interlinks.any {
                (it.a == a && it.b == b) || (it.a == b && it.b == a)
            } || chains.any { c ->
                c.planet == a && b in c.steps || c.planet == b && a in c.steps
            }

        fun chainTouches(planet: Planet, targets: Set<Planet>): Boolean {
            val steps = chains.firstOrNull { it.planet == planet }?.steps ?: return false
            return steps.any { it in targets }
        }

        val patterns = mutableListOf<NadiPattern>()

        // Career: Guru linked to 10th and 2nd
        val l10 = houseLord(10)
        val l2 = houseLord(2)
        val guruCareer = linked(Planet.JUPITER, l10) || chainTouches(Planet.JUPITER, setOf(l10, l2)) ||
            (byPlanet[Planet.JUPITER]?.house in listOf(2, 10, 11))
        patterns += NadiPattern(
            name = "Guru–10/2 career link",
            present = guruCareer,
            topics = listOf(LifeTopic.CAREER, LifeTopic.FINANCE),
            description = "Jupiter interlinked with career/wealth depositors — teaching, advisory, dharmic profession themes."
        )

        // Marriage: Venus/Jupiter with 7th chain
        val l7 = houseLord(7)
        val marriageLink = linked(Planet.VENUS, l7) || linked(Planet.JUPITER, l7) ||
            chainTouches(Planet.VENUS, setOf(l7)) || chainTouches(l7, setOf(Planet.VENUS, Planet.JUPITER, Planet.MOON))
        patterns += NadiPattern(
            name = "7th depositor–Venus/Jupiter bond",
            present = marriageLink,
            topics = listOf(LifeTopic.MARRIAGE),
            description = "Relationship house linked through Venus/Jupiter depositors."
        )

        // Children: Jupiter–5th
        val l5 = houseLord(5)
        val childLink = linked(Planet.JUPITER, l5) || byPlanet[Planet.JUPITER]?.house == 5 ||
            chainTouches(l5, setOf(Planet.JUPITER, Planet.MOON))
        patterns += NadiPattern(
            name = "Jupiter–5th progeny link",
            present = childLink,
            topics = listOf(LifeTopic.CHILDREN),
            description = "Progeny significators interlinked via 5th depositor chain."
        )

        // Foreign: 9/12 chains with Rahu or Moon
        val l9 = houseLord(9)
        val l12 = houseLord(12)
        val foreign = linked(Planet.RAHU, l9) || linked(Planet.RAHU, l12) ||
            chainTouches(l9, setOf(Planet.RAHU, Planet.MOON, Planet.SATURN)) ||
            byPlanet[Planet.RAHU]?.house in listOf(9, 12, 3)
        patterns += NadiPattern(
            name = "9/12–Rahu travel cluster",
            present = foreign,
            topics = listOf(LifeTopic.FOREIGN_TRAVEL),
            description = "Foreign movement indicated when 9th/12th depositors interlink with Rahu/Moon."
        )

        // Health: Lagna/6th/8th malefic clusters
        val l1 = houseLord(1)
        val l6 = houseLord(6)
        val l8 = houseLord(8)
        val healthStress = listOf(Planet.MARS, Planet.SATURN, Planet.RAHU).any { m ->
            linked(m, l1) || linked(m, l6) || byPlanet[m]?.house in listOf(1, 6, 8)
        }
        patterns += NadiPattern(
            name = "Lagna–6/8 malefic stress link",
            present = healthStress,
            topics = listOf(LifeTopic.HEALTH),
            description = "Malefic depositor stress on vitality houses — watch lifestyle; not a diagnosis."
        )

        // Spiritual: 9th/12th with Ketu/Jupiter
        val spiritual = linked(Planet.KETU, l9) || linked(Planet.JUPITER, l12) ||
            byPlanet[Planet.KETU]?.house in listOf(9, 12, 1) ||
            chainTouches(l9, setOf(Planet.KETU, Planet.JUPITER))
        patterns += NadiPattern(
            name = "9/12 Ketu–Guru moksha lean",
            present = spiritual,
            topics = listOf(LifeTopic.SPIRITUAL),
            description = "Dharma/moksha depositors with Ketu/Jupiter — inner path emphasis."
        )

        // Finance: 2/11 with Mercury/Jupiter/Venus
        val l11 = houseLord(11)
        val finance = listOf(Planet.MERCURY, Planet.JUPITER, Planet.VENUS).any { p ->
            linked(p, l2) || linked(p, l11) || byPlanet[p]?.house in listOf(2, 11)
        }
        patterns += NadiPattern(
            name = "2/11 wealth depositor link",
            present = finance,
            topics = listOf(LifeTopic.FINANCE),
            description = "Wealth houses interlinked with Mercury/Jupiter/Venus depositors."
        )

        // Pushkara amplification
        if (pushkara.isNotEmpty()) {
            patterns += NadiPattern(
                name = "Pushkara navamsa grahas",
                present = true,
                topics = LifeTopic.entries,
                description = "Pushkara: ${pushkara.joinToString { it.displayName }} — fructifying dignity in micro-division."
            )
        }

        return patterns
    }

    fun supportScoreForTopic(
        bundle: NadiBundle,
        topic: LifeTopic
    ): Pair<Double, List<String>> {
        val notes = mutableListOf<String>()
        var score = 0.45
        val relevant = bundle.patterns.filter { topic in it.topics && it.present }
        if (relevant.isNotEmpty()) {
            score += 0.12 * relevant.size.coerceAtMost(3)
            relevant.forEach { notes += "${it.name}: ${it.description}" }
        } else {
            notes += "No strong Nadi pattern locked for ${topic.displayName}"
        }
        if (bundle.pushkara.isNotEmpty()) {
            score += 0.05
            notes += "Pushkara grahas: ${bundle.pushkara.joinToString { it.shortName }}"
        }
        // Chain depth interest
        val richChains = bundle.chains.count { it.steps.size >= 3 }
        if (richChains >= 5) {
            score += 0.05
            notes += "Deep depositor chains active ($richChains)"
        }
        return score.coerceIn(0.0, 1.0) to notes
    }
}
