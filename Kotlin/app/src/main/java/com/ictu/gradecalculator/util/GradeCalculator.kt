package com.ictu.gradecalculator.util

import com.ictu.gradecalculator.model.GradeThreshold
import com.ictu.gradecalculator.model.StudentRecord

object GradeCalculator {

    /**
     * Assigns grade to a student based on their totalScore and the provided thresholds.
     * Thresholds are evaluated from highest minScore to lowest.
     */
    fun assignGrade(totalScore: Double, thresholds: List<GradeThreshold>): String {
        val sorted = thresholds.sortedByDescending { it.minScore }
        for (threshold in sorted) {
            if (totalScore >= threshold.minScore) {
                return threshold.grade
            }
        }
        return "F"
    }

    /**
     * Processes a list of student records, assigning grades to each.
     */
    fun processRecords(
        records: List<StudentRecord>,
        thresholds: List<GradeThreshold>
    ): List<StudentRecord> {
        return records.map { record ->
            record.copy(grade = assignGrade(record.totalScore, thresholds))
        }
    }

    fun calculateAverage(records: List<StudentRecord>): Double {
        if (records.isEmpty()) return 0.0
        return records.sumOf { it.totalScore } / records.size
    }

    fun calculatePassRate(records: List<StudentRecord>, thresholds: List<GradeThreshold>): Double {
        if (records.isEmpty()) return 0.0
        // Find minimum passing score — grade "F" is the fail grade; anything above is passing
        val failThreshold = thresholds.find { it.grade == "F" }?.minScore ?: 0.0
        val passingMinScore = thresholds
            .filter { it.grade != "F" }
            .minOfOrNull { it.minScore } ?: 50.0
        val passing = records.count { it.totalScore >= passingMinScore }
        return (passing.toDouble() / records.size) * 100.0
    }
}
