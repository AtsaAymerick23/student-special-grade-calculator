package com.ictu.gradecalc.calculator

import com.ictu.gradecalc.model.GradeBoundary
import com.ictu.gradecalc.model.GradeSummary
import com.ictu.gradecalc.model.StudentRecord

// ═══════════════════════════════════════════════════════════════════════════════
//  BASE CLASS — abstract Calculator
//  Provides generic numeric operations; subclasses specialise for grading.
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Abstract base class encapsulating fundamental calculation operations.
 *
 * OOP principles demonstrated:
 *  • Abstraction  — abstract methods force subclasses to provide domain logic
 *  • Encapsulation— protected helpers hide implementation details
 *  • Template Method pattern — [processAll] calls abstract [processSingle]
 */
abstract class Calculator {

    // ── Template Method ────────────────────────────────────────────────────────
    /**
     * Processes a list of items using [processSingle].
     * Subclasses define HOW a single item is processed.
     */
    fun <T> processAll(items: List<T>, transform: (T) -> T): List<T> =
        items.map { transform(it) }

    // ── Shared numeric utilities ───────────────────────────────────────────────
    protected fun average(values: List<Double>): Double =
        if (values.isEmpty()) 0.0 else values.sum() / values.size

    protected fun clamp(value: Double, min: Double, max: Double): Double =
        maxOf(min, minOf(max, value))

    protected fun roundTo2(value: Double): Double =
        Math.round(value * 100.0) / 100.0

    // ── Abstract contract ──────────────────────────────────────────────────────
    abstract fun validate(value: Double): Boolean
    abstract fun describe(): String
}

// ═══════════════════════════════════════════════════════════════════════════════
//  SUBCLASS — GradeCalculator  (inherits Calculator)
//  Specialises Calculator with ICTU-specific grade-boundary logic.
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Concrete grade-calculation engine.
 *
 * OOP principles demonstrated:
 *  • Inheritance  — extends [Calculator]
 *  • Polymorphism — overrides abstract methods
 *  • Encapsulation— grade boundaries stored as private, read-only list
 *  • Open/Closed  — boundaries injected; no source change needed to alter scale
 *
 * @param gradeBoundaries ordered list of [GradeBoundary] from highest to lowest
 */
class GradeCalculator(
    private val gradeBoundaries: List<GradeBoundary> = DEFAULT_BOUNDARIES
) : Calculator() {

    // ── Companion: default ICTU scale ─────────────────────────────────────────
    companion object {
        val DEFAULT_BOUNDARIES: List<GradeBoundary> = listOf(
            GradeBoundary("A",   80.0, 100.0 ),
            GradeBoundary("B+",  70.0,  79.99),
            GradeBoundary("B",   60.0,  69.99),
            GradeBoundary("C+",  55.0,  59.99),
            GradeBoundary("C",   50.0,  54.99),
            GradeBoundary("D+",  45.0,  49.99),
            GradeBoundary("D",   40.0,  44.99),
            GradeBoundary("F",    0.0,  39.99)
        )
    }

    // ── Override abstract methods ──────────────────────────────────────────────
    override fun validate(value: Double): Boolean = value in 0.0..100.0

    override fun describe(): String =
        "ICTU Grade Calculator — ${gradeBoundaries.size} grade boundaries loaded"

    // ── Core public API ────────────────────────────────────────────────────────

    /**
     * Maps a numeric score to a letter grade.
     * Falls through to "F" if no boundary matches.
     */
    fun calculateGrade(totalScore: Double): String =
        gradeBoundaries.firstOrNull { totalScore >= it.minScore && totalScore <= it.maxScore }
            ?.letter ?: "F"

    /**
     * Assigns grades to every record in [records].
     * Leverages the parent's template [processAll] method.
     */
    fun assignGrades(records: List<StudentRecord>): List<StudentRecord> =
        processAll(records) { record ->
            record.copy(grade = calculateGrade(record.totalScore))
        }

    /**
     * Generates aggregate statistics for a graded batch.
     */
    fun summarise(records: List<StudentRecord>): GradeSummary {
        if (records.isEmpty()) return GradeSummary(0, emptyMap(), 0.0, 0.0, 0.0, 0, 0)

        val scores   = records.map { it.totalScore }
        val passCount = records.count { it.grade != "F" }

        return GradeSummary(
            totalStudents = records.size,
            distribution  = records.groupBy { it.grade }.mapValues { it.value.size },
            averageScore  = roundTo2(average(scores)),
            highestScore  = scores.max(),
            lowestScore   = scores.min(),
            passCount     = passCount,
            failCount     = records.size - passCount
        )
    }

    /** Exposes boundaries for UI display (read-only view). */
    fun getBoundaries(): List<GradeBoundary> = gradeBoundaries.toList()

    /**
     * Validates a field value and returns a human-readable error or null.
     */
    fun validateScore(value: Double, fieldName: String): String? = when {
        value < 0   -> "$fieldName cannot be negative"
        value > 100 -> "$fieldName cannot exceed 100"
        else        -> null
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  SUBCLASS — StatisticsCalculator  (also inherits Calculator)
//  Additional OOP demonstration: sibling subclass for statistical operations.
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Extends [Calculator] with statistical helper methods.
 * Demonstrates that Calculator is a reusable base beyond grading.
 */
class StatisticsCalculator : Calculator() {

    override fun validate(value: Double): Boolean = value.isFinite()

    override fun describe(): String = "Statistics Calculator — mean, median, std-dev"

    fun mean(values: List<Double>): Double   = average(values)

    fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid    = sorted.size / 2
        return if (sorted.size % 2 == 0)
            roundTo2((sorted[mid - 1] + sorted[mid]) / 2.0)
        else
            sorted[mid]
    }

    fun standardDeviation(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val m   = average(values)
        val variance = values.sumOf { (it - m) * (it - m) } / values.size
        return roundTo2(Math.sqrt(variance))
    }

    fun percentile(values: List<Double>, p: Double): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val idx    = clamp((p / 100.0) * (sorted.size - 1), 0.0, (sorted.size - 1).toDouble())
        val lo     = sorted[idx.toInt()]
        val hi     = sorted[minOf(idx.toInt() + 1, sorted.size - 1)]
        return roundTo2(lo + (hi - lo) * (idx - idx.toInt()))
    }
}
