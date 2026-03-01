package com.ictu.gradecalculator.util

import android.content.Context
import com.ictu.gradecalculator.model.StudentRecord
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ExcelManager {

    private val REQUIRED_COLUMNS = listOf(
        "student name", "ca score", "test score", "total score"
    )

    /**
     * Parse an Excel file (.xlsx or .xls) into a list of StudentRecord.
     * Throws IllegalArgumentException if columns are missing.
     */
    fun parseExcelFile(inputStream: InputStream, isXlsx: Boolean): List<StudentRecord> {
        val workbook: Workbook = if (isXlsx) {
            XSSFWorkbook(inputStream)
        } else {
            HSSFWorkbook(inputStream)
        }

        val sheet = workbook.getSheetAt(0)
        val records = mutableListOf<StudentRecord>()

        // Find header row
        val headerRow = sheet.getRow(0)
            ?: throw IllegalArgumentException("Excel file is empty")

        // Map column names to indices (case-insensitive)
        val columnMap = mutableMapOf<String, Int>()
        for (i in 0 until headerRow.lastCellNum) {
            val cell = headerRow.getCell(i)
            if (cell != null) {
                columnMap[cell.stringCellValue.trim().lowercase()] = i
            }
        }

        // Validate required columns
        for (col in REQUIRED_COLUMNS) {
            if (!columnMap.containsKey(col)) {
                throw IllegalArgumentException(
                    "Missing column: '${col.replaceFirstChar { it.uppercase() }}'. " +
                    "Required: Student Name, CA Score, Test Score, Total Score"
                )
            }
        }

        val nameIdx = columnMap["student name"]!!
        val caIdx = columnMap["ca score"]!!
        val testIdx = columnMap["test score"]!!
        val totalIdx = columnMap["total score"]!!

        val evaluator = workbook.creationHelper.createFormulaEvaluator()

        // Parse data rows
        for (rowNum in 1..sheet.lastRowNum) {
            val row = sheet.getRow(rowNum) ?: continue

            val name = getCellStringValue(row.getCell(nameIdx))
            if (name.isBlank()) continue

            val ca = getCellNumericValue(row.getCell(caIdx), evaluator)
            val test = getCellNumericValue(row.getCell(testIdx), evaluator)
            val total = getCellNumericValue(row.getCell(totalIdx), evaluator)

            records.add(StudentRecord(
                studentName = name.trim(),
                caScore = ca,
                testScore = test,
                totalScore = total
            ))
        }

        workbook.close()
        return records
    }

    /**
     * Writes calculated results to a new Excel file and returns the output File.
     */
    fun writeResultsToExcel(
        context: Context,
        records: List<StudentRecord>,
        fileName: String = "ICTU_Grade_Results.xlsx"
    ): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Grade Results")

        // Styles
        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.DARK_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            val font = workbook.createFont().apply {
                color = IndexedColors.WHITE.index
                bold = true
                fontHeightInPoints = 12
            }
            setFont(font)
            alignment = HorizontalAlignment.CENTER
            borderBottom = BorderStyle.THIN
        }

        val gradeStyle = workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
            val font = workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 11
            }
            setFont(font)
        }

        val numericStyle = workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
        }

        val altRowStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.LIGHT_YELLOW.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
        }

        // Header row
        val headers = listOf("Student Name", "CA Score", "Test Score", "Total Score", "Grade")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { i, header ->
            headerRow.createCell(i).apply {
                setCellValue(header)
                cellStyle = headerStyle
            }
        }

        // Column widths
        sheet.setColumnWidth(0, 7000) // Student Name
        sheet.setColumnWidth(1, 3500) // CA Score
        sheet.setColumnWidth(2, 3500) // Test Score
        sheet.setColumnWidth(3, 3500) // Total Score
        sheet.setColumnWidth(4, 2500) // Grade

        // Data rows
        records.forEachIndexed { index, record ->
            val row = sheet.createRow(index + 1)

            row.createCell(0).setCellValue(record.studentName)
            row.createCell(1).apply {
                setCellValue(record.caScore)
                cellStyle = numericStyle
            }
            row.createCell(2).apply {
                setCellValue(record.testScore)
                cellStyle = numericStyle
            }
            row.createCell(3).apply {
                setCellValue(record.totalScore)
                cellStyle = numericStyle
            }
            row.createCell(4).apply {
                setCellValue(record.grade)
                cellStyle = gradeStyle
            }
        }

        // Summary row
        val summaryRow = sheet.createRow(records.size + 2)
        summaryRow.createCell(0).setCellValue("Summary")
        summaryRow.createCell(1).setCellValue("Total Students: ${records.size}")
        val avg = if (records.isNotEmpty()) records.sumOf { it.totalScore } / records.size else 0.0
        summaryRow.createCell(2).setCellValue("Average: %.2f".format(avg))

        // Write to file in app's cache
        val outputDir = context.getExternalFilesDir("Downloads")
            ?: context.cacheDir
        if (!outputDir.exists()) outputDir.mkdirs()
        val outputFile = File(outputDir, fileName)

        FileOutputStream(outputFile).use { fos ->
            workbook.write(fos)
        }
        workbook.close()

        return outputFile
    }

    private fun getCellStringValue(cell: Cell?): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> {
                val d = cell.numericCellValue
                if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.BLANK -> ""
            else -> ""
        }
    }

    private fun getCellNumericValue(cell: Cell?, evaluator: FormulaEvaluator? = null): Double {
        if (cell == null) return 0.0
        return when (cell.cellType) {
            CellType.NUMERIC -> cell.numericCellValue
            CellType.STRING -> cell.stringCellValue.trim().toDoubleOrNull() ?: 0.0
            CellType.FORMULA -> {
                try {
                    evaluator?.evaluate(cell)?.numberValue ?: 0.0
                } catch (e: Exception) {
                    0.0
                }
            }
            else -> 0.0
        }
    }
}
