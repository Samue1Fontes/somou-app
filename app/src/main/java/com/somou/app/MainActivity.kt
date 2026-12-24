package com.somou.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.somou.app.domain.model.ThemeAppearance
import com.somou.app.ui.components.SomouSplashOverlay
import com.somou.app.ui.components.ThemePickerSheet
import com.somou.app.ui.screen.CartScreen
import com.somou.app.ui.screen.HistoryDetailScreen
import com.somou.app.ui.screen.HistoryScreen
import com.somou.app.ui.theme.ThemeTransitionContainer
import com.somou.app.ui.viewmodel.CartViewModel
import com.somou.app.ui.viewmodel.HistoryViewModel
import com.somou.app.ui.viewmodel.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

private enum class SomouRoute {
    CART,
    HISTORY,
    HISTORY_DETAIL
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val cartViewModel: CartViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = true

        setContent {
            val themePreference by themeViewModel.themePreference.collectAsStateWithLifecycle()
            val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
            val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themePreference.appearance) {
                ThemeAppearance.LIGHT -> false
                ThemeAppearance.DARK -> true
                ThemeAppearance.SYSTEM -> systemDark
            }
            val resolvedPalette = themePreference.resolvePalette()

            var currentRoute by remember { mutableStateOf(SomouRoute.CART) }
            var showThemePicker by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }
            var splashRevealing by remember { mutableStateOf(false) }

            LaunchedEffect(isDarkTheme, showSplash, splashRevealing) {
                val lightBars = if (showSplash && !splashRevealing) true else !isDarkTheme
                insetsController.isAppearanceLightStatusBars = lightBars
                insetsController.isAppearanceLightNavigationBars = lightBars
            }

            BackHandler(enabled = currentRoute != SomouRoute.CART) {
                currentRoute = when (currentRoute) {
                    SomouRoute.HISTORY_DETAIL -> {
                        historyViewModel.closeTripDetail()
                        SomouRoute.HISTORY
                    }
                    SomouRoute.HISTORY -> SomouRoute.CART
                    SomouRoute.CART -> SomouRoute.CART
                }
            }

            ThemeTransitionContainer(
                paletteId = resolvedPalette,
                darkTheme = isDarkTheme
            ) { _, renderedDark ->
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "route_transition"
                    ) { route ->
                        when (route) {
                            SomouRoute.CART -> CartScreen(
                                uiState = cartState,
                                events = cartViewModel.events,
                                isDarkTheme = renderedDark,
                                hapticsEnabled = themePreference.hapticsEnabled,
                                onOpenHistory = { currentRoute = SomouRoute.HISTORY },
                                onToggleLightDark = { themeViewModel.toggleLightDark(renderedDark) },
                                onOpenThemePicker = { showThemePicker = true },
                                onDigitPressed = cartViewModel::onDigitPressed,
                                onDoubleZeroPressed = cartViewModel::onDoubleZeroPressed,
                                onBackspacePressed = cartViewModel::onBackspacePressed,
                                onClearPricePressed = cartViewModel::onClearPricePressed,
                                onIncrementQuantity = cartViewModel::onIncrementQuantity,
                                onDecrementQuantity = cartViewModel::onDecrementQuantity,
                                onNameChanged = cartViewModel::onNameChanged,
                                onSelectName = cartViewModel::onSelectName,
                                onClearName = cartViewModel::onClearName,
                                onToggleNameEditor = cartViewModel::onToggleNameEditor,
                                onToggleGroupExpanded = cartViewModel::onToggleGroupExpanded,
                                onAddMoreToGroup = cartViewModel::onAddMoreToGroup,
                                onIncrementGroupUnit = cartViewModel::onIncrementGroupUnit,
                                onDecrementGroupUnit = cartViewModel::onDecrementGroupUnit,
                                onIncrementItem = cartViewModel::onIncrementItemQuantity,
                                onDecrementItem = cartViewModel::onDecrementItemQuantity,
                                onReorderGroups = cartViewModel::onReorderGroups,
                                onSubmitItem = cartViewModel::onSubmitItem,
                                onUpdateItem = cartViewModel::onUpdateItem,
                                onRenameGroup = cartViewModel::onRenameGroup,
                                onRemoveGroup = cartViewModel::onRemoveGroup,
                                onClearCart = cartViewModel::onClearCart,
                                onStartNewTrip = cartViewModel::onStartNewTrip,
                                onUndo = cartViewModel::onUndoLastAction
                            )

                            SomouRoute.HISTORY -> HistoryScreen(
                                trips = historyState.trips,
                                onBack = { currentRoute = SomouRoute.CART },
                                onOpenTrip = { tripId ->
                                    historyViewModel.openTrip(tripId)
                                    currentRoute = SomouRoute.HISTORY_DETAIL
                                },
                                onDeleteTrip = historyViewModel::deleteTrip
                            )

                            SomouRoute.HISTORY_DETAIL -> {
                                val detail = historyState.selectedTripDetail
                                if (detail != null) {
                                    HistoryDetailScreen(
                                        detail = detail,
                                        onBack = {
                                            historyViewModel.closeTripDetail()
                                            currentRoute = SomouRoute.HISTORY
                                        },
                                        onDeleteTrip = { tripId ->
                                            historyViewModel.deleteTrip(tripId)
                                            currentRoute = SomouRoute.HISTORY
                                        }
                                    )
                                } else {
                                    HistoryScreen(
                                        trips = historyState.trips,
                                        onBack = { currentRoute = SomouRoute.CART },
                                        onOpenTrip = { tripId ->
                                            historyViewModel.openTrip(tripId)
                                            currentRoute = SomouRoute.HISTORY_DETAIL
                                        },
                                        onDeleteTrip = historyViewModel::deleteTrip
                                    )
                                }
                            }
                        }
                    }

                    if (showThemePicker) {
                        ThemePickerSheet(
                            preference = themePreference,
                            onDismiss = { showThemePicker = false },
                            onSelectAppearance = themeViewModel::setAppearance,
                            onSelectPalette = themeViewModel::setPalette,
                            onToggleHaptics = themeViewModel::setHapticsEnabled
                        )
                    }

                    if (showSplash) {
                        SomouSplashOverlay(
                            onRevealStart = { splashRevealing = true },
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}
