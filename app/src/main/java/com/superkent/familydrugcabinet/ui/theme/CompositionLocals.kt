package com.superkent.familydrugcabinet.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * CompositionLocal to provide bottom bar height to screens
 * This allows screens to adjust their FAB and content padding based on Ad/BottomNav visibility.
 */
data class BottomBarPadding(
    val adHeight: Dp = 0.dp,
    val navHeight: Dp = 0.dp,
    val extraPadding: Dp = 0.dp
) {
    val total: Dp get() = adHeight + navHeight + extraPadding
}

val LocalBottomBarPadding = staticCompositionLocalOf { BottomBarPadding() }
