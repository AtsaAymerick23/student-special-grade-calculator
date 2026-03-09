package com.ictu.gradecalc

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import com.ictu.gradecalc.model.AppScreen
import com.ictu.gradecalc.ui.screens.*
import com.ictu.gradecalc.ui.theme.ICTUTheme
import com.ictu.gradecalc.util.AppViewModel
import java.awt.Dimension
import java.awt.Toolkit

/**
 * Application entry point.
 *
 * OOP architecture summary:
 *  ┌──────────────────────────────────────────────────────────────────┐
 *  │ Calculator (abstract)                                            │
 *  │   ├─ GradeCalculator   — ICTU grade boundary logic              │
 *  │   └─ StatisticsCalculator — median, std-dev, percentiles        │
 *  │                                                                  │
 *  │ Services                                                         │
 *  │   ├─ ExcelService      — Apache POI read/write                  │
 *  │   └─ GoogleSheetsService — OkHttp fetch → CSV → ExcelService    │
 *  │                                                                  │
 *  │ AppViewModel (MVVM)    — state + coroutine orchestration         │
 *  │                                                                  │
 *  │ UI (Compose)                                                     │
 *  │   Splash → Home → Processing → Results                          │
 *  └──────────────────────────────────────────────────────────────────┘
 */
fun main() = application {

    val vm    = remember { AppViewModel() }
    val state = rememberWindowState(width = 1300.dp, height = 820.dp)

    Window(
        onCloseRequest = { vm.dispose(); exitApplication() },
        state  = state,
        title  = "ICTU Student Grade Calculator"
    ) {
        // Set minimum window size
        window.minimumSize = Dimension(980, 620)

        // Centre on screen at launch
        LaunchedEffect(Unit) {
            val s = Toolkit.getDefaultToolkit().screenSize
            window.setLocation((s.width - window.width) / 2,
                               (s.height - window.height) / 2)
        }

        ICTUTheme {
            AnimatedContent(
                targetState   = vm.screen,
                transitionSpec = {
                    when (targetState) {
                        AppScreen.Splash ->
                            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                        AppScreen.Home ->
                            slideInHorizontally(tween(380)) { -it } + fadeIn(tween(380)) togetherWith
                            slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300))
                        AppScreen.Processing ->
                            fadeIn(tween(280)) togetherWith fadeOut(tween(200))
                        AppScreen.Results ->
                            slideInHorizontally(tween(400)) { it } + fadeIn(tween(400)) togetherWith
                            slideOutHorizontally(tween(300)) { -it } + fadeOut(tween(300))
                    }
                },
                label = "screenNav"
            ) { screen ->
                when (screen) {
                    AppScreen.Splash -> SplashScreen(onComplete = { vm.onSplashDone() })

                    AppScreen.Home -> HomeScreen(
                        onProcessExcel  = { vm.processExcel(it) },
                        onProcessSheets = { vm.processSheets(it) },
                        errorMsg        = vm.errorMessage,
                        onDismissError  = { vm.dismissError() },
                        boundaries      = vm.gradeBoundaries()
                    )

                    AppScreen.Processing -> ProcessingScreen(vm.processingLabel)

                    AppScreen.Results -> {
                        val summary = vm.gradeSummary
                        if (summary != null) {
                            ResultsScreen(
                                records         = vm.processedRecords,
                                summary         = summary,
                                median          = vm.statsMedian,
                                stdDev          = vm.statsStdDev,
                                p25             = vm.statsP25,
                                p75             = vm.statsP75,
                                onDownload      = { vm.downloadResults() },
                                onStartOver     = { vm.goHome() },
                                downloadSuccess = vm.downloadSuccess
                            )
                        }
                    }
                }
            }
        }
    }
}
