package com.ictu.gradecalculator.model

import java.io.Serializable

data class GradeThreshold(
    val grade: String,
    val label: String,
    var minScore: Double
) : Serializable {
    companion object {
        fun defaults(): List<GradeThreshold> = listOf(
            GradeThreshold("A+", "Distinction", 90.0),
            GradeThreshold("A",  "Excellent",   80.0),
            GradeThreshold("B+", "Very Good",   75.0),
            GradeThreshold("B",  "Good",        70.0),
            GradeThreshold("C+", "Credit",      65.0),
            GradeThreshold("C",  "Pass",        60.0),
            GradeThreshold("D+", "Near Pass",   55.0),
            GradeThreshold("D",  "Bare Pass",   50.0),
            GradeThreshold("F",  "Fail",         0.0)
        )
    }
}
