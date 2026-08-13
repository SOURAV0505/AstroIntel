package com.astrointel.jyotish.domain.rectify

import com.astrointel.jyotish.domain.ganita.GanitaEngine
import com.astrointel.jyotish.domain.kp.KpModule
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.nadi.NadiModule

/**
 * Lightweight birth-time rectification scan.
 * Sweeps a window around an approximate time and scores candidates using KP event support
 * + lagna stability heuristics for stated life events.
 *
 * Not a substitute for a professional Jyotishi; outputs ranked hypotheses only.
 */
object BirthTimeRectifier {

    data class LifeEvent(
        val year: Int,
        val month: Int = 6,
        val topic: LifeTopic,
        val label: String = topic.displayName
    )

    data class Candidate(
        val hour: Int,
        val minute: Int,
        val second: Int,
        val score: Double,
        val lagna: String,
        val notes: List<String>
    )

    data class Result(
        val base: BirthData,
        val windowMinutes: Int,
        val stepMinutes: Int,
        val candidates: List<Candidate>,
        val disclaimer: String =
            "Rectification is heuristic. Confirm with verified records and a qualified Jyotishi before relying on a time."
    )

    fun scan(
        base: BirthData,
        events: List<LifeEvent>,
        windowMinutes: Int = 90,
        stepMinutes: Int = 5,
        topN: Int = 8
    ): Result {
        val clampedWindow = windowMinutes.coerceIn(15, 180)
        val step = stepMinutes.coerceIn(1, 15)
        val baseTotalMin = base.hour * 60 + base.minute
        val start = (baseTotalMin - clampedWindow).coerceAtLeast(0)
        val end = (baseTotalMin + clampedWindow).coerceAtMost(23 * 60 + 59)

        val scored = mutableListOf<Candidate>()
        var m = start
        while (m <= end) {
            val h = m / 60
            val min = m % 60
            val trial = base.copy(
                hour = h,
                minute = min,
                second = 0,
                precision = TimePrecision.PRECISE
            )
            scored += scoreCandidate(trial, events)
            m += step
        }

        val ranked = scored.sortedByDescending { it.score }.take(topN)
        return Result(
            base = base,
            windowMinutes = clampedWindow,
            stepMinutes = step,
            candidates = ranked
        )
    }

    private fun scoreCandidate(birth: BirthData, events: List<LifeEvent>): Candidate {
        val core = GanitaEngine.compute(birth)
        val kp = KpModule.buildTable(birth)
        val nadi = NadiModule.analyze(core.planets, core.houses, core.d9, core.lagna)
        val notes = mutableListOf<String>()
        var score = 0.0

        if (events.isEmpty()) {
            // Structure-only: prefer chart with clear lagna (not on cusp) + KP sub coherence
            val deg = core.lagna % 30.0
            val cuspDist = minOf(deg, 30.0 - deg)
            score += (cuspDist / 15.0).coerceIn(0.0, 1.0) * 0.35
            notes += "Lagna ${core.lagnaRashi.displayName} ${"%.1f".format(deg)}° (distance from cusp ${"%.1f".format(cuspDist)}°)"
            val moon = core.planets.first { it.planet == Planet.MOON }
            notes += "Moon ${moon.rashi.displayName} H${moon.house}"
            score += 0.2
        } else {
            events.forEach { ev ->
                val houses = KpModule.housesForTopic(ev.topic)
                val (kpScore, kpNotes) = KpModule.eventSupport(kp, houses, KpModule.denialForTopic(ev.topic))
                val (nadiScore, _) = NadiModule.supportScoreForTopic(nadi, ev.topic)
                val combined = kpScore * 0.7 + nadiScore * 0.3
                score += combined
                notes += "${ev.label} (${ev.year}): KP ${"%.0f".format(kpScore * 100)} · Nadi ${"%.0f".format(nadiScore * 100)}"
                if (kpNotes.isNotEmpty()) notes += "  ${kpNotes.first()}"
            }
            score /= events.size.coerceAtLeast(1)
        }

        // Mild preference for times not exactly on 0° lagna cusp
        val degInSign = core.lagna % 30.0
        if (degInSign in 1.0..29.0) score += 0.02

        return Candidate(
            hour = birth.hour,
            minute = birth.minute,
            second = birth.second,
            score = score.coerceIn(0.0, 1.0),
            lagna = "${core.lagnaRashi.displayName} ${"%.2f".format(degInSign)}°",
            notes = notes.take(8)
        )
    }

    /** Apply a candidate clock back onto birth data (marks PRECISE). */
    fun applyCandidate(base: BirthData, candidate: Candidate): BirthData =
        base.copy(
            hour = candidate.hour,
            minute = candidate.minute,
            second = candidate.second,
            precision = TimePrecision.PRECISE
        )

    fun formatClock(c: Candidate): String =
        "%02d:%02d".format(c.hour, c.minute)
}
