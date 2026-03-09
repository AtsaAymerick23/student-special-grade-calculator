package com.ictu.gradecalc.model

// ─── Screen State Machine ──────────────────────────────────────────────────────

/**
 * Sealed interface representing every possible UI screen.
 * Using sealed interface enforces exhaustive when-expressions.
 */
sealed interface AppScreen {
    object Splash    : AppScreen
    object Home      : AppScreen
    object Processing: AppScreen
    object Results   : AppScreen
}

// ─── Input Methods ─────────────────────────────────────────────────────────────

enum class InputMethod { EXCEL_FILE, GOOGLE_SHEETS_URL }

// ─── Core Domain Models ────────────────────────────────────────────────────────

/**
 * Immutable value object representing a student's raw score record.
 * Uses [factory method pattern] via companion object to enforce
 * the "compute totalScore if absent" business rule.
 */
data class StudentRecord(
    val studentName : String,
    val caScore     : Double,
    val testScore   : Double,
    val totalScore  : Double,   // always populated (computed if missing)
    val grade       : String = ""
) {
    companion object {
        /**
         * Factory — computes totalScore = caScore + testScore
         * when the raw input value is null / 0.
         */
        fun create(
            studentName    : String,
            caScore        : Double,
            testScore      : Double,
            rawTotalScore  : Double?
        ): StudentRecord {
            val total = when {
                rawTotalScore != null && rawTotalScore > 0.0 -> rawTotalScore
                else -> caScore + testScore
            }
            return StudentRecord(studentName, caScore, testScore, total)
        }
    }
}

// ─── Grade Boundary ────────────────────────────────────────────────────────────

/**
 * Represents one row in the ICTU grading scale table.
 */
data class GradeBoundary(
    val letter   : String,
    val minScore : Double,
    val maxScore : Double
)

// ─── Result Types (Result / Error monad) ──────────────────────────────────────

/**
 * Algebraic data type for parse/fetch operations.
 * Eliminates null-return anti-patterns.
 */
sealed class DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>()
    data class Failure(val message: String, val cause: Throwable? = null) : DataResult<Nothing>()
}

// ─── Summary Statistics ────────────────────────────────────────────────────────

data class GradeSummary(
    val totalStudents : Int,
    val distribution  : Map<String, Int>,
    val averageScore  : Double,
    val highestScore  : Double,
    val lowestScore   : Double,
    val passCount     : Int,
    val failCount     : Int
) {
    val passRate: Double
        get() = if (totalStudents > 0) passCount * 100.0 / totalStudents else 0.0
}
