package com.ictu.gradecalc.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.ictu.gradecalc.ui.theme.IC
import kotlinx.coroutines.delay

/**
 * Animated splash screen displayed on app launch.
 * Shows the ICTU logo, app name, and a loading bar then calls [onComplete].
 */
@Composable
fun SplashScreen(onComplete: () -> Unit) {

    // ── Entrance animations ────────────────────────────────────────────────────
    val logoScale  = remember { Animatable(0.4f) }
    val logoAlpha  = remember { Animatable(0f) }
    val textAlpha  = remember { Animatable(0f) }
    val barAlpha   = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(500))
        logoScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        delay(100)
        textAlpha.animateTo(1f, tween(400))
        delay(100)
        barAlpha.animateTo(1f, tween(300))
        delay(1900)
        onComplete()
    }

    // ── Pulse on the gold ring ─────────────────────────────────────────────────
    val inf = rememberInfiniteTransition("pulse")
    val pulse by inf.animateFloat(1f, 1.1f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse")

    // ── Background ─────────────────────────────────────────────────────────────
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(IC.Navy, Color(0xFF152C5E), IC.Navy))
        ),
        Alignment.Center
    ) {
        // Decorative concentric rings
        Box(Modifier.size(360.dp).clip(CircleShape).background(IC.Gold.copy(.04f)).align(Alignment.Center))
        Box(Modifier.size(270.dp).clip(CircleShape).background(IC.Gold.copy(.06f)).align(Alignment.Center))

        Column(horizontalAlignment = Alignment.CenterHorizontally,
               modifier = Modifier.padding(32.dp)) {

            // ── Logo ───────────────────────────────────────────────────────────
            Box(
                Modifier.scale(logoScale.value * pulse).alpha(logoAlpha.value)
                    .size(140.dp).clip(CircleShape)
                    .background(IC.Gold.copy(.15f)),
                Alignment.Center
            ) {
                Box(
                    Modifier.size(120.dp).clip(CircleShape).background(IC.Gold.copy(.25f)),
                    Alignment.Center
                ) {
                    Box(
                        Modifier.size(100.dp).clip(CircleShape)
                            .background(Brush.radialGradient(
                                listOf(Color(0xFF1A3566), IC.Navy))),
                        Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ICTU", color = IC.Gold, fontWeight = FontWeight.ExtraBold,
                                 fontSize = 22.sp, letterSpacing = 2.sp)
                            Text("GC", color = IC.White.copy(.8f), fontWeight = FontWeight.Bold,
                                 fontSize = 12.sp, letterSpacing = 3.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── App name ───────────────────────────────────────────────────────
            Column(Modifier.alpha(textAlpha.value),
                   horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ICTU", color = IC.Gold, fontWeight = FontWeight.ExtraBold,
                     fontSize = 34.sp, letterSpacing = 5.sp)
                Text("Grade Calculator", color = IC.White, fontWeight = FontWeight.Light,
                     fontSize = 20.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Institute of Computing & Technology University\nStudent Grade Management System",
                    color = IC.White.copy(.5f), fontSize = 12.sp,
                    textAlign = TextAlign.Center, lineHeight = 18.sp
                )
            }

            Spacer(Modifier.height(44.dp))

            // ── Loading bar ────────────────────────────────────────────────────
            Column(Modifier.alpha(barAlpha.value),
                   horizontalAlignment = Alignment.CenterHorizontally) {
                SplashBar()
                Spacer(Modifier.height(10.dp))
                Text("Initialising…", color = IC.White.copy(.4f),
                     fontSize = 11.sp, letterSpacing = 1.sp)
            }
        }

        // Version badge
        Text("v1.0.0", color = IC.White.copy(.2f), fontSize = 10.sp,
             modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                .alpha(barAlpha.value))
    }
}

@Composable
private fun SplashBar() {
    val inf = rememberInfiniteTransition("bar")
    val p by inf.animateFloat(0f, 1f,
        infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        "barProgress")

    Box(
        Modifier.width(180.dp).height(3.dp).clip(CircleShape)
            .background(IC.White.copy(.12f))
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(p).clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(IC.Gold, IC.Orange)))
        )
    }
}
