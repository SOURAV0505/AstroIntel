package com.astrointel.jyotish.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.repository.SettingsRepository
import com.astrointel.jyotish.domain.repository.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "astro_settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private object Keys {
        val analytics = booleanPreferencesKey("analytics_enabled")
        val chartStyle = stringPreferencesKey("default_chart_style")
        val disclosure = booleanPreferencesKey("engine_disclosure_accepted")
        val uiMode = stringPreferencesKey("ui_mode")
        val language = stringPreferencesKey("app_language")
        val onboarding = booleanPreferencesKey("onboarding_complete")
    }

    override val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            analyticsEnabled = prefs[Keys.analytics] ?: false,
            defaultChartStyle = prefs[Keys.chartStyle]?.let {
                runCatching { ChartStyle.valueOf(it) }.getOrDefault(ChartStyle.NORTH)
            } ?: ChartStyle.NORTH,
            engineDisclosureAccepted = prefs[Keys.disclosure] ?: false,
            guestMode = true,
            uiMode = prefs[Keys.uiMode]?.let {
                runCatching { AppUiMode.valueOf(it) }.getOrDefault(AppUiMode.CALM)
            } ?: AppUiMode.CALM,
            language = AppLanguage.fromTag(prefs[Keys.language] ?: "en"),
            onboardingComplete = prefs[Keys.onboarding] ?: false
        )
    }

    override suspend fun setAnalyticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.analytics] = enabled }
    }

    override suspend fun setDefaultChartStyle(style: ChartStyle) {
        context.dataStore.edit { it[Keys.chartStyle] = style.name }
    }

    override suspend fun setEngineDisclosureAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.disclosure] = accepted }
    }

    override suspend fun setUiMode(mode: AppUiMode) {
        context.dataStore.edit { it[Keys.uiMode] = mode.name }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.language] = language.tag }
    }

    override suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.onboarding] = complete }
    }

    override suspend fun getOnce(): UserSettings = settings.first()
}
