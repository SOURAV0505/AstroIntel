package com.astrointel.jyotish.domain.usecase

import com.astrointel.jyotish.core.error.AppError
import com.astrointel.jyotish.core.error.ErrorMapper
import com.astrointel.jyotish.core.result.Result
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.repository.ChartRepository
import com.astrointel.jyotish.domain.repository.SavedChartDetail
import com.astrointel.jyotish.domain.repository.SavedChartSummary
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRecentChartsUseCase @Inject constructor(
    private val repo: ChartRepository
) {
    operator fun invoke(limit: Int = 50): Flow<List<SavedChartSummary>> = repo.observeRecent(limit)
}

class SaveChartUseCase @Inject constructor(
    private val repo: ChartRepository
) {
    suspend operator fun invoke(
        birth: BirthData,
        topics: List<LifeTopic>,
        bundle: ChartBundle,
        id: String? = null
    ): Result<String> = try {
        Result.success(repo.save(birth, topics, bundle, id))
    } catch (t: Throwable) {
        Result.error(AppError.Storage(cause = t))
    }
}

class LoadSavedChartUseCase @Inject constructor(
    private val repo: ChartRepository,
    private val compute: ComputeReadingUseCase
) {
    suspend operator fun invoke(id: String): Result<Pair<SavedChartDetail, ChartBundle>> {
        val detail = repo.get(id) ?: return Result.error(AppError.NotFound())
        return when (val r = compute(detail.birth, detail.topics)) {
            is Result.Success -> Result.success(detail to r.data.bundle)
            is Result.Error -> r
        }
    }
}

class DeleteChartUseCase @Inject constructor(
    private val repo: ChartRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> = try {
        repo.delete(id)
        Result.success(Unit)
    } catch (t: Throwable) {
        Result.error(ErrorMapper.from(t))
    }
}

class DeleteAllChartsUseCase @Inject constructor(
    private val repo: ChartRepository
) {
    suspend operator fun invoke(): Result<Unit> = try {
        repo.deleteAll()
        Result.success(Unit)
    } catch (t: Throwable) {
        Result.error(ErrorMapper.from(t))
    }
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repo: ChartRepository
) {
    suspend operator fun invoke(id: String, favorite: Boolean): Result<Unit> = try {
        repo.setFavorite(id, favorite)
        Result.success(Unit)
    } catch (t: Throwable) {
        Result.error(AppError.Storage(cause = t))
    }
}

class ShareReadingFormatter @Inject constructor() {
    /**
     * Privacy-first share: no lat/lon, no seconds, precision flag, ethical footer.
     * Birth place + clock are still sensitive — user chooses to send the sheet.
     */
    fun format(bundle: ChartBundle): String = buildString {
        appendLine("AstroIntel — Vedic reading (tendencies, not fate)")
        appendLine("Place: ${bundle.birthData.placeName}")
        appendLine(
            "Birth: ${bundle.birthData.day}/${bundle.birthData.month}/${bundle.birthData.year} " +
                "%02d:%02d".format(bundle.birthData.hour, bundle.birthData.minute) +
                " · time ${if (bundle.birthData.precision.name == "PRECISE") "exact" else "approximate"}"
        )
        if (bundle.birthData.timezoneId.isNotBlank()) {
            appendLine("Zone: ${bundle.birthData.timezoneId}")
        }
        appendLine("Rising sign (Lagna): ${bundle.lagnaRashi.displayName}")
        appendLine()
        appendLine("Methods: Parashari · Jaimini · KP · Nadi (sidereal). Exact coordinates omitted for privacy.")
        appendLine("Labels show whether several methods agree — not the chance of an event.")
        appendLine()
        bundle.readings.values.forEach { r ->
            val label = statusLabel(r.status)
            appendLine("══ ${r.topic.displayName} [$label] ══")
            if (r.systemsAgree.isNotEmpty()) {
                appendLine("Methods leaning yes: ${r.systemsAgree.joinToString()}")
            }
            appendLine("Positive signs:")
            r.promise.forEach { appendLine(" • $it") }
            appendLine("Possible difficulties:")
            r.obstacles.forEach { appendLine(" • $it") }
            appendLine("Suitable periods:")
            r.timing.forEach { appendLine(" • $it") }
            appendLine("Helpful actions:")
            r.remedies.forEach { appendLine(" • $it") }
            appendLine()
            appendLine(r.dharmaNote)
            appendLine()
        }
        appendLine("— Not medical, legal, or financial advice. Seek professionals for health, court, and money decisions.")
        appendLine("— AstroIntel: free · offline · ad-free. Charts stay on this phone unless you share them.")
    }

    private fun statusLabel(status: String): String = when (status.lowercase()) {
        "strong" -> "Indicated (3+ systems)"
        "conditional" -> "Mixed signals"
        else -> "Unclear / weak"
    }
}
