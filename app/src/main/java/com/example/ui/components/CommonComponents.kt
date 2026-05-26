package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    glowColor: Color = CyberCyan,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(
                border = BorderStroke(borderWidth, glowColor.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CyberDarkCard.copy(alpha = 0.85f),
            contentColor = CyberTextPrimary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun CustomXPBar(
    xp: Int,
    neededXp: Int,
    level: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = CyberCyan
) {
    val progress = if (neededXp > 0) xp.toFloat() / neededXp else 0f
    
    // Smooth progress fill transition
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "XPProgress"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LEVEL $level",
                color = activeColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "$xp / $neededXp XP",
                color = CyberTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(CyberBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(activeColor, CyberPurple)
                        )
                    )
            )
        }
    }
}

@Composable
fun StreakFireWidget(
    streakCount: Int,
    modifier: Modifier = Modifier,
    glowActive: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "FirePulse")
    
    // Create animated pulsars for the flames effect
    val flamePulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.85f at 0
                1.15f at 500
                0.85f at 1000
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameScale"
    )

    val auraGlowBrush = Brush.radialGradient(
        colors = listOf(
            CyberOrange.copy(alpha = 0.35f * flamePulse),
            Color.Transparent
        )
    )

    Row(
        modifier = modifier
            .drawBehind {
                if (glowActive && streakCount > 0) {
                    drawCircle(
                        brush = auraGlowBrush,
                        radius = 80.dp.toPx(),
                        center = center
                    )
                }
            }
            .border(
                BorderStroke(2.dp, if (streakCount > 0) CyberOrange else CyberBorder),
                shape = RoundedCornerShape(24.dp)
            )
            .background(CyberDarkCard, shape = RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        val iconColor = if (streakCount > 0) CyberOrange else CyberTextSecondary
        
        Text(
            text = "🔥",
            fontSize = (22.dp.value * (if (streakCount > 0) flamePulse else 1f)).sp,
            modifier = Modifier.padding(end = 6.dp)
        )
        
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = "$streakCount DAY STREAK",
                color = if (streakCount > 0) CyberTextPrimary else CyberTextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )
            if (streakCount > 0) {
                Text(
                    text = "AURA ACTIVATE",
                    color = CyberGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            } else {
                Text(
                    text = "RECOVER STREAK",
                    color = CyberPink,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun GlowingBorderCircle(
    modifier: Modifier = Modifier,
    glowColor: Color = CyberCyan,
    pulseAnimation: Boolean = true,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "CirclePulse")
    val scaleOffset by if (pulseAnimation) {
        infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ScalingCircle"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Box(
        modifier = modifier
            .drawBehind {
                drawCircle(
                    color = glowColor.copy(alpha = 0.15f * scaleOffset),
                    radius = (size.minDimension / 2) + 12.dp.toPx()
                )
                drawCircle(
                    color = glowColor.copy(alpha = 0.05f * scaleOffset),
                    radius = (size.minDimension / 2) + 24.dp.toPx()
                )
            }
            .border(
                BorderStroke(2.dp, Brush.sweepGradient(listOf(glowColor, CyberPurple, glowColor))),
                shape = CircleShape
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun CyberTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = CyberCyan
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) activeColor.copy(alpha = 0.15f) else Color.Transparent)
            .border(
                BorderStroke(
                    1.dp,
                    if (isSelected) activeColor.copy(alpha = 0.6f) else Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) activeColor else CyberTextSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}
