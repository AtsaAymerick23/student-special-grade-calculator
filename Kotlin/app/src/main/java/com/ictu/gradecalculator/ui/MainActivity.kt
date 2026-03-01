package com.ictu.gradecalculator.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ictu.gradecalculator.R
import com.ictu.gradecalculator.model.StudentRecord
import com.ictu.gradecalculator.viewmodel.MainViewModel
import com.ictu.gradecalculator.viewmodel.ProcessingState

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var tabInputMethod: TabLayout
    private lateinit var cardUpload: MaterialCardView
    private lateinit var cardSheets: MaterialCardView
    private lateinit var uploadDropZone: LinearLayout
    private lateinit var fileInfoContainer: LinearLayout
    private lateinit var tvFileName: TextView
    private lateinit var tvFileSize: TextView
    private lateinit var btnClearFile: ImageButton
    private lateinit var tilSheetsUrl: TextInputLayout
    private lateinit var etSheetsUrl: TextInputEditText
    private lateinit var btnLoadSheet: MaterialButton
    private lateinit var sheetsStatusContainer: LinearLayout
    private lateinit var tvSheetsStatusIcon: TextView
    private lateinit var tvSheetsStatusText: TextView
    private lateinit var btnCalculate: MaterialButton
    private lateinit var btnConfigure: MaterialButton
    private lateinit var btnSettings: ImageButton
    private lateinit var cardError: MaterialCardView
    private lateinit var tvErrorMessage: TextView
    private lateinit var loadingOverlay: View

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { handleFileSelected(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initViews()
        setupListeners()
        observeViewModel()
    }

    private fun initViews() {
        tabInputMethod = findViewById(R.id.tab_input_method)
        cardUpload = findViewById(R.id.card_upload)
        cardSheets = findViewById(R.id.card_sheets)
        uploadDropZone = findViewById(R.id.upload_drop_zone)
        fileInfoContainer = findViewById(R.id.file_info_container)
        tvFileName = findViewById(R.id.tv_file_name)
        tvFileSize = findViewById(R.id.tv_file_size)
        btnClearFile = findViewById(R.id.btn_clear_file)
        tilSheetsUrl = findViewById(R.id.til_sheets_url)
        etSheetsUrl = findViewById(R.id.et_sheets_url)
        btnLoadSheet = findViewById(R.id.btn_load_sheet)
        sheetsStatusContainer = findViewById(R.id.sheets_status_container)
        tvSheetsStatusIcon = findViewById(R.id.tv_sheets_status_icon)
        tvSheetsStatusText = findViewById(R.id.tv_sheets_status_text)
        btnCalculate = findViewById(R.id.btn_calculate)
        btnConfigure = findViewById(R.id.btn_configure)
        btnSettings = findViewById(R.id.btn_settings)
        cardError = findViewById(R.id.card_error)
        tvErrorMessage = findViewById(R.id.tv_error_message)
        loadingOverlay = findViewById(R.id.loading_overlay)
    }

    private fun setupListeners() {
        tabInputMethod.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> { cardUpload.visibility = View.VISIBLE; cardSheets.visibility = View.GONE }
                    1 -> { cardUpload.visibility = View.GONE; cardSheets.visibility = View.VISIBLE }
                }
                hideError()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        uploadDropZone.setOnClickListener {
            filePickerLauncher.launch(
                arrayOf(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-excel",
                    "*/*"
                )
            )
        }

        btnClearFile.setOnClickListener {
            viewModel.clearSelectedFile()
            fileInfoContainer.visibility = View.GONE
            uploadDropZone.visibility = View.VISIBLE
            hideError()
        }

        btnLoadSheet.setOnClickListener {
            val url = etSheetsUrl.text?.toString()?.trim() ?: ""
            when {
                url.isEmpty() -> showError("Please enter a Google Sheets URL")
                !url.contains("docs.google.com/spreadsheets/d/") ->
                    showError("Please enter a valid Google Sheets URL")
                else -> {
                    sheetsStatusContainer.visibility = View.VISIBLE
                    tvSheetsStatusIcon.text = "✅"
                    tvSheetsStatusText.text = "URL validated — ready to calculate"
                    tvSheetsStatusText.setTextColor(getColor(R.color.success_green))
                    hideError()
                }
            }
        }

        btnCalculate.setOnClickListener {
            hideError()
            if (tabInputMethod.selectedTabPosition == 0) {
                if (!viewModel.hasSelectedFile()) {
                    showError("Please upload an Excel file first")
                    return@setOnClickListener
                }
                viewModel.processExcelFile(this)
            } else {
                val url = etSheetsUrl.text?.toString()?.trim() ?: ""
                if (url.isEmpty()) {
                    showError("Please enter a Google Sheets URL")
                    return@setOnClickListener
                }
                viewModel.processGoogleSheets(this, url)
            }
        }

        btnConfigure.setOnClickListener {
            startActivity(Intent(this, GradeConfigActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, GradeConfigActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.processingState.observe(this) { state ->
            when (state) {
                is ProcessingState.Idle -> loadingOverlay.visibility = View.GONE
                is ProcessingState.Loading -> loadingOverlay.visibility = View.VISIBLE
                is ProcessingState.Success -> {
                    loadingOverlay.visibility = View.GONE
                    navigateToResults(state.records)
                    viewModel.resetState()
                }
                is ProcessingState.Error -> {
                    loadingOverlay.visibility = View.GONE
                    showError(state.message)
                }
            }
        }
    }

    private fun handleFileSelected(uri: Uri) {
        var name = "Selected File"
        var size = 0L
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
            }
        }

        if (!name.endsWith(".xlsx", true) && !name.endsWith(".xls", true)) {
            showError("Please select an Excel file (.xlsx or .xls)")
            return
        }

        viewModel.setSelectedFile(uri, name, size)
        tvFileName.text = name
        tvFileSize.text = "%.1f KB · Ready to process".format(size / 1024.0)
        fileInfoContainer.visibility = View.VISIBLE
        hideError()
    }

    private fun showError(message: String) {
        cardError.visibility = View.VISIBLE
        tvErrorMessage.text = message
    }

    private fun hideError() {
        cardError.visibility = View.GONE
    }

    private fun navigateToResults(records: List<StudentRecord>) {
        val intent = Intent(this, ResultsActivity::class.java)
        intent.putExtra(ResultsActivity.EXTRA_RECORDS, ArrayList(records))
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}
