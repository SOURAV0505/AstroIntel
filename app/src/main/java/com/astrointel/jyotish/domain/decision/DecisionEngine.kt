package com.astrointel.jyotish.domain.decision

import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.jaimini.JaiminiModule
import com.astrointel.jyotish.domain.kp.KpModule
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.CharaKaraka
import com.astrointel.jyotish.domain.model.JaiminiBundle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.NadiBundle
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.SystemSupport
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.model.TopicReading
import com.astrointel.jyotish.domain.model.VimshottariPeriod
import com.astrointel.jyotish.domain.model.YogaResult
import com.astrointel.jyotish.domain.nadi.NadiModule
import com.astrointel.jyotish.domain.parashari.Ashtakavarga
import com.astrointel.jyotish.domain.parashari.Gochara
import com.astrointel.jyotish.domain.parashari.ParashariModule
import com.astrointel.jyotish.domain.parashari.Shadbala

/**
 * Cross-system decision layer for all life topics.
 * Strong only when ≥3 systems score ≥ threshold.
 */
object DecisionEngine {

    private const val DHARMA =
        "Jyotish shows tendencies. Right action, faith, and effort can greatly improve outcomes."
    private const val THRESHOLD = 0.65

    fun fullReading(birth: BirthData, topics: List<LifeTopic>): ChartBundle {
        val core = GanitaEngine.compute(birth)
        val moon = core.planets.first { it.planet == Planet.MOON }
        val vim = ParashariModule.vimshottari(moon.longitude, core.jd)
        val yogas = ParashariModule.detectYogas(core.planets, core.lagna)
        val kp = KpModule.buildTable(birth)
        val ashtaka = Ashtakavarga.compute(core.planets, core.lagna)
        val shadbala = Shadbala.compute(core.planets)
        val gochara = Gochara.current(core.planets, core.lagna, ashtaka)
        val jaimini = JaiminiModule.analyze(core.planets, core.lagna, core.d9, core.jd)
        val nadi = NadiModule.analyze(core.planets, core.houses, core.d9, core.lagna)

        val readings = topics.associateWith { topic ->
            topicReading(topic, core, vim, yogas, kp, jaimini, nadi, birth, shadbala)
        }

        return ChartBundle(
            birthData = birth,
            julianDay = core.jd,
            ayanamsa = core.ayanamsa,
            ayanamsaName = core.ayanamsaName,
            lagnaLongitude = core.lagna,
            lagnaRashi = core.lagnaRashi,
            planets = core.planets,
            houses = core.houses,
            d1 = core.d1,
            d9 = core.d9,
            vargas = core.vargas,
            vimshottari = vim,
            yogas = yogas,
            ashtakavarga = ashtaka,
            shadbala = shadbala,
            gochara = gochara,
            kpPlanets = kp.planets,
            kpCusps = kp.cusps,
            kpSignificators = kp.significators,
            jaimini = jaimini,
            nadi = nadi,
            readings = readings
        )
    }

    private fun topicReading(
        topic: LifeTopic,
        core: GanitaEngine.CoreChart,
        vim: List<VimshottariPeriod>,
        yogas: List<YogaResult>,
        kp: KpModule.KpTable,
        jaimini: JaiminiBundle,
        nadi: NadiBundle,
        birth: BirthData,
        shadbala: List<com.astrointel.jyotish.domain.model.ShadbalaSnapshot>
    ): TopicReading {
        val focusHouses = KpModule.housesForTopic(topic)
        val (para, paraNotes) = parashariScore(topic, core, vim, yogas, shadbala)
        val (kpScore, kpNotes) = KpModule.eventSupport(
            kp, focusHouses, KpModule.denialForTopic(topic)
        )
        val (jaiScore, jaiNotes) = JaiminiModule.supportScoreForTopic(jaimini, focusHouses, core.planets)
        val (nadiScore, nadiNotes) = NadiModule.supportScoreForTopic(nadi, topic)

        // Topic-specific Jaimini karaka tweaks
        val jaiAdj = jaiminiTopicBoost(topic, jaimini, core)
        val jaiminiFinal = (jaiScore + jaiAdj.first).coerceIn(0.0, 1.0)
        val jaiminiNotes = jaiNotes + jaiAdj.second

        val supports = listOf(
            SystemSupport("Parashari", para, paraNotes),
            SystemSupport("Jaimini", jaiminiFinal, jaiminiNotes),
            SystemSupport("KP", kpScore, kpNotes),
            SystemSupport("Nadi", nadiScore, nadiNotes)
        )
        val agree = supports.filter { it.score >= THRESHOLD }.map { it.system }
        // Raw convergence from heuristics — not a validated probability.
        val rawStatus = when {
            agree.size >= 3 -> "strong"
            agree.size == 2 -> "conditional"
            else -> "unlikely"
        }
        // Approximate birth time: lagna, KP subs, and fine dashas are unreliable → never claim "strong".
        val status = if (birth.precision == TimePrecision.APPROXIMATE && rawStatus == "strong") {
            "conditional"
        } else {
            rawStatus
        }

        val maha = ParashariModule.currentMaha(vim)
        val antar = ParashariModule.currentAntar(vim)
        val timing = TimingWindows.buildLines(
            topic = topic,
            vim = vim,
            chara = jaimini.charaDasha,
            topicLords = topicDashaLords(topic),
            precision = birth.precision,
            status = status,
            currentMaha = maha,
            currentAntar = antar
        )

        return TopicReading(
            topic = topic,
            status = status,
            promise = buildPromise(topic, core, yogas, jaimini, nadi, focusHouses),
            obstacles = buildObstacles(topic, core, yogas, status),
            timing = timing,
            remedies = buildRemedies(topic),
            systemsAgree = agree,
            systemSupports = supports,
            dharmaNote = DHARMA
        )
    }

    private fun jaiminiTopicBoost(
        topic: LifeTopic,
        j: JaiminiBundle,
        core: GanitaEngine.CoreChart
    ): Pair<Double, List<String>> {
        val notes = mutableListOf<String>()
        var add = 0.0
        when (topic) {
            LifeTopic.CAREER -> {
                val amk = j.charaKarakas[CharaKaraka.AMK]
                val pos = core.planets.firstOrNull { it.planet == amk }
                if (pos != null && pos.house in listOf(1, 2, 10, 11)) {
                    add += 0.08
                    notes += "Career significator (${amk?.displayName}) sits in the ${housePhrase(pos.house)}."
                }
            }
            LifeTopic.MARRIAGE -> {
                val dk = j.charaKarakas[CharaKaraka.DK]
                notes += "Marriage significator (Darakaraka): ${dk?.displayName}."
                notes += "Marriage image sign (Upapada): ${j.upapadaSign.displayName}."
                val dkPos = core.planets.firstOrNull { it.planet == dk }
                if (dkPos != null && dkPos.house in listOf(1, 5, 7, 9, 11)) add += 0.08
            }
            LifeTopic.CHILDREN -> {
                val pk = j.charaKarakas[CharaKaraka.PK]
                notes += "Children significator (Putrakaraka): ${pk?.displayName}."
                if (core.planets.any { it.planet == pk && it.house in listOf(1, 5, 9, 11) }) add += 0.08
            }
            LifeTopic.SPIRITUAL -> {
                notes += "Soul-purpose sign (Karakamsha): ${j.karakamshaSign.displayName}."
                val ak = j.charaKarakas[CharaKaraka.AK]
                if (core.planets.any { it.planet == ak && it.house in listOf(1, 5, 9, 12) }) add += 0.08
            }
            else -> notes += "Soul significator (Atmakaraka): ${j.charaKarakas[CharaKaraka.AK]?.displayName}."
        }
        return add to notes
    }

    private fun parashariScore(
        topic: LifeTopic,
        core: GanitaEngine.CoreChart,
        vim: List<VimshottariPeriod>,
        yogas: List<YogaResult>,
        shadbala: List<com.astrointel.jyotish.domain.model.ShadbalaSnapshot>
    ): Pair<Double, List<String>> {
        val notes = mutableListOf<String>()
        var score = 0.4
        val focus = KpModule.housesForTopic(topic)
        focus.forEach { h ->
            val occ = core.planets.filter { it.house == h }
            if (occ.isNotEmpty()) {
                score += 0.06
                notes += "${housePhrase(h).replaceFirstChar { it.uppercase() }} has ${occ.joinToString { it.planet.displayName }}."
            } else {
                val lord = core.houses[h - 1].rashi.lord
                val lordPos = core.planets.first { it.planet == lord }
                notes += "The lord of the ${housePhrase(h)}, ${lord.displayName}, sits in the ${housePhrase(lordPos.house)}."
                if (lordPos.house in listOf(1, 4, 5, 7, 9, 10, 11)) score += 0.04
            }
        }

        // Varga confirmation
        when (topic) {
            LifeTopic.CAREER -> {
                val d10 = core.vargas["D10"]
                val d10Sun = d10?.positions?.get(Planet.SUN)
                val d10Merc = d10?.positions?.get(Planet.MERCURY)
                if (d10Sun != null) notes += "Career chart (D10): Sun is in ${d10Sun.rashi.displayName}."
                if (d10Merc != null) notes += "Career chart (D10): Mercury is in ${d10Merc.rashi.displayName}."
                score += 0.05
            }
            LifeTopic.MARRIAGE -> {
                val d9v = core.d9.positions[Planet.VENUS]
                if (d9v != null) {
                    notes += "Marriage chart (D9): Venus is in ${d9v.rashi.displayName}."
                    score += 0.06
                }
            }
            LifeTopic.CHILDREN -> {
                notes += "Children chart (D7) is available to refine this topic."
                score += 0.04
            }
            LifeTopic.SPIRITUAL -> {
                val d9j = core.d9.positions[Planet.JUPITER]
                if (d9j != null) notes += "Dharma chart (D9): Jupiter is in ${d9j.rashi.displayName}."
            }
            else -> {}
        }

        val topicYogas = yogas.filter { it.present && yogaRelevant(it.name, topic) }
        if (topicYogas.isNotEmpty()) {
            score += 0.1
            notes += "Combinations found: ${topicYogas.joinToString { it.name }}."
        }

        val maha = ParashariModule.currentMaha(vim)
        if (maha != null) {
            notes += "Current main life period: ${maha.lord.displayName}."
            val pos = core.planets.firstOrNull { it.planet == maha.lord }
            if (pos != null && pos.house in focus) score += 0.08
            notes += ParashariModule.dashaInterpretation(maha.lord, pos?.house, yogas)
        }

        val topStrength = shadbala.take(3).joinToString { it.planet.displayName }
        notes += "Currently stronger planets: $topStrength."

        return score.coerceIn(0.0, 1.0) to notes
    }

    private fun yogaRelevant(name: String, topic: LifeTopic): Boolean {
        val n = name.lowercase()
        return when (topic) {
            LifeTopic.CAREER -> n.contains("raja") || n.contains("budha") || n.contains("shasha") ||
                n.contains("ruchaka") || n.contains("dharma") || n.contains("bhadra") || n.contains("kahala")
            LifeTopic.MARRIAGE -> n.contains("malavya") || n.contains("gaja") || n.contains("hamsa")
            LifeTopic.FINANCE -> n.contains("lakshmi") || n.contains("chandra-mangala") || n.contains("budha") || n.contains("raja")
            LifeTopic.HEALTH -> n.contains("kemadruma") || n.contains("neecha")
            LifeTopic.CHILDREN -> n.contains("hamsa") || n.contains("gaja")
            LifeTopic.FOREIGN_TRAVEL -> n.contains("rahu") || n.contains("parivartana")
            LifeTopic.SPIRITUAL -> n.contains("hamsa") || n.contains("gaja") || n.contains("ketu")
        }
    }

    private fun topicDashaLords(topic: LifeTopic): List<Planet> = when (topic) {
        LifeTopic.CAREER -> listOf(Planet.SUN, Planet.MARS, Planet.MERCURY, Planet.JUPITER, Planet.SATURN)
        LifeTopic.MARRIAGE -> listOf(Planet.VENUS, Planet.JUPITER, Planet.MOON)
        LifeTopic.HEALTH -> listOf(Planet.SUN, Planet.MOON, Planet.MARS)
        LifeTopic.FINANCE -> listOf(Planet.JUPITER, Planet.VENUS, Planet.MERCURY, Planet.MOON)
        LifeTopic.CHILDREN -> listOf(Planet.JUPITER, Planet.MOON, Planet.MERCURY)
        LifeTopic.FOREIGN_TRAVEL -> listOf(Planet.RAHU, Planet.MOON, Planet.SATURN, Planet.JUPITER)
        LifeTopic.SPIRITUAL -> listOf(Planet.KETU, Planet.JUPITER, Planet.SUN, Planet.SATURN)
    }

    private fun buildPromise(
        topic: LifeTopic,
        core: GanitaEngine.CoreChart,
        yogas: List<YogaResult>,
        jaimini: JaiminiBundle,
        nadi: NadiBundle,
        focusHouses: List<Int>
    ): List<String> {
        val list = mutableListOf<String>()
        list += "Your rising sign (Lagna) is ${core.lagnaRashi.displayName}. For ${topic.displayName.lowercase()}, the chart looks mainly at ${focusHouses.joinToString { housePhrase(it) }}."
        focusHouses.take(2).forEach { h ->
            val cusp = core.houses[h - 1]
            list += "The ${housePhrase(h)} begins in ${cusp.rashi.displayName}, ruled by ${cusp.rashi.lord.displayName}."
        }
        when (topic) {
            LifeTopic.CAREER -> {
                list += "How the world sees you (Arudha Lagna) is coloured by ${jaimini.arudhaLagnaSign.displayName}."
                list += "Career significator (Amatyakaraka): ${jaimini.charaKarakas[CharaKaraka.AMK]?.displayName}."
            }
            LifeTopic.MARRIAGE -> {
                list += "Marriage image (Upapada) is ${jaimini.upapadaSign.displayName}; marriage significator (Darakaraka) is ${jaimini.charaKarakas[CharaKaraka.DK]?.displayName}."
            }
            LifeTopic.CHILDREN -> list += "Children significator (Putrakaraka): ${jaimini.charaKarakas[CharaKaraka.PK]?.displayName}."
            LifeTopic.SPIRITUAL -> list += "Soul-purpose sign (Karakamsha): ${jaimini.karakamshaSign.displayName}."
            LifeTopic.FOREIGN_TRAVEL -> list += "Long-travel and abroad themes are read from the 9th and 12th houses, plus Rahu links."
            LifeTopic.FINANCE -> list += "Money promise is read from the 2nd and 11th houses and from wealth combinations."
            LifeTopic.HEALTH -> list += "Vitality is read from the rising sign, the Moon and the 6th house — this is not a medical diagnosis."
        }
        yogas.filter { it.present && yogaRelevant(it.name, topic) }.take(3).forEach {
            list += "${it.name}: ${it.description}"
        }
        nadi.patterns.filter { it.present && topic in it.topics }.take(2).forEach {
            list += "Extra Nadi pattern: ${it.name}."
        }
        if (list.size < 3) {
            list += "The promise is judged from house lords, current life periods, and whether several methods agree."
        }
        return list
    }

    private fun buildObstacles(
        topic: LifeTopic,
        core: GanitaEngine.CoreChart,
        yogas: List<YogaResult>,
        status: String
    ): List<String> {
        val list = mutableListOf<String>()
        val dust = core.planets.filter { it.house in listOf(6, 8, 12) }
        if (dust.isNotEmpty() && topic in listOf(LifeTopic.HEALTH, LifeTopic.MARRIAGE, LifeTopic.CAREER)) {
            list += "Some planets sit in more demanding houses (${dust.joinToString { "${it.planet.displayName} in the ${housePhrase(it.house)}" }}). Treat this as a call for patience, not fear."
        }
        yogas.filter { it.present && (it.name.contains("Kemadruma") || it.name.contains("Neecha")) }
            .forEach { list += "${it.name}: ${it.strengthNote}. ${it.bhangaNote}" }
        if (status != "strong") list += "The methods do not fully agree — stay flexible and do not treat any date as fixed."
        when (topic) {
            LifeTopic.HEALTH -> {
                list += "Seek licensed medical care for symptoms. This reading is not diagnosis, prognosis, or treatment."
                list += "Never delay emergency care because of a chart, dasha, or remedy."
            }
            LifeTopic.MARRIAGE -> list += "Charts describe tendencies, not compulsion. Consent, character, and law matter most."
            LifeTopic.CHILDREN -> list += "Progeny themes are sensitive — not fertility medical advice. Consult clinicians when relevant."
            LifeTopic.FINANCE -> list += "Never replace financial planning, legal advice, or risk management with chart claims."
            else -> list += "Never abandon professional counsel for chart advice alone."
        }
        return list
    }

    private fun buildRemedies(topic: LifeTopic): List<String> {
        val base = listOf(
            "Prefer traditional actions: prayer or mantra, giving (dana), fasting (vrata), worship (puja), service and a steady lifestyle.",
            "Honest daily effort is the strongest remedy in every area."
        )
        val specific = when (topic) {
            LifeTopic.CAREER -> listOf(
                "Skill practice as daily dharma; support teachers and tools via dana.",
                "Mantra for weak career significators only with classical guidance."
            )
            LifeTopic.MARRIAGE -> listOf(
                "Cultivate satya and respect in speech.",
                "Friday seva / simple Venusian dana if Venus is weak — with guidance."
            )
            LifeTopic.HEALTH -> listOf(
                "Sleep, diet, and movement that protect the body as temple.",
                "Surya namaskar or gentle sun mindfulness if Sun/lagna weak — not medical substitute."
            )
            LifeTopic.FINANCE -> listOf(
                "Dana of a portion of income; avoid greed-driven remedies.",
                "Jupiterian study and fair dealing strengthen wealth ethics."
            )
            LifeTopic.CHILDREN -> listOf(
                "Care for children in need; Jupiterian habits of teaching and patience.",
                "Family harmony practices over fear-based rituals."
            )
            LifeTopic.FOREIGN_TRAVEL -> listOf(
                "Tirtha / pilgrimage mindset: travel as learning, not escape.",
                "Respect local dharma and law wherever you go."
            )
            LifeTopic.SPIRITUAL -> listOf(
                "Svadhyaya, japa, and satya — steady practice over intensity spikes.",
                "Seva without display; Ketu themes purify attachment."
            )
        }
        return specific + base
    }

    private fun housePhrase(house: Int): String = when (house) {
        1 -> "1st house (self and body)"
        2 -> "2nd house (money and family)"
        3 -> "3rd house (effort and siblings)"
        4 -> "4th house (home and mother)"
        5 -> "5th house (children and creativity)"
        6 -> "6th house (work, service and health struggles)"
        7 -> "7th house (marriage and partners)"
        8 -> "8th house (sudden change and hidden matters)"
        9 -> "9th house (dharma, luck and long travel)"
        10 -> "10th house (career and public life)"
        11 -> "11th house (gains and friends)"
        else -> "12th house (loss, abroad and retreat)"
    }
}
