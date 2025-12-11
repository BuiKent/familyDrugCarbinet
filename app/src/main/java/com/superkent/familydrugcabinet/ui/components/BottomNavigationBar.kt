package com.superkent.familydrugcabinet.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.superkent.familydrugcabinet.navigation.Screen
import com.superkent.familydrugcabinet.ui.theme.ElectricCyan
import com.superkent.familydrugcabinet.ui.theme.GlassWhite
import com.superkent.familydrugcabinet.ui.theme.GlassWhiteStrong
import com.superkent.familydrugcabinet.ui.theme.VoidBlack

import com.superkent.familydrugcabinet.ui.theme.TextDark
import com.superkent.familydrugcabinet.ui.theme.DaylightWhite
import com.superkent.familydrugcabinet.ui.theme.SoftMist
import com.superkent.familydrugcabinet.ui.theme.LightGlassBorder
import com.superkent.familydrugcabinet.ui.theme.LightGlassShadow
import com.superkent.familydrugcabinet.ui.theme.LightElectricCyan
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R

/**
 * Navigation item data class
 */
data class BottomNavItem(
    val screen: Screen,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * List of bottom navigation items with resource IDs
 * Order: Home, Schedule, Scanner (center), History, Settings
 */
val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Home,
        labelResId = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        screen = Screen.Schedule,
        labelResId = R.string.nav_schedule,
        selectedIcon = Icons.Filled.Alarm,
        unselectedIcon = Icons.Outlined.Alarm
    ),
    BottomNavItem(
        screen = Screen.Scanner,
        labelResId = R.string.nav_scan,
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    ),
    BottomNavItem(
        screen = Screen.History,
        labelResId = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    BottomNavItem(
        screen = Screen.Settings,
        labelResId = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

/**
 * Floating Glass Bottom Navigation Bar with Blur Effect
 * 
 * Features:
 * - Floating pill-shaped container
 * - True blur effect on API 31+ (Android 12+)
 * - Glass background with subtle gradient border
 * - Shadow for depth
 * - White icons with alpha for inactive state
 */
@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit
) {
    val density = LocalDensity.current
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val blurRadiusPx = with(density) { 20.dp.toPx() }
    
    // Theme detection
    val isDarkTheme = isSystemInDarkTheme()
    
    // Light Mode: White pill, soft shadow with cyan tint
    // Dark Mode: Black glass, cyan glow
    val bgColor = if (isDarkTheme) VoidBlack.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.95f)
    val shadowColor = if (isDarkTheme) ElectricCyan.copy(alpha = 0.2f) else LightElectricCyan.copy(alpha = 0.15f) // Cyan tint shadow
    val borderTopColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.9f) // White border
    val borderBottomColor = if (isDarkTheme) Color.White.copy(alpha = 0.4f) else LightElectricCyan.copy(alpha = 0.3f) // Cyan tint bottom
    val iconColor = if (isDarkTheme) Color.White else TextDark
    val activeIconTint = if (isDarkTheme) Color.White else LightElectricCyan
    val blurRadius = if (isDarkTheme) 20.dp else 24.dp
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),  // Small margin only - nav insets handled by parent
        contentAlignment = Alignment.BottomCenter
    ) {
        // Floating glass container with enhanced glass effect (no content blur)
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .wrapContentWidth()
                .height(64.dp)
                // Subtle cyan glow for liquid glass effect
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(RoundedCornerShape(50))
                // Theme-aware background
                .background(bgColor)
                // Glass border
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            borderTopColor,
                            borderBottomColor
                        )
                    ),
                    shape = RoundedCornerShape(50)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                bottomNavItems.forEach { item ->
                    val isSelected = currentRoute == item.screen.route
                    
                    IconButton(
                        onClick = { onNavigate(item.screen) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = stringResource(item.labelResId),
                            modifier = Modifier.size(26.dp),
                            tint = if (isSelected) {
                                activeIconTint
                            } else {
                                iconColor.copy(alpha = 0.5f)
                            }
                        )
                    }
                }
            }
        }
    }
}

