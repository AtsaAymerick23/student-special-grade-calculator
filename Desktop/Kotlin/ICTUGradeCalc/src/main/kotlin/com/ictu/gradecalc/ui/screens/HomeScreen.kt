package com.ictu.gradecalc.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ictu.gradecalc.model.GradeBoundary
import com.ictu.gradecalc.model.InputMethod
import com.ictu.gradecalc.ui.components.*
import com.ictu.gradecalc.ui.theme.IC
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

/**
 * Home screen: choose input method, provide data, trigger processing.
 * Purely presentational — delegates actions via lambdas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProcessExcel  : (File) -> Unit,
    onProcessSheets : (String) -> Unit,
    errorMsg        : String?,
    onDismissError  : () -> Unit,
    boundaries      : List<GradeBoundary>
) {
    var method       by remember { mutableStateOf(InputMethod.EXCEL_FILE) }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var sheetsUrl    by remember { mutableStateOf("") }
    var urlErr       by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            ICTopBar(
                title    = "ICTU Grade Calculator",
                subtitle = "Student Grade Management System"
            )
        },
        containerColor = IC.Cream
    ) { pad ->
        Row(
            Modifier.fillMaxSize().padding(pad).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Left column (main actions) ─────────────────────────────────────
            Column(
                Modifier.weight(.65f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Step indicator
                ICCard(Modifier.fillMaxWidth()) {
                    Box(Modifier.padding(16.dp)) {
                        StepIndicator(1, listOf("Input", "Process", "Download"))
                    }
                }

                // Error banner
                AnimatedVisibility(errorMsg != null,
                    enter = fadeIn() + slideInVertically(),
                    exit  = fadeOut() + slideOutVertically()) {
                    ErrorBanner(errorMsg ?: "", onDismissError)
                }

                // Method selector
                ICCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        SectionHeader("Select Input Method",
                            "Choose how to provide student data",
                            Icons.Default.Input)
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MethodTab("Excel File", ".xlsx / .xls", Icons.Default.TableChart,
                                method == InputMethod.EXCEL_FILE,
                                { method = InputMethod.EXCEL_FILE }, Modifier.weight(1f))
                            MethodTab("Google Sheets", "Paste URL", Icons.Default.Link,
                                method == InputMethod.GOOGLE_SHEETS_URL,
                                { method = InputMethod.GOOGLE_SHEETS_URL }, Modifier.weight(1f))
                        }
                    }
                }

                // Input panel (animated swap)
                AnimatedContent(method,
                    transitionSpec = {
                        val dir = if (targetState == InputMethod.EXCEL_FILE) -1 else 1
                        slideInHorizontally { it * dir } + fadeIn() togetherWith
                        slideOutHorizontally { -it * dir } + fadeOut()
                    }, label = "inputSwap"
                ) { m ->
                    when (m) {
                        InputMethod.EXCEL_FILE ->
                            ExcelPanel(selectedFile, { selectedFile = it })
                        InputMethod.GOOGLE_SHEETS_URL ->
                            SheetsPanel(sheetsUrl, {
                                sheetsUrl = it; urlErr = null
                            }, urlErr)
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Process button
                PrimaryBtn(
                    text = "Calculate Grades",
                    onClick = {
                        when (method) {
                            InputMethod.EXCEL_FILE ->
                                selectedFile?.let { onProcessExcel(it) }
                            InputMethod.GOOGLE_SHEETS_URL -> {
                                when {
                                    sheetsUrl.isBlank() ->
                                        urlErr = "Please enter a Google Sheets URL"
                                    !sheetsUrl.contains("docs.google.com") ->
                                        urlErr = "URL must be a Google Sheets link"
                                    else -> onProcessSheets(sheetsUrl)
                                }
                            }
                        }
                    },
                    enabled = when (method) {
                        InputMethod.EXCEL_FILE -> selectedFile != null
                        InputMethod.GOOGLE_SHEETS_URL -> sheetsUrl.isNotBlank()
                    },
                    icon = Icons.Default.Calculate,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ── Right column (info sidebar) ────────────────────────────────────
            Column(
                Modifier.weight(.35f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GradeLegendCard(boundaries, Modifier.fillMaxWidth())
                FormatGuide(Modifier.fillMaxWidth())
            }
        }
    }
}

// ─── Sub-panels ────────────────────────────────────────────────────────────────

@Composable
private fun ExcelPanel(selectedFile: File?, onSelect: (File) -> Unit) =
    ICCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            SectionHeader("Upload Excel File",
                "Select your .xlsx or .xls spreadsheet",
                Icons.Default.UploadFile)
            Spacer(Modifier.height(14.dp))
            DropZone(
                onClick = {
                    val fc = JFileChooser().apply {
                        fileSelectionMode = JFileChooser.FILES_ONLY
                        fileFilter = FileNameExtensionFilter("Excel Files (*.xlsx, *.xls)", "xlsx", "xls")
                        dialogTitle = "Select Excel File"
                    }
                    if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION)
                        onSelect(fc.selectedFile)
                },
                fileName = selectedFile?.name
            )
            if (selectedFile != null) {
                Spacer(Modifier.height(8.dp))
                SuccessBanner("Ready: ${selectedFile.name} (${selectedFile.length() / 1024} KB)")
            }
        }
    }

@Composable
private fun SheetsPanel(url: String, onUrl: (String) -> Unit, urlErr: String?) =
    ICCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            SectionHeader("Google Sheets URL",
                "Paste the public shareable link",
                Icons.Default.Link)
            Spacer(Modifier.height(14.dp))
            ICTextField(
                value = url, onValueChange = onUrl,
                label = "Google Sheets URL",
                placeholder = "https://docs.google.com/spreadsheets/d/…",
                leadingIcon = Icons.Default.Link,
                isError = urlErr != null, errorMsg = urlErr,
                singleLine = false,
                trailingContent = if (url.isNotEmpty()) ({
                    IconButton({ onUrl("") }) {
                        Icon(Icons.Default.Clear, "Clear", tint = IC.SubText)
                    }
                }) else null
            )
            Spacer(Modifier.height(12.dp))
            // Share instructions
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(IC.GoldLight),
                border = BorderStroke(1.dp, IC.Gold.copy(.4f))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = IC.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("How to share your sheet", fontWeight = FontWeight.Bold,
                             fontSize = 12.sp, color = IC.Navy)
                    }
                    Spacer(Modifier.height(6.dp))
                    listOf(
                        "Open your Google Sheet",
                        "Click Share → Anyone with link",
                        "Set role to Viewer",
                        "Copy the link and paste above"
                    ).forEachIndexed { i, s ->
                        Row(Modifier.padding(vertical = 1.dp)) {
                            Text("${i+1}.", color = IC.Gold, fontWeight = FontWeight.Bold,
                                 fontSize = 11.sp, modifier = Modifier.width(16.dp))
                            Text(s, color = IC.Navy, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

@Composable
private fun FormatGuide(modifier: Modifier = Modifier) =
    ICCard(modifier) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GridOn, null, tint = IC.Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Required Column Order", fontWeight = FontWeight.Bold,
                     color = IC.Navy, fontSize = 14.sp)
            }
            Spacer(Modifier.height(10.dp))
            listOf("Student Name", "CA Score", "Test Score", "Total Score*")
                .forEach { col ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(IC.Surface)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.TableRows, null,
                             tint = IC.Navy.copy(.45f), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(col, fontSize = 12.sp, color = IC.Navy)
                    }
                }
            Spacer(Modifier.height(6.dp))
            Text(
                "* Total Score is optional — if absent it is\ncomputed as CA Score + Test Score.",
                fontSize = 10.sp, color = IC.SubText, lineHeight = 14.sp
            )
        }
    }
