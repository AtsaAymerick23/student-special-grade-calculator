package com.ictu.gradecalc.service

import com.ictu.gradecalc.model.DataResult
import com.ictu.gradecalc.model.StudentRecord
import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.*
import java.io.File
import java.io.FileOutputStream

/**
 * Service for Excel I/O using Apache POI.
 *
 * OOP: Single Responsibility — only handles Excel parsing and generation.
 * Encapsulation: all POI details are hidden behind clean public API.
 */
class ExcelService {

    // ─── Public API ────────────────────────────────────────────────────────────

    /**
     * Parses an Excel file and returns [DataResult] with student records.
     * Expected columns (in order): Student Name | CA Score | Test Score | Total Score
     */
    fun parseExcelFile(file: File): DataResult<List<StudentRecord>> = runCatching {
        val workbook = WorkbookFactory.create(file)
        val sheet    = workbook.getSheetAt(0)
            ?: return DataResult.Failure("The workbook contains no sheets.")

        val records  = mutableListOf<StudentRecord>()
        val errors   = mutableListOf<String>()
        val dataStart = findHeaderRow(sheet) + 1

        for (rowIdx in dataStart..sheet.lastRowNum) {
            val row = sheet.getRow(rowIdx) ?: continue
            if (isRowEmpty(row)) continue
            try {
                records += parseRow(row, rowIdx + 1)
            } catch (e: Exception) {
                errors += "Row ${rowIdx + 1}: ${e.message}"
            }
        }
        workbook.close()

        if (records.isEmpty())
            return DataResult.Failure("No valid student records found.\n${errors.take(5).joinToString("\n")}")

        DataResult.Success(records)
    }.getOrElse { e -> DataResult.Failure("Failed to read Excel file: ${e.message}", e) }

    /**
     * Parses CSV text (from Google Sheets export) into student records.
     */
    fun parseCsv(csv: String): DataResult<List<StudentRecord>> = runCatching {
        val lines   = csv.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return DataResult.Failure("Sheet appears empty.")

        val records = mutableListOf<StudentRecord>()
        val errors  = mutableListOf<String>()

        for (lineIdx in 1 until lines.size) {
            val parts = splitCsvLine(lines[lineIdx])
            if (parts.size < 3) { errors += "Row ${lineIdx + 1}: too few columns"; continue }
            try {
                val name      = parts[0].trim().removeSurrounding("\"")
                if (name.isBlank()) continue
                val ca        = parts[1].trim().removeSurrounding("\"").toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid CA score '${parts[1]}'")
                val test      = parts[2].trim().removeSurrounding("\"").toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid Test score '${parts[2]}'")
                val totalRaw  = parts.getOrNull(3)?.trim()?.removeSurrounding("\"")?.toDoubleOrNull()
                records += StudentRecord.create(name, ca, test, totalRaw)
            } catch (e: Exception) {
                errors += "Row ${lineIdx + 1}: ${e.message}"
            }
        }

        if (records.isEmpty())
            return DataResult.Failure("No valid records parsed.\n${errors.take(5).joinToString("\n")}")

        DataResult.Success(records)
    }.getOrElse { e -> DataResult.Failure("CSV parse error: ${e.message}", e) }

    /**
     * Writes graded records to an Excel file with ICTU colour scheme.
     */
    fun writeGradeResults(records: List<StudentRecord>, outputFile: File) {
        val wb    = XSSFWorkbook()
        val sheet = wb.createSheet("Grade Results")

        val headerStyle  = buildHeaderStyle(wb)
        val bodyEven     = buildBodyStyle(wb, even = true)
        val bodyOdd      = buildBodyStyle(wb, even = false)
        val gradeStyles  = buildGradeStyles(wb)

        // ── Header row ─────────────────────────────────────────────────────────
        val hRow = sheet.createRow(0)
        listOf("Student Name", "CA Score", "Test Score", "Total Score", "Grade")
            .forEachIndexed { i, title ->
                hRow.createCell(i).apply {
                    setCellValue(title)
                    cellStyle = headerStyle
                }
            }

        // ── Data rows ──────────────────────────────────────────────────────────
        records.forEachIndexed { idx, r ->
            val row   = sheet.createRow(idx + 1)
            val style = if (idx % 2 == 0) bodyEven else bodyOdd
            row.createCell(0).apply { setCellValue(r.studentName); cellStyle = style }
            row.createCell(1).apply { setCellValue(r.caScore);     cellStyle = style }
            row.createCell(2).apply { setCellValue(r.testScore);   cellStyle = style }
            row.createCell(3).apply { setCellValue(r.totalScore);  cellStyle = style }
            row.createCell(4).apply {
                setCellValue(r.grade)
                cellStyle = gradeStyles[r.grade] ?: style
            }
        }

        // ── Column widths & freeze ─────────────────────────────────────────────
        sheet.setColumnWidth(0, 9000)
        sheet.setColumnWidth(1, 3800)
        sheet.setColumnWidth(2, 3800)
        sheet.setColumnWidth(3, 4000)
        sheet.setColumnWidth(4, 2800)
        sheet.createFreezePane(0, 1)
        sheet.setAutoFilter(CellRangeAddress(0, 0, 0, 4))

        // ── Summary sheet ──────────────────────────────────────────────────────
        buildSummarySheet(wb, records)

        FileOutputStream(outputFile).use { wb.write(it) }
        wb.close()
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    private fun findHeaderRow(sheet: Sheet): Int {
        for (i in 0..minOf(5, sheet.lastRowNum)) {
            val row  = sheet.getRow(i) ?: continue
            val cell = row.getCell(0)  ?: continue
            val text = cellToString(cell).lowercase()
            if ("student" in text || "name" in text) return i
        }
        return 0   // assume row 0 is header
    }

    private fun parseRow(row: Row, displayRow: Int): StudentRecord {
        val name  = cellToString(row.getCell(0)).trim()
        if (name.isBlank()) throw IllegalArgumentException("Empty name")
        val ca    = cellToDouble(row.getCell(1), "CA Score")
        val test  = cellToDouble(row.getCell(2), "Test Score")
        val total = runCatching { cellToDouble(row.getCell(3), "Total Score") }.getOrNull()
        return StudentRecord.create(name, ca, test, total)
    }

    private fun isRowEmpty(row: Row): Boolean {
        for (i in row.firstCellNum until row.lastCellNum) {
            if (row.getCell(i)?.cellType != CellType.BLANK &&
                cellToString(row.getCell(i)).isNotBlank()) return false
        }
        return true
    }

    private fun cellToString(cell: Cell?): String = when (cell?.cellType) {
        CellType.STRING  -> cell.stringCellValue
        CellType.NUMERIC -> {
            val v = cell.numericCellValue
            if (v == kotlin.math.floor(v)) v.toLong().toString() else v.toString()
        }
        CellType.FORMULA -> runCatching { cell.stringCellValue }
            .getOrElse { runCatching { cell.numericCellValue.toString() }.getOrDefault("") }
        else -> ""
    }

    private fun cellToDouble(cell: Cell?, field: String): Double = when (cell?.cellType) {
        CellType.NUMERIC -> cell.numericCellValue
        CellType.STRING  -> cell.stringCellValue.trim().toDoubleOrNull()
            ?: throw IllegalArgumentException("Cannot parse '$field': '${cell.stringCellValue}'")
        CellType.FORMULA -> runCatching { cell.numericCellValue }
            .getOrElse { throw IllegalArgumentException("Formula error in $field") }
        CellType.BLANK, null -> 0.0
        else -> throw IllegalArgumentException("Unexpected cell type in $field")
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val cur    = StringBuilder()
        var inQ    = false
        for (c in line) when {
            c == '"'         -> inQ = !inQ
            c == ',' && !inQ -> { result += cur.toString(); cur.clear() }
            else             -> cur.append(c)
        }
        result += cur.toString()
        return result
    }

    // ─── Style builders ────────────────────────────────────────────────────────

    private fun xColor(r: Int, g: Int, b: Int) =
        XSSFColor(byteArrayOf(r.toByte(), g.toByte(), b.toByte()), null)

    private fun setBorders(style: XSSFCellStyle, r: Int, g: Int, b: Int) {
        val c = xColor(r, g, b)
        BorderStyle.THIN.let {
            style.borderBottom = it; style.borderTop = it
            style.borderLeft   = it; style.borderRight = it
            style.setBottomBorderColor(c); style.setTopBorderColor(c)
            style.setLeftBorderColor(c);  style.setRightBorderColor(c)
        }
    }

    private fun buildHeaderStyle(wb: XSSFWorkbook): XSSFCellStyle {
        val s = wb.createCellStyle()
        val f = wb.createFont() as XSSFFont
        f.bold = true
        f.fontHeightInPoints = 11
        f.setColor(xColor(255, 255, 255))
        s.setFont(f)
        s.setFillForegroundColor(xColor(0x0B, 0x1F, 0x4B))
        s.fillPattern = FillPatternType.SOLID_FOREGROUND
        s.alignment = HorizontalAlignment.CENTER
        s.verticalAlignment = VerticalAlignment.CENTER
        setBorders(s, 0xC9, 0xA2, 0x27)
        return s
    }

    private fun buildBodyStyle(wb: XSSFWorkbook, even: Boolean): XSSFCellStyle {
        val s = wb.createCellStyle()
        val f = wb.createFont()
        f.fontHeightInPoints = 10
        s.setFont(f)
        if (!even) {
            s.setFillForegroundColor(xColor(0xF5, 0xF1, 0xE6))
            s.fillPattern = FillPatternType.SOLID_FOREGROUND
        }
        s.alignment = HorizontalAlignment.CENTER
        s.verticalAlignment = VerticalAlignment.CENTER
        setBorders(s, 0xC9, 0xA2, 0x27)
        return s
    }

    private fun buildGradeStyles(wb: XSSFWorkbook): Map<String, XSSFCellStyle> {
        // Grade → background RGB  (per spec)
        val palette = mapOf(
            "A"  to Triple(0xC9, 0xA2, 0x27),   // Gold
            "B+" to Triple(0x0B, 0x1F, 0x4B),   // Navy
            "B"  to Triple(0x0B, 0x1F, 0x4B),   // Navy
            "C+" to Triple(0xE6, 0x7E, 0x22),   // Orange
            "C"  to Triple(0xE6, 0x7E, 0x22),   // Orange
            "D+" to Triple(0xA0, 0x78, 0x5A),   // Light Brown
            "D"  to Triple(0xA0, 0x78, 0x5A),   // Light Brown
            "F"  to Triple(0xD6, 0x45, 0x45)    // Red
        )
        return palette.mapValues { (_, rgb) ->
            val s = wb.createCellStyle()
            val f = wb.createFont() as XSSFFont
            f.bold = true
            f.setColor(xColor(255, 255, 255))
            s.setFont(f)
            s.setFillForegroundColor(xColor(rgb.first, rgb.second, rgb.third))
            s.fillPattern = FillPatternType.SOLID_FOREGROUND
            s.alignment = HorizontalAlignment.CENTER
            s.verticalAlignment = VerticalAlignment.CENTER
            setBorders(s, 0xC9, 0xA2, 0x27)
            s
        }
    }

    private fun buildSummarySheet(wb: XSSFWorkbook, records: List<StudentRecord>) {
        val sheet = wb.createSheet("Summary")
        val hdr   = buildHeaderStyle(wb)
        val body  = buildBodyStyle(wb, even = true)

        fun row(r: Int, vararg cells: Any) {
            val row = sheet.createRow(r)
            cells.forEachIndexed { i, v ->
                row.createCell(i).apply {
                    when (v) {
                        is String -> setCellValue(v)
                        is Double -> setCellValue(v)
                        is Int    -> setCellValue(v.toDouble())
                        else      -> setCellValue(v.toString())
                    }
                    cellStyle = if (i == 0 && r == 0) hdr else body
                }
            }
        }

        row(0, "Metric", "Value")
        row(1, "Total Students",  records.size)
        row(2, "Average Score",   records.map { it.totalScore }.average().let { if (it.isNaN()) 0.0 else it })
        row(3, "Highest Score",   records.maxOfOrNull { it.totalScore } ?: 0.0)
        row(4, "Lowest Score",    records.minOfOrNull { it.totalScore } ?: 0.0)
        row(5, "Pass (≥40)",      records.count { it.grade != "F" })
        row(6, "Fail (<40)",      records.count { it.grade == "F" })
        row(7, "", "")
        row(8, "Grade", "Count")
        val order = listOf("A", "B+", "B", "C+", "C", "D+", "D", "F")
        val dist  = records.groupBy { it.grade }.mapValues { it.value.size }
        order.forEachIndexed { i, g -> row(9 + i, g, dist[g] ?: 0) }

        sheet.setColumnWidth(0, 5000)
        sheet.setColumnWidth(1, 3500)
    }
}
