package com.astrointel.jyotish.core.error

/**
 * Typed app errors — map to user messages in the UI layer.
 * Never put birth PII into messages logged to analytics.
 */
sealed class AppError(
    open val message: String,
    open val cause: Throwable? = null
) {
    data class Validation(
        override val message: String,
        val field: String? = null
    ) : AppError(message)

    data class ComputeFailed(
        override val message: String = "Chart calculation failed",
        override val cause: Throwable? = null
    ) : AppError(message, cause)

    data class Storage(
        override val message: String = "Could not save or load chart",
        override val cause: Throwable? = null
    ) : AppError(message, cause)

    data class NotFound(
        override val message: String = "Chart not found"
    ) : AppError(message)

    data class Network(
        override val message: String = "Network unavailable — continuing offline",
        override val cause: Throwable? = null
    ) : AppError(message, cause)

    data class Unknown(
        override val message: String = "Something went wrong",
        override val cause: Throwable? = null
    ) : AppError(message, cause)

    /** Stable code for analytics (no PII). */
    val code: String
        get() = when (this) {
            is Validation -> "validation"
            is ComputeFailed -> "compute_failed"
            is Storage -> "storage"
            is NotFound -> "not_found"
            is Network -> "network"
            is Unknown -> "unknown"
        }
}

object ErrorMapper {
    fun from(t: Throwable): AppError = when (t) {
        is IllegalArgumentException -> AppError.Validation(t.message ?: "Invalid input")
        is IllegalStateException -> AppError.ComputeFailed(t.message ?: "Calculation failed", t)
        is java.io.IOException -> AppError.Storage(cause = t)
        else -> AppError.Unknown(t.message ?: "Something went wrong", t)
    }

    fun userMessage(error: AppError): String = error.message
}
