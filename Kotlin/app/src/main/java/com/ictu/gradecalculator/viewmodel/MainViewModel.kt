package com.ictu.gradecalculator.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ictu.gradecalculator.model.GradeThreshold
import com.ictu.gradecalculator.model.StudentRecord
import com.ictu.gradecalculator.util.ExcelManager
import com.ictu.gradecalculator.util.GradeCalculator
import com.ictu.gradecalculator.util.GoogleSheetsParser
import com.ictu.gradecalculator.util.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class ProcessingState {
    object Idle : ProcessingState()
    object Loading : ProcessingState()
    data class Success(val records: List<StudentRecord>) : ProcessingState()
    data class Error(val message: String) : ProcessingState()
}

class MainViewModel : ViewModel() {

    private val _processingState = MutableLiveData<ProcessingState>(ProcessingState.Idle)
    val processingState: LiveData<ProcessingState> = _processingState

    private var selectedFileUri: Uri? = null
    private var selectedFileName: String? = null
    private var selectedFileSize: Long = 0L

    fun setSelectedFile(uri: Uri, name: String, size: Long) {
        selectedFileUri = uri
        selectedFileName = name
        selectedFileSize = size
    }

    fun clearSelectedFile() {
        selectedFileUri = null
        selectedFileName = null
        selectedFileSize = 0L
    }

    fun getSelectedFileName() = selectedFileName
    fun getSelectedFileSize() = selectedFileSize
    fun hasSelectedFile() = selectedFileUri != null

    fun processExcelFile(context: Context) {
        val uri = selectedFileUri ?: return
        val fileName = selectedFileName ?: ""

        viewModelScope.launch {
            _processingState.value = ProcessingState.Loading

            try {
                val records = withContext(Dispatchers.IO) {
                    val isXlsx = fileName.endsWith(".xlsx", ignoreCase = true)
                    val inputStream = context.contentResolver.openInputStream(uri)
                        ?: throw Exception("Cannot open file")
                    ExcelManager.parseExcelFile(inputStream, isXlsx)
                }

                if (records.isEmpty()) {
                    _processingState.value = ProcessingState.Error("No student data found in the file.")
                    return@launch
                }

                val thresholds = PreferencesManager.loadThresholds(context)
                val graded = GradeCalculator.processRecords(records, thresholds)
                _processingState.value = ProcessingState.Success(graded)

            } catch (e: IllegalArgumentException) {
                _processingState.value = ProcessingState.Error(e.message ?: "Invalid file format")
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error(
                    "Error reading file: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    fun processGoogleSheets(context: Context, url: String) {
        if (!GoogleSheetsParser.isValidGoogleSheetsUrl(url)) {
            _processingState.value = ProcessingState.Error(
                "Please enter a valid Google Sheets URL (docs.google.com/spreadsheets/...)"
            )
            return
        }

        viewModelScope.launch {
            _processingState.value = ProcessingState.Loading

            try {
                val records = withContext(Dispatchers.IO) {
                    GoogleSheetsParser.fetchAndParse(url)
                }

                if (records.isEmpty()) {
                    _processingState.value = ProcessingState.Error("No student data found in the sheet.")
                    return@launch
                }

                val thresholds = PreferencesManager.loadThresholds(context)
                val graded = GradeCalculator.processRecords(records, thresholds)
                _processingState.value = ProcessingState.Success(graded)

            } catch (e: IllegalArgumentException) {
                _processingState.value = ProcessingState.Error(e.message ?: "Invalid sheet format")
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error(
                    "Error fetching sheet: ${e.message ?: "Check your internet connection and ensure the sheet is public"}"
                )
            }
        }
    }

    fun resetState() {
        _processingState.value = ProcessingState.Idle
    }
}
