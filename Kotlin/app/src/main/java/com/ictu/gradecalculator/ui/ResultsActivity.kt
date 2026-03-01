package com.ictu.gradecalculator.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.ictu.gradecalculator.R
import com.ictu.gradecalculator.model.StudentRecord
import com.ictu.gradecalculator.ui.adapter.ResultsAdapter
import com.ictu.gradecalculator.util.ExcelManager
import com.ictu.gradecalculator.util.GradeCalculator
import com.ictu.gradecalculator.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class ResultsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RECORDS = "extra_records"
    }

    private lateinit var rvResults: RecyclerView
    private lateinit var btnDownload: MaterialButton
    private lateinit var btnNewCalculation: MaterialButton
    private lateinit var btnBack: ImageButton
    private lateinit var tvStatStudents: TextView
    private lateinit var tvStatAvg: TextView
    private lateinit var tvStatPassRate: TextView

    private var records: List<StudentRecord> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        rvResults = findViewById(R.id.rv_results)
        btnDownload = findViewById(R.id.btn_download)
        btnNewCalculation = findViewById(R.id.btn_new_calculation)
        btnBack = findViewById(R.id.btn_back)
        tvStatStudents = findViewById(R.id.tv_stat_students)
        tvStatAvg = findViewById(R.id.tv_stat_avg)
        tvStatPassRate = findViewById(R.id.tv_stat_pass_rate)

        @Suppress("UNCHECKED_CAST")
        records = (intent.getSerializableExtra(EXTRA_RECORDS) as? ArrayList<StudentRecord>)
            ?: emptyList()

        setupRecyclerView()
        updateStats()
        setupListeners()
    }

    private fun setupRecyclerView() {
        val adapter = ResultsAdapter(records)
        rvResults.layoutManager = LinearLayoutManager(this)
        rvResults.adapter = adapter
    }

    private fun updateStats() {
        val thresholds = PreferencesManager.loadThresholds(this)
        tvStatStudents.text = records.size.toString()
        tvStatAvg.text = "%.1f".format(GradeCalculator.calculateAverage(records))
        tvStatPassRate.text = "%.0f%%".format(GradeCalculator.calculatePassRate(records, thresholds))
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        btnNewCalculation.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        btnDownload.setOnClickListener {
            downloadResults()
        }
    }

    private fun downloadResults() {
        btnDownload.isEnabled = false
        btnDownload.text = "⏳ Generating file..."

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    .format(Date())
                val fileName = "ICTU_Grades_$timestamp.xlsx"

                val file = withContext(Dispatchers.IO) {
                    ExcelManager.writeResultsToExcel(
                        this@ResultsActivity,
                        records,
                        fileName
                    )
                }

                // Share/open the file
                val uri = FileProvider.getUriForFile(
                    this@ResultsActivity,
                    "${packageName}.fileprovider",
                    file
                )

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "ICTU Grade Results - $timestamp")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(Intent.createChooser(shareIntent, "Save Grade Results"))

                Toast.makeText(
                    this@ResultsActivity,
                    "✅ File ready: $fileName",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@ResultsActivity,
                    "❌ Export failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                btnDownload.isEnabled = true
                btnDownload.text = "⬇ Download Results (Excel)"
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}
