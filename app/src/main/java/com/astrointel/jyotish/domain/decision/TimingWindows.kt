package com.astrointel.jyotish.domain.decision

import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.model.CharaDashaPeriod
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.Planet
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.model.VimshottariPeriod

/**
 * Multi-system timing: intersect supportive Vimshottari windows with Jaimini Chara periods.
 * Outputs human-readable ranges — not event guarantees.
 */
object TimingWindows {

    data class Interval(
        val startJd: Double,
        val endJd: Double,
        val name: String
    )

    data class Intersection(
        val startJd: Double,
        val endJd: Double,
        val vimLabel: String,
        val charaLabel: String
    ) {
        val durationDays: Double get() = (endJd - startJd).coerceAtLeast(0.0)
    }

    fun buildLines(
        topic: LifeTopic,
        vim: List<VimshottariPeriod>,
        chara: List<CharaDashaPeriod>,
        topicLords: List<Planet>,
        precision: TimePrecision,
        status: String,
        currentMaha: VimshottariPeriod?,
        currentAntar: VimshottariPeriod?
    ): List<String> {
        val nowJd = System.currentTimeMillis() / 86400000.0 + 2440587.5
        val lines = mutableListOf<String>()

        if (currentMaha != null) {
            lines += "You are now in ${currentMaha.lord.displayName}'s main life period, until ${currentMaha.endLabel}."
        }
        if (currentAntar != null) {
            lines += "The current shorter period is ${currentAntar.parentLord?.displayName}–${currentAntar.lord.displayName}, until ${currentAntar.endLabel}."
        }

        val vimIntervals = supportiveVim(vim, topicLords, precision, nowJd)
        val charaIntervals = chara
            .filter { it.endJd > nowJd - 365 }
            .map { Interval(it.startJd, it.endJd, "Chara ${it.sign.displayName}") }

        val hits = intersect(vimIntervals, charaIntervals)
            .filter { it.endJd > nowJd && it.durationDays >= 30 }
            .sortedBy { it.startJd }
            .take(4)

        if (hits.isNotEmpty()) {
            lines += "Times when more than one method agrees (Multi-system):"
            hits.forEach { hit ->
                val start = AstroMath.formatJdDate(hit.startJd)
                val end = AstroMath.formatJdDate(hit.endJd)
                val grain = if (precision == TimePrecision.APPROXIMATE) "shown as a year range" else "shown as a month range"
                lines += " · $start to $end ($grain) — ${hit.vimLabel} with ${hit.charaLabel}"
            }
        } else {
            lines += "No clear overlap between methods in the near future — use single-system periods cautiously."
            vimIntervals.take(3).forEach {
                lines += " · Supportive ${it.name}: ${AstroMath.formatJdDate(it.startJd)} to ${AstroMath.formatJdDate(it.endJd)}"
            }
        }

        chara.firstOrNull { nowJd >= it.startJd && nowJd < it.endJd }?.let {
            lines += "The current Jaimini sign period is ${it.sign.displayName} (${it.startLabel} to ${it.endLabel})."
        }

        if (precision == TimePrecision.APPROXIMATE) {
            lines += "Birth time is approximate, so these windows are broad and minute-level claims are turned off."
            lines += "If you later find a better birth time, run the reading again before acting on timing."
        } else {
            lines += "Birth time is marked as exact. Finer KP timing may narrow months inside these windows — still not a guarantee."
        }

        when (status) {
            "strong" -> lines += "Several methods lean supportive — treat these times as indicated, not certain."
            "conditional" -> lines += "The methods give mixed signals — treat these times as tentative."
            else -> lines += "The methods do not agree enough for firm dates. Prepare rather than predict."
        }

        lines += "${topic.displayName} timing describes a tendency, not fate."
        return lines
    }

    internal fun supportiveVim(
        vim: List<VimshottariPeriod>,
        topicLords: List<Planet>,
        precision: TimePrecision,
        nowJd: Double
    ): List<Interval> {
        val maha = vim.filter { it.level == "maha" && it.lord in topicLords && it.endJd > nowJd - 30 }
        if (precision == TimePrecision.APPROXIMATE) {
            return maha.map {
                Interval(it.startJd, it.endJd, "Maha ${it.lord.displayName}")
            }
        }
        // Precise: prefer antardashas under supportive mahas (or any antar with supportive lord)
        val antars = vim.filter { period ->
            period.level == "antar" &&
                period.endJd > nowJd - 30 &&
                (period.lord in topicLords || period.parentLord in topicLords)
        }
        if (antars.isNotEmpty()) {
            return antars.map {
                Interval(
                    it.startJd,
                    it.endJd,
                    "Antar ${it.parentLord?.displayName ?: "?"}-${it.lord.displayName}"
                )
            }
        }
        return maha.map { Interval(it.startJd, it.endJd, "Maha ${it.lord.displayName}") }
    }

    internal fun intersect(a: List<Interval>, b: List<Interval>): List<Intersection> {
        if (a.isEmpty() || b.isEmpty()) return emptyList()
        val out = mutableListOf<Intersection>()
        for (x in a) {
            for (y in b) {
                val start = maxOf(x.startJd, y.startJd)
                val end = minOf(x.endJd, y.endJd)
                if (end > start) {
                    out += Intersection(start, end, x.name, y.name)
                }
            }
        }
        return out
    }
}
