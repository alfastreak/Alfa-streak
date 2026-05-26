package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HistoryLog
import com.example.data.UserProfile
import com.example.ui.AlfaViewModel
import com.example.ui.components.CyberCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnalyticsScreen(viewModel: AlfaViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val allLogs by viewModel.allHistoryLogs.collectAsState()

    val safeProfile = profile ?: UserProfile()
    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    // Sort logs chronologically to draw the chart
    val sortedLogs7Days = remember(allLogs) {
        allLogs.sortedBy { it.dateString }.takeLast(7)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper page description
        Column {
            Text(
                text = "NEURAL COGNITION GRAPH",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Productivity Spectrum",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. GitHub-style consistency heatmap
        CyberCard(glowColor = primaryColor) {
            Text(
                text = "CHRONO-CONSISTENCY HEATMAP (70-D SCALE)",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Text(
                text = "Visual representation of your historical completion compliance across months.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Build scrolling heatmap grid matching 14 columns x 5 row grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val heatGridColumns = 14
                val heatGridRows = 5
                val totalCells = heatGridColumns * heatGridRows
                
                // Fetch previous 70 dates list starting from today
                val dateList70 = remember {
                    val list = mutableListOf<String>()
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val cal = Calendar.getInstance()
                    // Start 70 days ago
                    cal.add(Calendar.DAY_OF_YEAR, -69)
                    for (i in 0 until 70) {
                        list.add(sdf.format(cal.time))
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    list
                }

                val logsMap = remember(allLogs) {
                    allLogs.associateBy { it.dateString }
                }

                // Render heatmap columns
                val chunks = dateList70.chunked(heatGridRows)
                for (columnDates in chunks) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (dateStr in columnDates) {
                            val logForCell = logsMap[dateStr]
                            
                            val cellColor = when {
                                logForCell == null -> CyberBorder.copy(alpha = 0.5f)
                                logForCell.status == "FAILED" -> CyberPink.copy(alpha = 0.35f)
                                logForCell.status == "PARTIAL" -> CyberOrange.copy(alpha = 0.4f)
                                logForCell.status == "COMPLETED" -> CyberGreen.copy(alpha = 0.5f)
                                logForCell.status == "FOCUS" -> CyberBlue.copy(alpha = 0.6f)
                                else -> CyberBorder
                            }
                            
                            val cellBorder = if (logForCell != null) cellColor else CyberBorder.copy(alpha = 0.3f)

                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(cellColor)
                                    .border(1.dp, cellBorder, RoundedCornerShape(3.dp))
                                    .clickable {
                                        viewModel.changeSelectedDate(dateStr)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // optional tooltip inside grid cell
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "LESS", color = CyberTextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.width(4.dp))
                HeatLegendCell(color = CyberBorder.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.width(3.dp))
                HeatLegendCell(color = CyberPink.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.width(3.dp))
                HeatLegendCell(color = CyberOrange.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.width(3.dp))
                HeatLegendCell(color = CyberGreen.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.width(3.dp))
                HeatLegendCell(color = CyberBlue.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "MORE", color = CyberTextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }
        }

        // 2. Custom drawn Canvas trend graphs
        CyberCard(glowColor = CyberPurple) {
            Text(
                text = "WEEKLY METRICS GRAPH",
                color = CyberPurple,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Text(
                text = "Shows daily task completion rates of the last 7 logged sequences.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Drawing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    
                    // Draw bottom horizontal timeline guide line
                    drawLine(
                        color = CyberBorder,
                        start = Offset(0f, canvasHeight - 20.dp.toPx()),
                        end = Offset(canvasWidth, canvasHeight - 20.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )

                    if (sortedLogs7Days.isNotEmpty()) {
                        val barCount = sortedLogs7Days.size
                        val barWidth = 24.dp.toPx()
                        val spacing = (canvasWidth - (barWidth * barCount)) / (barCount + 1)

                        sortedLogs7Days.forEachIndexed { idx, log ->
                            val parsedDateStr = log.dateString.takeLast(5) // show MM-DD or just DD
                            val progressValue = log.productivityPercentage.toFloat() / 100f
                            val activeBarHeight = progressValue * (canvasHeight - 40.dp.toPx())

                            val xCoord = spacing + idx * (barWidth + spacing)
                            val yCoord = canvasHeight - 20.dp.toPx() - activeBarHeight

                            // Draw graphical bars
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(primaryColor, CyberPurple)),
                                topLeft = Offset(xCoord, yCoord),
                                size = Size(barWidth, activeBarHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    } else {
                        // Empty states message drawn
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Labels under graph
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (sortedLogs7Days.isNotEmpty()) {
                    sortedLogs7Days.forEach { log ->
                        Text(
                            text = log.dateString.substringAfterLast("-"),
                            color = CyberTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                } else {
                    Text(
                        text = "Awaiting 7 logged chronological entries to load visuals...",
                        color = CyberTextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 3. Screen Time Custom Distraction input slider system representation
        CyberCard(glowColor = primaryColor) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = primaryColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DISTRACTION EXCLUSION CONSOLE",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "Report daily screen hours. Total saved hours are reclaimed relative to a default 5-hour distraction baseline.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Social media slider
            DistractionSlider(
                label = "SOCIAL MEDIA DISTRACTIONS",
                minutes = viewModel.socialTimeInput,
                maxMinutes = 180,
                onValueChange = { viewModel.socialTimeInput = it },
                activeColor = primaryColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Gaming slider
            DistractionSlider(
                label = "GAMING RECREATION TIMERS",
                minutes = viewModel.gamingTimeInput,
                maxMinutes = 180,
                onValueChange = { viewModel.gamingTimeInput = it },
                activeColor = CyberPurple
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Entertainment slider
            DistractionSlider(
                label = "STREAMING / ENTERTAINMENT VIDEO",
                minutes = viewModel.entTimeInput,
                maxMinutes = 180,
                onValueChange = { viewModel.entTimeInput = it },
                activeColor = CyberOrange
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.saveScreenDistractions() },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_screen_time_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LOG TIME & CALIBRATE SAVED REGION",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun HeatLegendCell(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}

@Composable
fun DistractionSlider(
    label: String,
    minutes: Int,
    maxMinutes: Int,
    onValueChange: (Int) -> Unit,
    activeColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = CyberTextSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            val hrs = minutes / 60.0
            Text(
                text = "${minutes}m (${String.format("%.1f", hrs)}h)",
                color = activeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..maxMinutes.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor,
                inactiveTrackColor = CyberBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
