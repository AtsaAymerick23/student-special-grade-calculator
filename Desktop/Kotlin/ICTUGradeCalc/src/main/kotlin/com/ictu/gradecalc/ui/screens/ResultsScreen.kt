package com.ictu.gradecalc.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.ictu.gradecalc.model.GradeSummary
import com.ictu.gradecalc.model.StudentRecord
import com.ictu.gradecalc.ui.components.*
import com.ictu.gradecalc.ui.theme.IC
import com.ictu.gradecalc.ui.theme.gradeColor

/** Sort options for the results table. */
private enum class SortBy { NAME, TOTAL, GRADE }

/**
 * Results screen: grade table, summary stats, distribution chart, download.
 * Purely presentational.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    records         : List<StudentRecord>,
    summary         : GradeSummary,
    median          : Double,
    stdDev          : Double,
    p25             : Double,
    p75             : Double,
    onDownload      : () -> Unit,
    onStartOver     : () -> Unit,
    downloadSuccess : Boolean
) {
    var search      by remember { mutableStateOf("") }
    var sortBy      by remember { mutableStateOf(SortBy.NAME) }
    var sortAsc     by remember { mutableStateOf(true) }
    var gradeFilter by remember { mutableStateOf<String?>(null) }

    val display = remember(records, search, sortBy, sortAsc, gradeFilter) {
        records
            .filter { r ->
                (search.isBlank() || r.studentName.contains(search, ignoreCase = true)) &&
                        (gradeFilter == null || r.grade == gradeFilter)
            }
            .sortedWith(Comparator { a, b ->
                val cmp = when (sortBy) {
                    SortBy.NAME  -> a.studentName.compareTo(b.studentName, true)
                    SortBy.TOTAL -> a.totalScore.compareTo(b.totalScore)
                    SortBy.GRADE -> a.grade.compareTo(b.grade)
                }
                if (sortAsc) cmp else -cmp
            })
    }

    Scaffold(
        topBar = {
            ICTopBar(
                title    = "Grade Results",
                subtitle = "${records.size} students processed",
                actions  = {
                    if (downloadSuccess) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = IC.Success,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = onStartOver) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Start over",
                            tint = IC.Gold
                        )
                    }
                }
            )
        },
        containerColor = IC.Cream
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step indicator
            ICCard(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(16.dp)) {
                    StepIndicator(3, listOf("Input", "Process", "Download"))
                }
            }

            AnimatedVisibility(downloadSuccess) {
                SuccessBanner("✓ File downloaded successfully!")
            }

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Students",   "${summary.totalStudents}", Icons.Default.People,
                    IC.Navy, Modifier.weight(1f))
                StatCard("Average",    "%.1f".format(summary.averageScore), Icons.Default.Analytics,
                    IC.Gold, Modifier.weight(1f))
                StatCard("Pass Rate",  "%.1f%%".format(summary.passRate), Icons.Default.TrendingUp,
                    IC.Success, Modifier.weight(1f))
                StatCard("Median",     "%.1f".format(median), Icons.Default.BarChart,
                    IC.Orange, Modifier.weight(1f))
                StatCard("Std Dev",    "%.2f".format(stdDev), Icons.Default.ShowChart,
                    IC.SubText, Modifier.weight(1f))
                StatCard("Failed",     "${summary.failCount}", Icons.Default.Cancel,
                    IC.ErrorRed, Modifier.weight(1f))
            }

            // Main content
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Grade table ─────────────────────────────────────────────────
                ICCard(Modifier.weight(.68f).fillMaxHeight()) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize()
                    ) {

                        // Search + filter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text("Search by name…", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = IC.SubText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IC.Gold,
                                    unfocusedBorderColor = IC.Gold.copy(.4f)
                                ),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            )
                            GradeFilter(gradeFilter) {
                                gradeFilter = if (gradeFilter == it) null else it
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Table header
                        TableHeader(sortBy, sortAsc) { opt ->
                            if (sortBy == opt) sortAsc = !sortAsc
                            else { sortBy = opt; sortAsc = true }
                        }

                        HorizontalDivider(color = IC.Gold.copy(.3f))

                        // Table body
                        LazyColumn(Modifier.weight(1f)) {
                            itemsIndexed(display) { i, r ->
                                StudentRow(r, i)
                                if (i < display.lastIndex)
                                    HorizontalDivider(color = IC.GoldDim, thickness = .5.dp)
                            }
                        }

                        HorizontalDivider(color = IC.Gold.copy(.3f))
                        Spacer(Modifier.height(4.dp))
                        Text("Showing ${display.size} of ${records.size} records",
                            color = IC.SubText, fontSize = 11.sp)
                    }
                }

                // ── Sidebar ─────────────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .weight(.32f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Download card
                    ICCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = IC.Gold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Export Results", fontWeight = FontWeight.Bold,
                                    color = IC.Navy)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Download a colour-coded Excel workbook with all grades and a summary sheet.",
                                color = IC.SubText, fontSize = 12.sp, lineHeight = 18.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            GoldBtn(
                                text = "Download Excel",
                                onClick = onDownload,
                                icon = Icons.Default.Download,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            SecondaryBtn(
                                text = "Process Another",
                                onClick = onStartOver,
                                icon = Icons.Default.Refresh,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Distribution chart
                    DistributionCard(summary)

                    // Percentile card
                    ICCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Leaderboard,
                                    contentDescription = null,
                                    tint = IC.Gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Score Distribution", fontWeight = FontWeight.Bold,
                                    color = IC.Navy, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            listOf(
                                "25th Percentile" to "%.1f".format(p25),
                                "Median (50th)"   to "%.1f".format(median),
                                "75th Percentile" to "%.1f".format(p75),
                                "Std Deviation"   to "%.2f".format(stdDev),
                                "Highest"         to "%.1f".format(summary.highestScore),
                                "Lowest"          to "%.1f".format(summary.lowestScore)
                            ).forEach { (label, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, color = IC.SubText, fontSize = 12.sp)
                                    Text(value, color = IC.Navy, fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun TableHeader(sortBy: SortBy, asc: Boolean, onSort: (SortBy) -> Unit) =
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IC.Navy)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("#", color = Color.White.copy(.6f), fontSize = 11.sp,
            modifier = Modifier.width(28.dp))
        SortHdr("Student Name", SortBy.NAME, sortBy, asc, onSort, Modifier.weight(1f))
        SortHdr("CA",   null,        sortBy, asc, onSort, Modifier.width(48.dp))
        SortHdr("Test", null,        sortBy, asc, onSort, Modifier.width(48.dp))
        SortHdr("Total",SortBy.TOTAL,sortBy, asc, onSort, Modifier.width(58.dp))
        SortHdr("Grade",SortBy.GRADE,sortBy, asc, onSort, Modifier.width(58.dp))
    }

@Composable
private fun SortHdr(label: String, opt: SortBy?,
                    current: SortBy, asc: Boolean, onSort: (SortBy) -> Unit,
                    modifier: Modifier = Modifier) =
    Row(
        modifier = modifier.then(
            if (opt != null) Modifier.clickable { onSort(opt) } else Modifier
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        if (opt != null && current == opt) {
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = if (asc) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = IC.Gold,
                modifier = Modifier.size(12.dp)
            )
        }
    }

@Composable
private fun StudentRow(r: StudentRecord, idx: Int) =
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (idx % 2 == 0) IC.White else IC.Surface.copy(.5f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("${idx+1}", color = IC.SubText, fontSize = 11.sp,
            modifier = Modifier.width(28.dp))
        Text(r.studentName, color = IC.Navy, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text("%.1f".format(r.caScore), color = IC.SubText, fontSize = 12.sp,
            textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
        Text("%.1f".format(r.testScore), color = IC.SubText, fontSize = 12.sp,
            textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
        Text("%.1f".format(r.totalScore), color = IC.Navy, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
        Box(Modifier.width(58.dp), contentAlignment = Alignment.Center) {
            GradeBadge(r.grade)
        }
    }

@Composable
private fun GradeFilter(selected: String?, onSelect: (String) -> Unit) {
    val grades = listOf("A", "B+", "B", "C+", "C", "D+", "D", "F")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        grades.forEach { g ->
            val sel = selected == g
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (sel) gradeColor(g) else IC.Surface)
                    .border(1.dp,
                        if (sel) gradeColor(g) else IC.GoldDim, CircleShape)
                    .clickable { onSelect(g) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(g, color = if (sel) Color.White else IC.SubText,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DistributionCard(summary: GradeSummary) =
    ICCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = IC.Gold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Distribution", fontWeight = FontWeight.Bold,
                    color = IC.Navy, fontSize = 14.sp)
            }
            Spacer(Modifier.height(10.dp))

            val order = listOf("A","B+","B","C+","C","D+","D","F")
            order.forEach { g ->
                val cnt = summary.distribution[g] ?: 0
                val pct = if (summary.totalStudents > 0)
                    cnt.toFloat() / summary.totalStudents else 0f
                Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GradeBadge(g)
                        Text("$cnt (${(pct*100).toInt()}%)",
                            color = IC.SubText, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(IC.Surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pct)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(gradeColor(g))
                        )
                    }
                }
            }
        }
    }