package com.ictu.gradecalc.service

import com.ictu.gradecalc.model.DataResult
import com.ictu.gradecalc.model.StudentRecord
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Fetches data from publicly shared Google Sheets by converting the
 * browser URL into a CSV export URL and downloading it via OkHttp.
 *
 * OOP: Service layer — encapsulates all HTTP and URL-transform concerns.
 */
class GoogleSheetsService(private val excelService: ExcelService) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    // ─── URL Validation & Transformation ──────────────────────────────────────

    fun isValidUrl(url: String): Boolean =
        url.contains("docs.google.com/spreadsheets") && extractSheetId(url) != null

    private fun extractSheetId(url: String): String? {
        val m = Pattern.compile("/spreadsheets/d/([a-zA-Z0-9_-]+)").matcher(url)
        return if (m.find()) m.group(1) else null
    }

    private fun extractGid(url: String): String? {
        val m = Pattern.compile("[#&?]gid=([0-9]+)").matcher(url)
        return if (m.find()) m.group(1) else null
    }

    fun buildCsvUrl(sheetsUrl: String): String? {
        val id  = extractSheetId(sheetsUrl) ?: return null
        val gid = extractGid(sheetsUrl)
        return "https://docs.google.com/spreadsheets/d/$id/export?format=csv" +
               (if (gid != null) "&gid=$gid" else "")
    }

    // ─── Fetch & Parse ─────────────────────────────────────────────────────────

    fun fetchAndParse(url: String): DataResult<List<StudentRecord>> {
        if (!isValidUrl(url))
            return DataResult.Failure(
                "Invalid Google Sheets URL.\n\n" +
                "Ensure the link comes from docs.google.com/spreadsheets\n" +
                "and the sheet is shared as \"Anyone with link can view\"."
            )

        val csvUrl = buildCsvUrl(url)
            ?: return DataResult.Failure("Could not extract Sheet ID from URL.")

        return runCatching {
            val req  = Request.Builder()
                .url(csvUrl)
                .header("User-Agent", "ICTU-Grade-Calculator/1.0")
                .build()
            val resp = client.newCall(req).execute()

            when {
                !resp.isSuccessful -> when (resp.code) {
                    403, 401 -> DataResult.Failure(
                        "Access denied (HTTP ${resp.code}).\n" +
                        "Set sheet access to: Share → Anyone with link → Viewer"
                    )
                    404 -> DataResult.Failure("Sheet not found (HTTP 404). Check the URL.")
                    else -> DataResult.Failure("Server returned HTTP ${resp.code}.")
                }
                else -> {
                    val csv = resp.body?.string()
                        ?: return@runCatching DataResult.Failure("Empty response from server.")
                    resp.close()
                    excelService.parseCsv(csv)
                }
            }
        }.getOrElse { e ->
            when (e) {
                is java.net.UnknownHostException  -> DataResult.Failure("No internet connection. Check your network.")
                is java.net.SocketTimeoutException -> DataResult.Failure("Connection timed out. Check your connection.")
                else -> DataResult.Failure("Network error: ${e.message}", e)
            }
        }
    }
}
