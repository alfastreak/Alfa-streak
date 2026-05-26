package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HabitTask
import com.example.data.UserProfile
import com.example.ui.AlfaViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: AlfaViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val tasks by viewModel.tasksForSelectedDate.collectAsState()
    
    val safeProfile = profile ?: UserProfile()
    val completedCount = tasks.count { it.isCompleted }
    val totalCount = tasks.size
    val completionPercent = if (totalCount > 0) (completedCount * 100) / totalCount else 0

    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    Scaffold(
        floatingActionButton = {
            var showAddTaskDialog by remember { mutableStateOf(false) }
            FloatingActionButton(
                onClick = { showAddTaskDialog = true },
                containerColor = primaryColor,
                contentColor = Color.Black,
                modifier = Modifier.testTag("add_task_fab"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom Task")
            }
            
            if (showAddTaskDialog) {
                AddTaskDialog(
                    onDismiss = { showAddTaskDialog = false },
                    onAdd = { desc, selectedCat ->
                        viewModel.addNewTask(desc = desc, type = "MISSION", category = selectedCat)
                        showAddTaskDialog = false
                    },
                    primaryColor = primaryColor
                )
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Greeting
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SYSTEM READY",
                            color = primaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Welcome, ${safeProfile.username}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    StreakFireWidget(streakCount = safeProfile.streak)
                }
            }

            // Stats Rings Dashboard Card
            item {
                CyberCard(glowColor = primaryColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular productivity meter
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = CyberBorder,
                                        radius = size.minDimension / 2,
                                        style = Stroke(width = 8.dp.toPx())
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(listOf(primaryColor, CyberPurple, primaryColor)),
                                        startAngle = -90f,
                                        sweepAngle = (completionPercent.toFloat() / 100f) * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx())
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$completionPercent%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = primaryColor
                                )
                                Text(
                                    text = "SOLVED",
                                    fontSize = 8.sp,
                                    color = CyberTextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(20.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CORE SECTIONS METRICS",
                                color = CyberTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            
                            CustomXPBar(
                                xp = safeProfile.xp,
                                neededXp = safeProfile.getXPExtraNeeded(),
                                level = safeProfile.level,
                                activeColor = primaryColor
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniMetric(label = "COMPLETED", value = "$completedCount/$totalCount", color = CyberGreen)
                                MiniMetric(label = "SAVED HRS", value = String.format("%.1f", safeProfile.totalSavedHours), color = primaryColor)
                                MiniMetric(label = "RANK", value = safeProfile.getLevelTitle(), color = CyberPurple)
                            }
                        }
                    }
                }
            }

            // Future Self Synapse Transmitter (Gemini System UI)
            item {
                CyberCard(glowColor = CyberPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI FUTURE SELF TRANSCEIVER",
                                    color = CyberPurple,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(if (viewModel.isAiLoading) CyberPurple else CyberGreen, CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Decoding timeline feedback & motivating discipline metrics.",
                                color = CyberTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberBlack.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        if (viewModel.aiFutureSelfWisdom.isEmpty()) {
                            Text(
                                text = "Initialize secure quantum link to query motivation data from your dream self.",
                                color = CyberTextSecondary,
                                fontSize = 12.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = viewModel.aiFutureSelfWisdom,
                                color = CyberTextPrimary,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.SansSerif,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.triggerFutureSelfSynapse() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberPurple,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("synapse_button"),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !viewModel.isAiLoading
                    ) {
                        if (viewModel.isAiLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SYNAPTIC DOWNLOAD IN PROGRESS...", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        } else {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PULL FUTURE WIRES", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Preset Quick-Mission select modes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ACTIVE PRESET DOMAIN MISSION",
                        color = primaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modesList = listOf("Monk Mode", "Creator Mode", "Student Mode", "Gym Mode", "Business Mode", "Study Mode")
                        for (mode in modesList) {
                            val isActive = safeProfile.currentMissionMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isActive) primaryColor.copy(alpha = 0.15f) else CyberDarkCard)
                                    .border(
                                        BorderStroke(1.dp, if (isActive) primaryColor else CyberBorder),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.updateMissionMode(mode) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.uppercase(),
                                    color = if (isActive) primaryColor else CyberTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Today's Check in Habit List Header
            item {
                Text(
                    text = "ACTIVE TARGET LOGS (${viewModel.selectedDateString})",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            // Tasks Items Render
            if (tasks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(CyberBorder),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "NO LOCAL MISSION SEGMENTS REPORTED TODAY.",
                            color = CyberTextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(tasks, key = { it.id }) { task ->
                HabitTaskRow(
                    task = task,
                    onToggle = { viewModel.toggleTask(task) },
                    onDelete = { viewModel.deleteTask(task.id) },
                    primaryColor = primaryColor
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun MiniMetric(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            fontSize = 8.sp,
            color = CyberTextSecondary,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun HabitTaskRow(
    task: HabitTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    primaryColor: Color
) {
    val isCore = task.type == "CORE"
    val borderClr = if (task.isCompleted) CyberGreen.copy(alpha = 0.5f) else CyberBorder
    val accentBorderColor = if (isCore) CyberPurple else primaryColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberDarkCard)
            .border(BorderStroke(1.dp, borderClr), shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mode indicator
        Box(
            modifier = Modifier
                .size(4.dp, 24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accentBorderColor)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isCore) "CORE" else "MISSION",
                    color = accentBorderColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = task.category.uppercase(),
                    color = CyberTextSecondary,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = task.description,
                color = if (task.isCompleted) CyberTextSecondary else CyberTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
            )
        }

        if (!isCore) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = CyberPink.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        IconButton(
            onClick = onToggle,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = "Toggle Complete",
                tint = if (task.isCompleted) CyberGreen else CyberBorder,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
    primaryColor: Color
) {
    var taskDesc by remember { mutableStateOf("") }
    val categories = listOf("Monk", "Creator", "Student", "Gym", "Business", "Study", "Extra")
    var selectedCategory by remember { mutableStateOf("Extra") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "DEPLOY TARGET LOG BLOCK",
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = taskDesc,
                    onValueChange = { taskDesc = it },
                    label = { Text("Task description") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    )
                )

                Text(
                    text = "TARGET GENRE",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberTextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (cat in categories) {
                        val isSel = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) primaryColor.copy(alpha = 0.15f) else CyberDarkCard)
                                .border(1.dp, if (isSel) primaryColor else CyberBorder, RoundedCornerShape(6.dp))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat.uppercase(),
                                color = if (isSel) primaryColor else CyberTextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ABORT", color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (taskDesc.isNotBlank()) {
                        onAdd(taskDesc, selectedCategory)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black)
            ) {
                Text("INJECT", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CyberDarkCard,
        shape = RoundedCornerShape(16.dp)
    )
}
