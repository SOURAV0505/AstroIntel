package com.astrointel.jyotish.ui.navigation

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.repository.SettingsRepository
import com.astrointel.jyotish.domain.repository.UserSettings
import com.astrointel.jyotish.ui.ReadingViewModel
import com.astrointel.jyotish.ui.screens.BirthFormScreen
import com.astrointel.jyotish.ui.screens.HomeScreen
import com.astrointel.jyotish.ui.screens.LearningScreen
import com.astrointel.jyotish.ui.screens.LibraryScreen
import com.astrointel.jyotish.ui.screens.OnboardingScreen
import com.astrointel.jyotish.ui.screens.RectifyScreen
import com.astrointel.jyotish.ui.screens.ResultsScreen
import com.astrointel.jyotish.ui.screens.SettingsScreen
import com.astrointel.jyotish.ui.theme.CalmBg
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.VoidBlack

object Routes {
    const val HOME = "home"
    const val BIRTH = "birth"
    const val RESULTS = "results"
    const val LEARNING = "learning"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val RECTIFY = "rectify"
}

private data class TabItem(val route: String, val labelRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AstroNavHost(
    vm: ReadingViewModel = hiltViewModel(),
    settingsRepository: SettingsRepository
) {
    val nav = rememberNavController()
    val state by vm.state.collectAsState()
    val recent by vm.recentCharts.collectAsState()
    val settings by settingsRepository.settings.collectAsState(initial = UserSettings())
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val scaffoldBg = if (settings.uiMode == AppUiMode.CALM) CalmBg else VoidBlack

    LaunchedEffect(state.chartId, state.chart) {
        if (state.chart != null) {
            val dest = nav.currentBackStackEntry?.destination?.route
            if (dest != Routes.RESULTS) {
                nav.navigate(Routes.RESULTS) {
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(state.snackbar) {
        state.snackbar?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearSnackbar()
        }
    }

    LaunchedEffect(state.shareText) {
        state.shareText?.let { text ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_subject))
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser)))
            vm.clearShare()
        }
    }

    val tabs = listOf(
        TabItem(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
        TabItem(Routes.LIBRARY, R.string.nav_library, Icons.Filled.Star),
        TabItem(Routes.LEARNING, R.string.nav_learn, Icons.AutoMirrored.Filled.MenuBook),
        TabItem(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings)
    )
    val showBottomBar = settings.onboardingComplete && currentRoute in tabs.map { it.route }

    Scaffold(
        containerColor = scaffoldBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = scaffoldBg.copy(alpha = 0.95f)) {
                    tabs.forEach { tab ->
                        val label = stringResource(tab.labelRes)
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RadioCyan,
                                selectedTextColor = RadioCyan,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = RadioCyan.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                if (!settings.onboardingComplete) {
                    OnboardingScreen(
                        language = settings.language,
                        uiMode = settings.uiMode,
                        onLanguageChange = vm::setLanguage,
                        onUiModeChange = vm::setUiMode,
                        onFinished = vm::completeOnboarding
                    )
                } else {
                    HomeScreen(
                        recent = recent.take(3),
                        language = settings.language,
                        onLanguageChange = vm::setLanguage,
                        onSeriousReading = { nav.navigate(Routes.BIRTH) },
                        onLearning = { nav.navigate(Routes.LEARNING) },
                        onLibrary = { nav.navigate(Routes.LIBRARY) },
                        onRectify = { nav.navigate(Routes.RECTIFY) },
                        onOpenChart = { id ->
                            vm.openSavedChart(id)
                        }
                    )
                }
            }
            composable(Routes.BIRTH) {
                BirthFormScreen(
                    form = state.form,
                    selectedTopics = state.selectedTopics,
                    isLoading = state.isLoading,
                    error = state.error,
                    onFormChange = vm::updateForm,
                    onToggleTopic = vm::toggleTopic,
                    onPlaceSelected = vm::applyPlace,
                    onCompute = vm::computeReading,
                    onRectify = { nav.navigate(Routes.RECTIFY) },
                    onClearSample = vm::clearToBlankForm,
                    onRestoreSample = vm::restoreSampleForm,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.RECTIFY) {
                RectifyScreen(
                    form = state.form,
                    isLoading = state.rectifyLoading,
                    result = state.rectifyResult,
                    error = state.rectifyError,
                    onRun = vm::runRectification,
                    onApply = { c ->
                        vm.applyRectifiedCandidate(c)
                        nav.navigate(Routes.BIRTH) {
                            launchSingleTop = true
                        }
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.RESULTS) {
                val chart = state.chart
                if (chart == null) {
                    LaunchedEffect(Unit) {
                        nav.popBackStack(Routes.HOME, inclusive = false)
                    }
                } else {
                    ResultsScreen(
                        chart = chart,
                        activeTab = state.activeDetailTab,
                        isLoading = state.isLoading,
                        onTab = vm::setDetailTab,
                        onShare = vm::prepareShare,
                        onBack = {
                            vm.clearChart()
                            nav.popBackStack(Routes.HOME, inclusive = false)
                        }
                    )
                }
            }
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    charts = recent,
                    onOpen = { id -> vm.openSavedChart(id) },
                    onDelete = vm::deleteSaved,
                    onToggleFavorite = vm::toggleFavoriteSaved,
                    onNewReading = { nav.navigate(Routes.BIRTH) },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.LEARNING) {
                LearningScreen(
                    onBack = { nav.popBackStack() },
                    onOpened = { }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settingsRepository = settingsRepository,
                    onAnalyticsChange = vm::setAnalyticsEnabled,
                    onChartStyleChange = vm::setDefaultChartStyle,
                    onUiModeChange = vm::setUiMode,
                    onLanguageChange = vm::setLanguage,
                    onDeleteAllCharts = vm::deleteAllSaved,
                    onOpenRectify = { nav.navigate(Routes.RECTIFY) },
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}
