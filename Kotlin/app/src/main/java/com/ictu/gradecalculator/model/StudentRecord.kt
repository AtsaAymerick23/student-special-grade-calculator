package com.ictu.gradecalculator.model

import java.io.Serializable

data class StudentRecord(
    val studentName: String,
    val caScore: Double,
    val testScore: Double,
    val totalScore: Double,
    var grade: String = ""
) : Serializable
