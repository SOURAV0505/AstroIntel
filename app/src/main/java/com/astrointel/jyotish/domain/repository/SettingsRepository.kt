package com.astrointel.jyotish.domain.repository

import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.model.ChartStyle
import kotlinx.coroutines.flow.Flow

data class UserSettings(
    val analyticsEnabled: Boolean = false,
    val defaultChartStyle: ChartStyle = ChartStyle.NORTH,
    val engineDisclosureAccepted: Boolean = false,
    val guestMode: Boolean = true,
    val uiMode: AppUiMode = AppUiMode.CALM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val onboardingComplete: Boolean = false
)

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setAnalyticsEnabled(enabled: Boolean)
    suspend fun setDefaultChartStyle(style: ChartStyle)
    suspend fun setEngineDisclosureAccepted(accepted: Boolean)
    suspend fun setUiMode(mode: AppUiMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setOnboardingComplete(complete: Boolean)
    suspend fun getOnce(): UserSettings
}
