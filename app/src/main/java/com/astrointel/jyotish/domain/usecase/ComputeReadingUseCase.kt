package com.astrointel.jyotish.domain.usecase

import com.astrointel.jyotish.core.error.AppError
import com.astrointel.jyotish.core.error.ErrorMapper
import com.astrointel.jyotish.core.result.Result
import com.astrointel.jyotish.domain.decision.DecisionEngine
import com.astrointel.jyotish.domain.ganita.Ephemeris
import com.astrointel.jyotish.domain.ganita.SwissEphemeris
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.LifeTopic
import javax.inject.Inject

data class ComputeReadingResult(
    val bundle: ChartBundle,
    val engineLabel: String,
    val durationMs: Long
)

class ComputeReadingUseCase @Inject constructor() {

    operator fun invoke(birth: BirthData, topics: List<LifeTopic>): Result<ComputeReadingResult> {
        if (topics.isEmpty()) {
            return Result.error(AppError.Validation("Please choose at least one life area", "topics"))
        }
        return try {
            val start = System.currentTimeMillis()
            val bundle = DecisionEngine.fullReading(birth, topics)
            val duration = System.currentTimeMillis() - start
            val engine = when {
                Ephemeris.lastUsedSwiss && SwissEphemeris.engineMode == SwissEphemeris.EngineMode.SWISS_FILES ->
                    "swiss_files"
                Ephemeris.lastUsedSwiss -> "moshier"
                else -> "fallback"
            }
            Result.success(
                ComputeReadingResult(
                    bundle = bundle,
                    engineLabel = engine,
                    durationMs = duration
                )
            )
        } catch (t: Throwable) {
            Result.error(
                when (val e = ErrorMapper.from(t)) {
                    is AppError.Validation -> e
                    else -> AppError.ComputeFailed(cause = t)
                }
            )
        }
    }
}
