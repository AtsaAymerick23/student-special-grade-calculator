package com.ictu.gradecalc.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.ictu.gradecalc.ui.components.ICCard
import com.ictu.gradecalc.ui.theme.IC
import kotlinx.coroutines.delay

/**
 * Full-screen processing indicator shown while data is being
 * parsed and grades are assigned.
 */
@Composable
fun ProcessingScreen(sourceLabel: String) {

    val steps = listOf(
        "Reading input data",
        "Validating records",
        "Computing totals",
        "Assigning grades",
        "Generating output"
    )
    var currentStep by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        steps.indices.forEach { i ->
            delay(420L)
            currentStep = i
        }
    }

    // Spinner rotation
    val inf = rememberInfiniteTransition(label = "spin")
    val rotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "rot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IC.Cream),
        contentAlignment = Alignment.Center
    ) {
        ICCard(Modifier.width(440.dp)) {
            Column(
                modifier = Modifier.padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Animated spinner + icon
                Box(
                    modifier = Modifier.size(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(90.dp)
                            .rotate(rotation),
                        color = IC.Gold,
                        strokeWidth = 4.dp,
                        trackColor = IC.Gold.copy(.12f)
                    )
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(IC.NavySoft, IC.Navy))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = IC.Gold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    text = "Processing Grades",
                    color = IC.Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = sourceLabel,
                    color = IC.SubText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )

                Spacer(Modifier.height(26.dp))

                // Step list
                steps.forEachIndexed { i, step ->
                    val done   = i < currentStep
                    val active = i == currentStep
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                done   -> Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = IC.Success,
                                    modifier = Modifier.size(20.dp)
                                )
                                active -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = IC.Gold,
                                    strokeWidth = 2.dp
                                )
                                else   -> Icon(
                                    imageVector = Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = IC.GoldDim,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = step,
                            color = when {
                                done -> IC.Success
                                active -> IC.Navy
                                else -> IC.SubText
                            },
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Progress bar
                val pct = (currentStep + 1).toFloat() / steps.size
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = IC.Gold,
                    trackColor = IC.Gold.copy(.15f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${(pct * 100).toInt()}% complete",
                    color = IC.SubText,
                    fontSize = 11.sp
                )
            }
        }
    }
}