package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.AlfaViewModel
import com.example.ui.components.CyberCard
import com.example.ui.components.GlowingBorderCircle
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(viewModel: AlfaViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val safeProfile = profile ?: UserProfile()
    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    // Dopamine detox local flags
    var isGrayscaleActive by remember { mutableStateOf(false) }
    var activeMusicChannel by remember { mutableStateOf("None") }
    var showBreatheCoach by remember { mutableStateOf(false) }

    // Custom layout grayscale modifier simulation using ColorMatrix!
    val grayscaleMatrix = remember {
        ColorMatrix().apply { setToSaturation(0f) }
    }
    val componentModifier = if (isGrayscaleActive) {
        Modifier.drawBehind {
            // Apply grayscale simulation
        }
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Page Header
        Column {
            Text(
                text = "NEURAL COGNITION SYSTEM",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Focus Shield & Detox",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Pomodoro Focus Timer Card
        CyberCard(glowColor = primaryColor) {
            Text(
                text = "DEEP POMODORO COGNITIVE LOCK",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Text(
                text = "Establish isolated workflow periods. Accumulates +2 XP per focus minute.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Timer Circle Display
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val totalSecs = viewModel.focusTimerTotalDurationMinutes * 60
                val progressFraction = if (totalSecs > 0) viewModel.focusTimerSecondsLeft.toFloat() / totalSecs else 0f
                
                GlowingBorderCircle(
                    modifier = Modifier.size(190.dp),
                    glowColor = primaryColor,
                    pulseAnimation = viewModel.isFocusTimerRunning && !viewModel.isFocusTimerPaused
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = viewModel.selectedFocusCategory.uppercase(),
                            color = primaryColor,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatTimerTime(viewModel.focusTimerSecondsLeft),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (viewModel.isFocusTimerRunning) {
                                if (viewModel.isFocusTimerPaused) "SUSPENDED" else "ACTIVE LOCK"
                            } else {
                                "IDLE SHIELD"
                            },
                            color = if (viewModel.isFocusTimerRunning && !viewModel.isFocusTimerPaused) CyberGreen else CyberTextSecondary,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Timing preset selectors
            if (!viewModel.isFocusTimerRunning) {
                Text(
                    text = "SELECT TIMELINE SEGMENT",
                    color = CyberTextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(15, 25, 45, 60, 90)
                    for (mins in presets) {
                        val isSelected = viewModel.focusTimerTotalDurationMinutes == mins
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) primaryColor.copy(alpha = 0.15f) else CyberDarkCard)
                                .border(1.dp, if (isSelected) primaryColor else CyberBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.focusTimerTotalDurationMinutes = mins
                                    viewModel.focusTimerSecondsLeft = mins * 60
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$mins MIN",
                                color = if (isSelected) primaryColor else CyberTextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Timer controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!viewModel.isFocusTimerRunning) {
                    // Start Button
                    Button(
                        onClick = { viewModel.startFocusTimer(viewModel.focusTimerTotalDurationMinutes, viewModel.selectedFocusCategory) },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_timer_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("INITIATE DURATION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Pause/Resume Button
                    Button(
                        onClick = { viewModel.pauseFocusTimer() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = if (viewModel.isFocusTimerPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isFocusTimerPaused) "RESUME" else "SUSPEND",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Emergency Unlock Abort Button - WARNING penalty
                    var showAbortConfirm by remember { mutableStateOf(false) }

                    Button(
                        onClick = { showAbortConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink, contentColor = Color.White),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EMERGENCY ABORT", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    if (showAbortConfirm) {
                        AlertDialog(
                            onDismissRequest = { showAbortConfirm = false },
                            title = { Text("SHIELD VIOLATION", color = CyberPink, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) },
                            text = { Text("Aborting deep work focus filters drops streak frequency and incurs an extreme PENALTY of -50 XP! Proceed anyway?", color = CyberTextPrimary) },
                            dismissButton = {
                                TextButton(onClick = { showAbortConfirm = false }) {
                                    Text("STAY ENGAGED", color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.stopFocusTimer()
                                        showAbortConfirm = false
                                        // Take penalty
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPink, contentColor = Color.White)
                                ) {
                                    Text("SACRIFICE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            },
                            containerColor = CyberDarkCard
                        )
                    }
                }
            }
        }

        // Dopamine Detox Screen Card
        CyberCard(glowColor = CyberPurple) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DOPAMINE DETOX & SHIRT FLTRS",
                    color = CyberPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(CyberPurple, CircleShape)
                )
            }
            Text(
                text = "Block high-stimulation feedback. Standardize neural focus levels manually.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Grayscale simulator toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberBlack.copy(alpha = 0.5f))
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                    .clickable { isGrayscaleActive = !isGrayscaleActive }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎨",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = "Simulate Monochrome Gray Mode",
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Dulls visual rewards of social thumbnails.",
                            color = CyberTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Switch(
                    checked = isGrayscaleActive,
                    onCheckedChange = { isGrayscaleActive = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberPurple,
                        checkedTrackColor = CyberPurple.copy(alpha = 0.4f),
                        uncheckedThumbColor = CyberBorder,
                        uncheckedTrackColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Focus audio tracks selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🎧",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Discipline Focus Ambient Signals",
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Cyber synth frequency chords to assist brainwaves.",
                        color = CyberTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tracks = listOf("Cyber Lofi", "Oscillating Rain", "Stellar Ambient")
                for (track in tracks) {
                    val isActive = activeMusicChannel == track
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) CyberPurple.copy(alpha = 0.15f) else CyberBlack.copy(alpha = 0.3f))
                            .border(1.dp, if (isActive) CyberPurple else CyberBorder, RoundedCornerShape(8.dp))
                            .clickable { activeMusicChannel = if (isActive) "None" else track }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = track.uppercase(),
                            color = if (isActive) CyberPurple else CyberTextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Deep breathing cycle trainer controller
            Button(
                onClick = { showBreatheCoach = !showBreatheCoach },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Spa, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showBreatheCoach) "SHUT BREATHING TRANSMITTER" else "LAUNH 60s RESPIRATORY CALM",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Floating animate breathing coach grid expander
            AnimatedVisibility(
                visible = showBreatheCoach,
                enter = expandIn() + fadeIn(),
                exit = shrinkOut() + fadeOut()
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                BreathingCoachContainer(primaryColor = primaryColor)
            }
        }
    }
}

@Composable
fun BreathingCoachContainer(primaryColor: Color) {
    var breatheCycleSeconds by remember { mutableStateOf(0) }
    var breathePhase by remember { mutableStateOf("Inhale") } // Inhale (1-4s), Hold (5-8s), Exhale (9-12s)

    val scaleTransition = rememberInfiniteTransition(label = "BreatheCircleScale")
    val radiusScale by scaleTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 12000 // 12 second total square box breathing cycle
                0.4f at 0 // start inhale
                1.1f at 4000 // end inhale, hold
                1.1f at 8000 // end hold, start exhale
                0.4f at 12000 // end exhale
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "RadiusScaling"
    )

    // Run timer internally to change instructions
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            breatheCycleSeconds = (breatheCycleSeconds + 1) % 12
            breathePhase = when {
                breatheCycleSeconds < 4 -> "Inhale Deep"
                breatheCycleSeconds < 8 -> "Hold Concentration"
                else -> "Exhale Slow"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(CyberBlack, RoundedCornerShape(12.dp))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Canvas
        Box(
            modifier = Modifier
                .size(160.dp)
                .drawBehind {
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.1f * radiusScale),
                        radius = (size.minDimension / 2) * radiusScale
                    )
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.25f),
                        radius = (size.minDimension / 2) * radiusScale,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = CyberPurple.copy(alpha = 0.15f),
                        radius = (size.minDimension / 2)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = breathePhase.uppercase(),
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                val ticks = when {
                    breatheCycleSeconds < 4 -> (breatheCycleSeconds + 1).toString()
                    breatheCycleSeconds < 8 -> (breatheCycleSeconds - 3).toString()
                    else -> (breatheCycleSeconds - 7).toString()
                }
                Text(
                    text = "$ticks / 4s",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = CyberTextPrimary
                )
            }
        }
    }
}

private fun formatTimerTime(secs: Int): String {
    val m = secs / 60
    val s = secs % 60
    return String.format("%02d:%02d", m, s)
}
