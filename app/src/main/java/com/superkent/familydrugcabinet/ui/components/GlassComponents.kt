package com.superkent.familydrugcabinet.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.ElectricOrange
import com.superkent.familydrugcabinet.ui.theme.ElectricPurple
import com.superkent.familydrugcabinet.ui.theme.GlassWhite
import com.superkent.familydrugcabinet.ui.theme.GlassWhiteStrong
import com.superkent.familydrugcabinet.ui.theme.MidnightBlue
import com.superkent.familydrugcabinet.ui.theme.VoidBlack
import com.superkent.familydrugcabinet.ui.theme.DaylightWhite
import com.superkent.familydrugcabinet.ui.theme.SoftMist

/**
 * GlassScaffold - Provides the immersive mesh gradient background with animated orbs
 */
@Composable
fun GlassScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    // Detect theme
    val isDarkTheme = isSystemInDarkTheme()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        if (isDarkTheme) {
            // DARK THEME IMPLEMENTATION (Keep existing)
            val infiniteTransition = rememberInfiniteTransition(label = "orb_animation")
            val orbOffset1 by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 200f,
                animationSpec = infiniteRepeatable(
                    animation = tween(8000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "orb1"
            )
            val orbOffset2 by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -150f,
                animationSpec = infiniteRepeatable(
                    animation = tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "orb2"
            )

            // Base Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(MidnightBlue, VoidBlack)
                        )
                    )
            )

            // Animated Orbs
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ElectricPurple.copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            center = Offset(orbOffset1, orbOffset1 * 0.5f),
                            radius = 1200f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.1f),
                                Color.Transparent
                            ),
                            center = Offset(1000f + orbOffset2, 1800f + orbOffset2 * 0.7f),
                            radius = 1400f
                        )
                    )
            )
        } else {
            // LIGHT THEME IMPLEMENTATION (Clinic Style)
            
            // LAYER 1: Base Gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                com.superkent.familydrugcabinet.ui.theme.ClinicMilk,      // #EEF4F9
                                com.superkent.familydrugcabinet.ui.theme.SoftClinicMist   // #E1ECF5
                            )
                        )
                    )
            )

            // LAYER 2: Orbs (Static/Canvas) - More visible for blue/green tint
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // Teal orb – Top Right (increased visibility)
                drawCircle(
                    color = com.superkent.familydrugcabinet.ui.theme.TealOrb.copy(alpha = 0.12f),
                    radius = width * 0.50f,
                    center = Offset(x = width * 0.95f, y = height * 0.05f)
                )

                // Amber orb – Bottom Left (Pill suggestion)
                drawCircle(
                    color = com.superkent.familydrugcabinet.ui.theme.AmberOrb.copy(alpha = 0.08f),
                    radius = width * 0.45f,
                    center = Offset(x = width * 0.05f, y = height * 0.95f)
                )

                // Soft green orb – Bottom Right (increased visibility)
                drawCircle(
                    color = com.superkent.familydrugcabinet.ui.theme.SoftGreenOrb.copy(alpha = 0.08f),
                    radius = width * 0.40f,
                    center = Offset(x = width * 0.9f, y = height * 0.9f)
                )
            }

            // LAYER 3: Frosted Overlay (Milky Glass)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.50f),
                                Color.White.copy(alpha = 0.30f)
                            )
                        )
                    )
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            content = content
        )
    }
}

/**
 * BlurredGlassCard - Enhanced Liquid Glass effect
 * 
 * In Dark Mode: Semi-transparent glass with gradient
 * In Light Mode: Solid white card with soft shadow
 */
@Composable
fun BlurredGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    blurRadius: Dp = 20.dp, // Kept for API compatibility, not used
    backgroundColor: Color = GlassWhite.copy(alpha = 0.12f),
    borderColor: Color = GlassWhiteStrong,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    // Detect theme
    val isDarkTheme = isSystemInDarkTheme()
    
    // Theme-aware colors
    // Light Mode: Solid white card
    // Dark Mode: Semi-transparent glass
    val effectiveBgColor = if (isDarkTheme) {
        backgroundColor
    } else {
        Color.White // Solid white for light mode
    }
    
    // Light Mode: Solid background (1.0 alpha)
    // Dark Mode: Gradient from top to bottom
    val effectiveBgAlphaTop = if (isDarkTheme) 0.18f else 1.0f
    val effectiveBgAlphaBottom = if (isDarkTheme) 0.08f else 1.0f
    
    // Border - Follow SmartRecorderNotes pattern:
    // When custom borderColor is provided, use it directly with gradient 0.5f→0.1f
    // Otherwise use theme-aware defaults
    val hasCustomBorder = borderColor != GlassWhiteStrong
    
    // For custom borders: use the color directly (works on both themes)
    // For default: use theme-aware colors
    val borderTopAlpha = if (hasCustomBorder) 0.5f else if (isDarkTheme) 0.35f else 0.15f
    val borderBottomAlpha = if (hasCustomBorder) 0.1f else if (isDarkTheme) 0.08f else 0.08f
    val borderBaseColor = if (hasCustomBorder) borderColor else if (isDarkTheme) Color.White else Color(0xFFE5E7EB)
    
    // Shadow - standard gray shadow for all cards
    val shadowColor = if (isDarkTheme) GlassWhiteStrong.copy(alpha = 0.3f) else Color(0xFF9CA3AF).copy(alpha = 0.25f)
    val shadowElevation = if (isDarkTheme) elevation else 8.dp
    
    Box(
        modifier = modifier
            .then(
                if (shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        ambientColor = shadowColor,
                        spotColor = shadowColor
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            // Background: solid white in light mode, gradient glass in dark mode
            .background(
                if (isDarkTheme) {
                    Brush.verticalGradient(
                        colors = listOf(
                            effectiveBgColor.copy(alpha = effectiveBgAlphaTop),
                            effectiveBgColor.copy(alpha = effectiveBgAlphaBottom)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color.White, Color.White) // Solid white
                    )
                }
            )
            // Border - gradient from borderColor (SmartRecorderNotes pattern)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderBaseColor.copy(alpha = borderTopAlpha),
                        borderBaseColor.copy(alpha = borderBottomAlpha)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * GlassCard - A container with frosted glass effect (no blur, works on all APIs)
 * Theme-aware: uses light glass on light backgrounds, dark glass on dark backgrounds
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = GlassWhite,
    borderColor: Color = GlassWhiteStrong,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Theme-aware colors
    // Light mode: Solid white card | Dark mode: Semi-transparent glass
    val effectiveBgColor = if (isDarkTheme) backgroundColor else Color.White
    val effectiveBorderColor = if (isDarkTheme) borderColor else Color(0xFFE5E7EB) // Gray-200
    val shadowColor = if (isDarkTheme) borderColor else Color(0xFF9CA3AF).copy(alpha = 0.20f)
    val effectiveElevation = if (isDarkTheme) elevation else 6.dp // Always shadow in light mode
    
    Box(
        modifier = modifier
            .then(if (effectiveElevation > 0.dp) Modifier.shadow(effectiveElevation, shape, ambientColor = shadowColor, spotColor = shadowColor) else Modifier)
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(effectiveBgColor)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        effectiveBorderColor.copy(alpha = if (isDarkTheme) 0.5f else 0.8f),
                        effectiveBorderColor.copy(alpha = if (isDarkTheme) 0.1f else 0.2f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * GlassButton - A button with neon glow and glass style
 * Theme-aware: adjusts text and border colors for light/dark themes
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    containerColor: Color = ElectricOrange,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // In light mode, use dark text on bright buttons for better contrast
    val effectiveContentColor = if (isDarkTheme) contentColor else com.superkent.familydrugcabinet.ui.theme.LightTextPrimary
    val borderBaseColor = if (isDarkTheme) Color.White else Color.Black
    
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor.copy(alpha = if (isDarkTheme) 0.8f else 0.9f),
            contentColor = effectiveContentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.3f),
            disabledContentColor = effectiveContentColor.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = borderBaseColor.copy(alpha = if (enabled) 0.2f else 0.1f)
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

