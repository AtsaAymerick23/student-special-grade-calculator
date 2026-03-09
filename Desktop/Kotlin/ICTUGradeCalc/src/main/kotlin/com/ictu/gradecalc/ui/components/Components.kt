package com.ictu.gradecalc.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.ictu.gradecalc.ui.theme.IC
import com.ictu.gradecalc.ui.theme.gradeColor

// ─── Card ──────────────────────────────────────────────────────────────────────

/** Standard ICTU card: white bg, gold border, 16dp rounded corners. */
@Composable
fun ICCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) = Card(
    modifier  = modifier
        .shadow(elevation, RoundedCornerShape(16.dp))
        .border(1.5.dp, IC.Gold.copy(.5f), RoundedCornerShape(16.dp)),
    shape     = RoundedCornerShape(16.dp),
    colors    = CardDefaults.cardColors(containerColor = IC.White),
    elevation = CardDefaults.cardElevation(0.dp),
    content   = { Column(content = content) }
)

// ─── Buttons ───────────────────────────────────────────────────────────────────

@Composable
fun PrimaryBtn(text: String, onClick: () -> Unit,
               modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) =
    Button(
        onClick = onClick, modifier = modifier.height(50.dp), enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = IC.Navy, contentColor = IC.White,
            disabledContainerColor = IC.Navy.copy(.35f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

@Composable
fun SecondaryBtn(text: String, onClick: () -> Unit,
                 modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) =
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(50.dp), enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, IC.Orange),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = IC.Orange),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

@Composable
fun GoldBtn(text: String, onClick: () -> Unit,
            modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) =
    Button(
        onClick = onClick, modifier = modifier.height(50.dp), enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = IC.Gold, contentColor = IC.Navy),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

// ─── Grade Badge ───────────────────────────────────────────────────────────────

/** Rounded-pill grade badge per spec: 8px padding, bold text. */
@Composable
fun GradeBadge(grade: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val fs  = if (large) 15.sp else 12.sp
    val pad = if (large) PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    else       PaddingValues(horizontal = 10.dp, vertical = 5.dp)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(gradeColor(grade))
            .padding(pad),
        contentAlignment = Alignment.Center
    ) {
        Text(grade, color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = fs, letterSpacing = .5.sp)
    }
}

// ─── Section Header ────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, subtitle: String? = null,
                  icon: ImageVector? = null, modifier: Modifier = Modifier) =
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = IC.Gold, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineMedium,
                color = IC.Navy, fontWeight = FontWeight.Bold)
        }
        if (subtitle != null) {
            Spacer(Modifier.height(3.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = IC.SubText)
        }
    }

// ─── Stat Card ─────────────────────────────────────────────────────────────────

@Composable
fun StatCard(label: String, value: String, icon: ImageVector,
             tint: Color = IC.Gold, modifier: Modifier = Modifier) =
    ICCard(modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(tint.copy(.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium,
                color = IC.Navy, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodyMedium,
                color = IC.SubText, textAlign = TextAlign.Center)
        }
    }

// ─── Text Field ────────────────────────────────────────────────────────────────

@Composable
fun ICTextField(
    value: String, onValueChange: (String) -> Unit, label: String,
    placeholder: String = "", leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    isError: Boolean = false, errorMsg: String? = null,
    modifier: Modifier = Modifier, singleLine: Boolean = true
) = Column(modifier) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = IC.SubText) },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = IC.Navy) } },
        trailingIcon = trailingContent,
        isError = isError, singleLine = singleLine,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IC.Gold, unfocusedBorderColor = IC.Gold.copy(.4f),
            errorBorderColor = IC.ErrorRed, focusedLabelColor = IC.Navy,
            unfocusedLabelColor = IC.SubText, cursorColor = IC.Navy
        ),
        modifier = Modifier.fillMaxWidth()
    )
    AnimatedVisibility(visible = isError && errorMsg != null) {
        Text(errorMsg ?: "", color = IC.ErrorRed,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp, top = 3.dp))
    }
}

// ─── Step Indicator ────────────────────────────────────────────────────────────

@Composable
fun StepIndicator(current: Int, steps: List<String>, modifier: Modifier = Modifier) =
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, label ->
            val num     = idx + 1
            val active  = num == current
            val done    = num < current

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (done) IC.Success else if (active) IC.Navy else IC.Surface)
                    .border(1.5.dp, if (active) IC.Gold else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                else Text("$num", color = if (active) Color.White else IC.SubText,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(4.dp))
            Text(label, fontSize = 11.sp,
                color = if (active) IC.Navy else IC.SubText,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)

            if (idx < steps.size - 1) {
                Spacer(Modifier.width(4.dp))
                Box(Modifier.width(36.dp).height(1.5.dp)
                    .background(if (done) IC.Success else IC.GoldDim))
                Spacer(Modifier.width(4.dp))
            }
        }
    }

// ─── Drop Zone ─────────────────────────────────────────────────────────────────

@Composable
fun DropZone(onClick: () -> Unit, fileName: String? = null,
             modifier: Modifier = Modifier) =
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(115.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (fileName != null) IC.Success.copy(.07f) else IC.Surface)
            .border(2.dp,
                if (fileName != null) IC.Success.copy(.5f) else IC.Gold.copy(.5f),
                RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (fileName != null) Icons.Default.CheckCircle else Icons.Default.UploadFile,
                contentDescription = null,
                tint = if (fileName != null) IC.Success else IC.Gold,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            if (fileName != null) {
                Text(fileName, color = IC.Success, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Click to change file", color = IC.SubText, fontSize = 11.sp)
            } else {
                Text("Click to browse Excel file", color = IC.Navy,
                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(".xlsx or .xls supported", color = IC.SubText, fontSize = 11.sp)
            }
        }
    }

// ─── Banners ───────────────────────────────────────────────────────────────────

@Composable
fun ErrorBanner(msg: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) =
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = IC.ErrorRed.copy(.1f)),
        border = BorderStroke(1.dp, IC.ErrorRed.copy(.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ErrorOutline, null, tint = IC.ErrorRed, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(msg, color = IC.ErrorRed, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = IC.ErrorRed,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onDismiss() }
            )
        }
    }

@Composable
fun SuccessBanner(msg: String, modifier: Modifier = Modifier) =
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = IC.Success.copy(.1f)),
        border = BorderStroke(1.dp, IC.Success.copy(.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = IC.Success, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(msg, color = IC.Success, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }

// ─── Top Bar ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ICTopBar(title: String, subtitle: String? = null,
             navIcon: (@Composable () -> Unit)? = null,
             actions: (@Composable RowScope.() -> Unit)? = null) =
    TopAppBar(
        title = {
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (subtitle != null)
                    Text(subtitle, color = Color.White.copy(.7f), fontSize = 11.sp)
            }
        },
        navigationIcon = navIcon ?: {},
        actions = actions ?: {},
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = IC.Navy,
            titleContentColor = Color.White,
            actionIconContentColor = IC.Gold
        )
    )

// ─── Loading Spinner ───────────────────────────────────────────────────────────

@Composable
fun ICSpinner(msg: String = "Processing…", modifier: Modifier = Modifier) =
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = IC.Gold, strokeWidth = 4.dp, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Text(msg, color = IC.Navy, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }

// ─── Grade Legend Card ─────────────────────────────────────────────────────────

@Composable
fun GradeLegendCard(
    boundaries: List<com.ictu.gradecalc.model.GradeBoundary>,
    modifier: Modifier = Modifier
) = ICCard(modifier) {
    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Grade, null, tint = IC.Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Grading Scale", fontWeight = FontWeight.Bold, color = IC.Navy, fontSize = 14.sp)
        }
        Spacer(Modifier.height(10.dp))
        boundaries.forEach { b ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GradeBadge(b.letter)
                Text("%.0f – %.2f".format(b.minScore, b.maxScore),
                    color = IC.SubText, fontSize = 12.sp)
            }
        }
    }
}

// ─── Input Method Tab ──────────────────────────────────────────────────────────

@Composable
fun MethodTab(label: String, sub: String, icon: ImageVector,
              selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) =
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) IC.Navy else IC.Surface)
            .border(1.5.dp, if (selected) IC.Gold else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null,
                tint = if (selected) IC.Gold else IC.SubText,
                modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = if (selected) Color.White else IC.Navy,
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(sub, color = (if (selected) Color.White else IC.SubText).copy(.7f), fontSize = 11.sp)
        }
    }

// ─── Divider with label ────────────────────────────────────────────────────────

@Composable
fun OrDivider(modifier: Modifier = Modifier) =
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(Modifier.weight(1f), color = IC.GoldDim)
        Text("OR", Modifier.padding(horizontal = 12.dp),
            color = IC.SubText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        HorizontalDivider(Modifier.weight(1f), color = IC.GoldDim)
    }