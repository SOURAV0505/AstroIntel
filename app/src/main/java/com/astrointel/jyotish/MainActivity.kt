package com.astrointel.jyotish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.repository.SettingsRepository
import com.astrointel.jyotish.ui.navigation.AstroNavHost
import com.astrointel.jyotish.ui.theme.AstroIntelTheme
import com.astrointel.jyotish.ui.theme.CalmBg
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.VoidBlack
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.settings.collectAsState(initial = null)

            LaunchedEffect(settings?.language?.tag) {
                val tag = settings?.language?.tag ?: return@LaunchedEffect
                val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (current != tag) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                }
            }

            val ready = settings
            if (ready == null) {
                Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RadioCyan)
                    }
                }
            } else {
                AstroIntelTheme(uiMode = ready.uiMode) {
                    val bg = if (ready.uiMode == AppUiMode.CALM) CalmBg else VoidBlack
                    Surface(modifier = Modifier.fillMaxSize(), color = bg) {
                        AstroNavHost(settingsRepository = settingsRepository)
                    }
                }
            }
        }
    }
}
