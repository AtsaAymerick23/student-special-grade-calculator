package com.ictu.gradecalculator.util

import com.ictu.gradecalculator.model.StudentRecord
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

object GoogleSheetsParser {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val REQUIRED_HEADERS = listOf(
        "student name", "ca score", "test score", "total score"
    )

    /**
     * Converts a Google Sheets share URL to a CSV export URL.
     * Supports:
     * - https://docs.google.com/spreadsheets/d/{id}/edit#gid={gid}
     * - https://docs.google.com/spreadsheets/d/{id}/pub
     * - https://docs.google.com/spreadsheets/d/{id}
     */
    fun convertToCsvUrl(url: String): String {
        val pattern = Pattern.compile(
            "docs\\.google\\.com/spreadsheets/d/([a-zA-Z0-9_-]+)"
        )
        val matcher = pattern.matcher(url)
        if (!matcher.find()) {
            throw IllegalArgumentException("Invalid Google Sheets URL")
        }
        val sheetId = matcher.group(1)

        // Extract gid if present
        val gidPattern = Pattern.compile("[#&?]gid=([0-9]+)")
        val gidMatcher = gidPattern.matcher(url)
        val gid = if (gidMatcher.find()) gidMatcher.group(1) else "0"

        return "https://docs.google.com/spreadsheets/d/$sheetId/export?format=csv&gid=$gid"
    }

    /**
     * Fetches CSV data from a Google Sheets URL and parses it into StudentRecord list.
     */
    fun fetchAndParse(sheetsUrl: String): List<StudentRecord> {
        val csvUrl = convertToCsvUrl(sheetsUrl)

        val request = Request.Builder()
            .url(csvUrl)
            .addHeader("User-Agent", "Mozilla/5.0 ICTUGradeCalculator/1.0")
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw Exception("Failed to fetch Google Sheet (HTTP ${response.code}). Make sure the sheet is publicly accessible.")
        }

        val csvContent = response.body?.string()
            ?: throw Exception("Empty response from Google Sheets")

        return parseCsv(csvContent)
    }

    private fun parseCsv(csvContent: String): List<StudentRecord> {
        val lines = csvContent.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (lines.isEmpty()) throw IllegalArgumentException("CSV is empty")

        // Parse header
        val headers = parseCsvLine(lines[0]).map { it.trim().lowercase() }

        // Validate columns
        for (required in REQUIRED_HEADERS) {
            if (!headers.contains(required)) {
                val displayName = required.split(" ")
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                throw IllegalArgumentException(
                    "Missing column: '$displayName'. Required: Student Name, CA Score, Test Score, Total Score"
                )
            }
        }

        val nameIdx = headers.indexOf("student name")
        val caIdx = headers.indexOf("ca score")
        val testIdx = headers.indexOf("test score")
        val totalIdx = headers.indexOf("total score")

        val records = mutableListOf<StudentRecord>()

        for (i in 1 until lines.size) {
            val cells = parseCsvLine(lines[i])
            if (cells.size <= maxOf(nameIdx, caIdx, testIdx, totalIdx)) continue

            val name = cells.getOrElse(nameIdx) { "" }.trim()
            if (name.isBlank()) continue

            val ca = cells.getOrElse(caIdx) { "0" }.trim().toDoubleOrNull() ?: 0.0
            val test = cells.getOrElse(testIdx) { "0" }.trim().toDoubleOrNull() ?: 0.0
            val total = cells.getOrElse(totalIdx) { "0" }.trim().toDoubleOrNull() ?: 0.0

            records.add(StudentRecord(
                studentName = name,
                caScore = ca,
                testScore = test,
                totalScore = total
            ))
        }

        return records
    }

    /**
     * Parse a single CSV line respecting quoted fields.
     */
    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false

        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }

    fun isValidGoogleSheetsUrl(url: String): Boolean {
        return url.contains("docs.google.com/spreadsheets/d/")
    }
}
