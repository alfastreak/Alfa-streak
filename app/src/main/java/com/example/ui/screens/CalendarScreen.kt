package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun CalendarScreen(viewModel: AlfaViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val allLogs by viewModel.allHistoryLogs.collectAsState()
    val selectedDate = viewModel.selectedDateString

    val safeProfile = profile ?: UserProfile()
    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    // Calendar month offset variables
    var currentCalendarOffset by remember { mutableStateOf(0) } // offset in months from current time
    
    val activeCalendar = remember(currentCalendarOffset) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, currentCalendarOffset)
        cal
    }

    val monthName = remember(activeCalendar) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(activeCalendar.time)
    }

    // Calculate days list for current month offset
    val gridDaysList = remember(activeCalendar) {
        val list = mutableListOf<CalendarDayUnit>()
        val cal = activeCalendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)

        // Day of week of starting day (1-indexed, 1=Sunday, 2=Monday,..., 7=Saturday)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        
        // Blank cells padding before start week
        val blanksCount = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2
        for (i in 0 until blanksCount) {
            list.add(CalendarDayUnit(isEmpty = true))
        }

        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = sdf.format(cal.time)
            list.add(CalendarDayUnit(day = day, dateString = dateStr, isEmpty = false))
        }
        list
    }

    // Map logs for constant read
    val logsMap = remember(allLogs) {
        allLogs.associateBy { it.dateString }
    }

    // Currently focused date details
    val focusedLog = logsMap[selectedDate] ?: HistoryLog(dateString = selectedDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper section title
        Column {
            Text(
                text = "QUANTUM LOG ENGINE",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Discipline Calendar",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Calendar controller Card
        CyberCard(glowColor = primaryColor) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentCalendarOffset-- }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = primaryColor)
                }

                Text(
                    text = monthName.uppercase(),
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )

                IconButton(onClick = { currentCalendarOffset++ }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = primaryColor)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday Headings
            Row(modifier = Modifier.fillMaxWidth()) {
                val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
                for (dayHeads in weekDays) {
                    Text(
                        text = dayHeads,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        color = CyberTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Days Grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val chunkSize = 7
                val weeks = gridDaysList.chunked(chunkSize)
                for (weekDays in weeks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (dayUnit in weekDays) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!dayUnit.isEmpty && dayUnit.dateString != null) {
                                    val isSelected = selectDayIsEquivalent(dayUnit.dateString, selectedDate)
                                    val log = logsMap[dayUnit.dateString]
                                    
                                    val cellBgColor = when {
                                        log == null -> Color.Transparent
                                        log.status == "FAILED" -> CyberPink.copy(alpha = 0.15f)
                                        log.status == "PARTIAL" -> CyberOrange.copy(alpha = 0.15f)
                                        log.status == "COMPLETED" -> CyberGreen.copy(alpha = 0.15f)
                                        log.status == "FOCUS" -> CyberBlue.copy(alpha = 0.15f)
                                        else -> Color.Transparent
                                    }

                                    val cellBorderColor = when {
                                        isSelected -> primaryColor
                                        log == null -> CyberBorder
                                        log.status == "FAILED" -> CyberPink
                                        log.status == "PARTIAL" -> CyberOrange
                                        log.status == "COMPLETED" -> CyberGreen
                                        log.status == "FOCUS" -> CyberBlue
                                        else -> CyberBorder
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(cellBgColor)
                                            .border(
                                                BorderStroke(
                                                    if (isSelected) 2.dp else 1.dp,
                                                    cellBorderColor
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { viewModel.changeSelectedDate(dayUnit.dateString) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayUnit.day.toString(),
                                            color = if (isSelected) primaryColor else CyberTextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color legend indicator mapping row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendIndicator(label = "Secure", color = CyberGreen)
                LegendIndicator(label = "Partial", color = CyberOrange)
                LegendIndicator(label = "Fail", color = CyberPink)
                LegendIndicator(label = "Focus", color = CyberBlue)
            }
        }

        // Active highlighted day details cards
        Text(
            text = "HIGHLIGHT DETAILS (${selectedDate})",
            color = primaryColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )

        CyberCard(glowColor = CyberPurple) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TOTAL PRODUCTIVITY PERCENTAGE",
                        fontSize = 10.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${focusedLog.productivityPercentage}% ACHIEVED",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            focusedLog.productivityPercentage >= 80 -> CyberGreen
                            focusedLog.productivityPercentage >= 40 -> CyberOrange
                            else -> CyberPink
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(CyberPurple.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, CyberPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = CyberPurple)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CyberBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Details metadata rows
            Row(modifier = Modifier.fillMaxWidth()) {
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "COMPLETED",
                    value = "${focusedLog.completedTasksCount} Tasks",
                    sub = "Discipline secured"
                )
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "UNRESOLVED",
                    value = "${focusedLog.failedTasksCount} Tasks",
                    sub = "Complacency leak"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "DEEP FOCUS TIMERS",
                    value = "${focusedLog.focusMinutes} minutes",
                    sub = "Cognitive lock"
                )
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "CREATOR UPLOADS",
                    value = "${focusedLog.uploadsCompleted} uploads",
                    sub = "Creator engine"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                val totalDistractions = focusedLog.screenTimeSocialMinutes + focusedLog.screenTimeGamingMinutes + focusedLog.screenTimeEntMinutes
                val savedHrs = maxOf(0.0, (300 - totalDistractions) / 60.0)
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "DISTRACTION USED",
                    value = "$totalDistractions minutes",
                    sub = "Social (SC), Games, Videos"
                )
                DetailValueCol(
                    modifier = Modifier.weight(1f),
                    title = "RECLAIMED HOURS",
                    value = String.format("%.1f hours", savedHrs),
                    sub = "Life timeline saved"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.changeSelectedDate(selectedDate) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor,
                    contentColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "EDIT & TARGET THIS DAY",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun selectDayIsEquivalent(dayUnitStr: String?, selectedDate: String): Boolean {
    return dayUnitStr == selectedDate
}

data class CalendarDayUnit(
    val day: Int = 1,
    val dateString: String? = null,
    val isEmpty: Boolean = false
)

@Composable
fun LegendIndicator(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = CyberTextSecondary,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun DetailValueCol(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    sub: String
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            color = CyberTextSecondary,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = CyberTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = sub,
            color = CyberTextSecondary.copy(alpha = 0.7f),
            fontSize = 9.sp
        )
    }
}
