package com.ictu.gradecalc.util

import androidx.compose.runtime.*
import com.ictu.gradecalc.calculator.GradeCalculator
import com.ictu.gradecalc.calculator.StatisticsCalculator
import com.ictu.gradecalc.model.*
import com.ictu.gradecalc.service.ExcelService
import com.ictu.gradecalc.service.GoogleSheetsService
import kotlinx.coroutines.*
import java.io.File

/**
 * ViewModel — owns all mutable UI state and orchestrates the service/calculator layer.
 *
 * OOP: MVVM architectural pattern; composables observe state but never hold business logic.
 * Separation of Concerns: ViewModel bridges UI ↔ Services ↔ Calculators.
 */
class AppViewModel {

    // ─── Dependency injection (field injection style) ─────────────────────────
    private val excelService   = ExcelService()
    private val sheetsService  = GoogleSheetsService(excelService)
    private val gradeCalc      = GradeCalculator()          // inherits Calculator
    private val statsCalc      = StatisticsCalculator()     // sibling subclass

    // ─── Coroutine scope ──────────────────────────────────────────────────────
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // ─── Observable state ─────────────────────────────────────────────────────
    var screen         by mutableStateOf<AppScreen>(AppScreen.Splash)
        private set

    var errorMessage   by mutableStateOf<String?>(null)
        private set

    var processedRecords  by mutableStateOf<List<StudentRecord>>(emptyList())
        private set

    var gradeSummary      by mutableStateOf<GradeSummary?>(null)
        private set

    var processingLabel   by mutableStateOf("Processing…")
        private set

    var downloadSuccess   by mutableStateOf(false)
        private set

    // Extra stats from StatisticsCalculator
    var statsMedian       by mutableStateOf(0.0); private set
    var statsStdDev       by mutableStateOf(0.0); private set
    var statsP25          by mutableStateOf(0.0); private set
    var statsP75          by mutableStateOf(0.0); private set

    // ─── Navigation ───────────────────────────────────────────────────────────
    fun onSplashDone()  { screen = AppScreen.Home }
    fun goHome()        { screen = AppScreen.Home; errorMessage = null; downloadSuccess = false }
    fun dismissError()  { errorMessage = null }

    // ─── Process Excel file ───────────────────────────────────────────────────
    fun processExcel(file: File) {
        processingLabel = "Reading: ${file.name}"
        screen = AppScreen.Processing
        errorMessage = null
        downloadSuccess = false
        scope.launch {
            delay(400)
            when (val r = excelService.parseExcelFile(file)) {
                is DataResult.Failure -> setError(r.message)
                is DataResult.Success -> runGrading(r.data)
            }
        }
    }

    // ─── Process Google Sheets URL ────────────────────────────────────────────
    fun processSheets(url: String) {
        processingLabel = "Fetching from Google Sheets…"
        screen = AppScreen.Processing
        errorMessage = null
        downloadSuccess = false
        scope.launch {
            delay(300)
            when (val r = sheetsService.fetchAndParse(url)) {
                is DataResult.Failure -> setError(r.message)
                is DataResult.Success -> runGrading(r.data)
            }
        }
    }

    // ─── Download ─────────────────────────────────────────────────────────────
    fun downloadResults() {
        if (processedRecords.isEmpty()) return
        scope.launch {
            try {
                var outFile: File? = null
                withContext(Dispatchers.IO) {
                    val chooser = javax.swing.JFileChooser().apply {
                        dialogTitle = "Save Grade Results"
                        fileFilter  = javax.swing.filechooser.FileNameExtensionFilter("Excel (*.xlsx)", "xlsx")
                        selectedFile = File("ICTU_Grades_${System.currentTimeMillis()}.xlsx")
                    }
                    if (chooser.showSaveDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                        var f = chooser.selectedFile
                        if (!f.name.endsWith(".xlsx")) f = File(f.absolutePath + ".xlsx")
                        outFile = f
                    }
                }
                outFile?.let {
                    excelService.writeGradeResults(processedRecords, it)
                    downloadSuccess = true
                }
            } catch (e: Exception) {
                errorMessage = "Save failed: ${e.message}"
            }
        }
    }

    fun resetDownloadSuccess() { downloadSuccess = false }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private fun runGrading(raw: List<StudentRecord>) {
        val graded  = gradeCalc.assignGrades(raw)
        val summary = gradeCalc.summarise(graded)
        val scores  = graded.map { it.totalScore }

        processedRecords = graded
        gradeSummary     = summary
        statsMedian      = statsCalc.median(scores)
        statsStdDev      = statsCalc.standardDeviation(scores)
        statsP25         = statsCalc.percentile(scores, 25.0)
        statsP75         = statsCalc.percentile(scores, 75.0)
        screen           = AppScreen.Results
    }

    private fun setError(msg: String) {
        errorMessage = msg
        screen       = AppScreen.Home
    }

    fun dispose() { scope.cancel() }

    /** Exposed for UI legend/table display. */
    fun gradeBoundaries() = gradeCalc.getBoundaries()
}
