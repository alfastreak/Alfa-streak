package com.example.ui.screens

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.AlfaViewModel
import com.example.ui.components.CustomXPBar
import com.example.ui.components.CyberCard
import com.example.ui.components.GlowingBorderCircle
import com.example.ui.theme.*

@Composable
fun ProfileScreen(viewModel: AlfaViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val safeProfile = profile ?: UserProfile()
    
    val primaryColor = remember(safeProfile.selectedThemeColor) {
        try {
            Color(android.graphics.Color.parseColor(safeProfile.selectedThemeColor))
        } catch (e: Exception) {
            CyberCyan
        }
    }

    // presets of cyberpunk aura frames
    val auras = listOf("Neon Cyan Glow", "Plasma Purple Shimmer", "Inferno Amber Glow", "Static Emerald Pulse")
    val frames = listOf("Cyber Circuit", "Crystal Grid", "Obsidian Core", "Vortex Shield")
    
    // preset neon custom colors
    val themeColorPresets = listOf(
        "#00F0FF" to "Cyan Glow",
        "#9D0DFE" to "Plasma Purple",
        "#FF5200" to "Inferno Orange",
        "#FF2E93" to "Neon Pink",
        "#00FF87" to "Emerald Gate"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Page Description
        Column {
            Text(
                text = "NEURAL IDENTITY MODULE",
                color = primaryColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Discipline Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Animated Profile Header card
        CyberCard(glowColor = primaryColor) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with glowing anim
                GlowingBorderCircle(
                    modifier = Modifier.size(80.dp),
                    glowColor = primaryColor,
                    pulseAnimation = safeProfile.streak > 0
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(CyberBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarGlyph = when (safeProfile.avatarSeed) {
                            "avatar_vortex" -> "🌀"
                            "avatar_shield" -> "🛡️"
                            "avatar_flame" -> "🔥"
                            else -> "⚡"
                        }
                        Text(text = avatarGlyph, fontSize = 32.sp)
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = safeProfile.username.uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "TITLE: ${safeProfile.title.uppercase()}",
                        fontSize = 10.sp,
                        color = primaryColor,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "AURA FRAME: ${safeProfile.aura.uppercase()}",
                        fontSize = 9.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CyberBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Main level stats
            CustomXPBar(
                xp = safeProfile.xp,
                neededXp = safeProfile.getXPExtraNeeded(),
                level = safeProfile.level,
                activeColor = primaryColor
            )
        }

        // 1. Theme and visual customization
        CyberCard(glowColor = CyberPurple) {
            Text(
                text = "AESTHETIC CUSTOM CONTROL",
                color = CyberPurple,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Text(
                text = "Reprogram interface accents. Access colors are synchronized locally.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SYNC PRIMARY GRID COLORS",
                fontSize = 9.sp,
                color = CyberTextSecondary,
                fontFamily = FontFamily.Monospace
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for ((hex, name) in themeColorPresets) {
                    val isSelected = safeProfile.selectedThemeColor == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(hex)))
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable {
                                viewModel.tempThemeColor = hex
                                viewModel.saveProfileSettings()
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Text Inputs for user credentials
            OutlinedTextField(
                value = viewModel.tempUsername,
                onValueChange = { viewModel.tempUsername = it },
                label = { Text("Cyber Username", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Aura dropdown replacement clicks
                Button(
                    onClick = {
                        val nextIdx = (auras.indexOf(viewModel.tempAura) + 1) % auras.size
                        viewModel.tempAura = auras[nextIdx]
                        viewModel.saveProfileSettings()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberDarkCard, contentColor = primaryColor),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "AURA: ${viewModel.tempAura.take(10)}...", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }

                // Frame dropdown replacement clicks
                Button(
                    onClick = {
                        val nextIdx = (frames.indexOf(viewModel.tempFrame) + 1) % frames.size
                        viewModel.tempFrame = frames[nextIdx]
                        viewModel.saveProfileSettings()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberDarkCard, contentColor = CyberPurple),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "FRAME: ${viewModel.tempFrame.take(10)}...", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.saveProfileSettings() },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_profile_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "RECOMPILE SCHEMATIC CONFIG", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // 2. Future Self Goals customization
        CyberCard(glowColor = primaryColor) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SettingsSuggest, contentDescription = null, tint = primaryColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI QUANTUM FUTURE STATEMENT SETTINGS",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "These ultimate vision parameters are fed directly into the Gemini temporal model.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.tempGoalsInput,
                onValueChange = { viewModel.tempGoalsInput = it },
                label = { Text("What are your ultimate future goals?") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = viewModel.tempLifestyleInput,
                onValueChange = { viewModel.tempLifestyleInput = it },
                label = { Text("Describe your ultimate dream morning routine") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.saveFutureSelfEdits() },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_goals_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "LOCK GOALS INTO FUTURE TIMELINE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // 3. Streak Recovery Comeback System Controls
        CyberCard(glowColor = CyberPink) {
            Text(
                text = "STREAK RECOVERY & RESET CENTER",
                color = CyberPink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.0.sp
            )
            Text(
                text = "Did your daily habits fail? Sponsoring a Comeback Challenge spawns extreme disciplinary micro-tasks to fully protect your sequence levels.",
                color = CyberTextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                DetailColumn(title = "STREAK PRESERVATION", value = "${safeProfile.streak} Days")
                DetailColumn(title = "MAX HISTORIC STREAK", value = "${safeProfile.maxStreak} Days")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rebuild comeback trigger button
            Button(
                onClick = { viewModel.initiateStreakComeback() },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPink, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comeback_button"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DEPLOY RESTORATION CHALLENGE (-100 XP)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 4. Elite Badge Chest Display
        CyberCard(glowColor = CyberPurple) {
            Text(
                text = "ELITE SECURED BADGES",
                color = CyberPurple,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            val userBadges = safeProfile.badgeCollection.split(",")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val availableBadges = listOf(
                    Triple("First Flame", "🔥", "Completed first habit loop successfully."),
                    Triple("Focus Titan", "🛡️", "Spent over 45 mins logged on Deep Focus timers."),
                    Triple("Consistency King", "👑", "Achieved more than 5 consecutive wins."),
                    Triple("Reborn Flame", "⚡", "Executed a Comeback Challenge successfully.")
                )

                for ((badgeName, glyph, desc) in availableBadges) {
                    val unlocked = userBadges.contains(badgeName)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (unlocked) CyberPurple.copy(alpha = 0.15f) else CyberBorder.copy(alpha = 0.15f))
                            .border(1.dp, if (unlocked) CyberPurple else CyberBorder, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(text = glyph, fontSize = 24.sp, modifier = Modifier.alpha(if (unlocked) 1f else 0.25f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = badgeName.uppercase(),
                                color = if (unlocked) CyberTextPrimary else CyberTextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailColumn(title: String, value: String) {
    Column {
        Text(text = title, color = CyberTextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
        Text(text = value, color = CyberTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
