package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.AlfaViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: AlfaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AlfaStreakMainApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlfaStreakMainApp(viewModel: AlfaViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val profile by viewModel.userProfile.collectAsState()
    val safeProfile = profile ?: UserProfile()
    
    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Custom Canvas Logo drawing: Glowing letter 'A' with energy streaks
                        Canvas(modifier = Modifier.size(32.dp)) {
                            val w = size.width
                            val h = size.height

                            // Draw energy streaks trailing behind
                            drawPath(
                                path = Path().apply {
                                    moveTo(0f, h * 0.5f)
                                    quadraticTo(w * 0.3f, h * 0.4f, w * 0.5f, h * 0.5f)
                                    moveTo(w * 0.1f, h * 0.7f)
                                    quadraticTo(w * 0.4f, h * 0.6f, w * 0.6f, h * 0.7f)
                                },
                                color = CyberPurple.copy(alpha = 0.6f),
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // Draw glowing letter 'A'
                            val pathA = Path().apply {
                                moveTo(w * 0.5f, h * 0.15f) // top peak
                                lineTo(w * 0.25f, h * 0.85f) // bottom left
                                moveTo(w * 0.5f, h * 0.15f)
                                lineTo(w * 0.75f, h * 0.85f) // bottom right
                                moveTo(w * 0.35f, h * 0.55f)
                                lineTo(w * 0.65f, h * 0.55f) // cross bar
                            }

                            drawPath(
                                path = pathA,
                                color = primaryColor,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                        
                        Text(
                            text = "ALFASTREAK",
                            color = primaryColor,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBlack.copy(alpha = 0.95f),
                    titleContentColor = CyberTextPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberDarkCard.copy(alpha = 0.95f),
                contentColor = CyberTextSecondary,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(1.dp, CyberBorder.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .testTag("app_bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.15f),
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_home_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar") },
                    label = { Text("Calendar", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.15f),
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_calendar_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Timer, contentDescription = "Focus") },
                    label = { Text("Focus", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.15f),
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_focus_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = "Analytics") },
                    label = { Text("Analytics", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.15f),
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_analytics_tab")
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Profile", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.15f),
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_profile_tab")
                )
            }
        },
        containerColor = CyberBlack
    ) { innerPadding ->
        // Fluid layout container supporting seamless animated switches between tabs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CyberBlack, CyberBlack, CyberDarkCard.copy(alpha = 0.3f))
                    )
                )
        ) {
            when (selectedTab) {
                0 -> HomeScreen(viewModel = viewModel)
                1 -> CalendarScreen(viewModel = viewModel)
                2 -> FocusScreen(viewModel = viewModel)
                3 -> AnalyticsScreen(viewModel = viewModel)
                4 -> ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
