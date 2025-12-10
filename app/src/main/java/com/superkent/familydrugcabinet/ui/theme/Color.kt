package com.superkent.familydrugcabinet.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================
// Electric Palette - iOS 26 Glassmorphism
// ============================================
val ElectricOrange = Color(0xFFFF6B35) // Neon Orange - Primary action
val ElectricCyan = Color(0xFF00E5FF)   // Neon Cyan - Primary brand
val ElectricPurple = Color(0xFFD500F9) // Neon Purple - Accent

// ============================================
// Backgrounds
// ============================================
val MidnightBlue = Color(0xFF0F172A)   // Deep Blue Black - Main background
val VoidBlack = Color(0xFF050505)      // Almost Black - Surface
val DeepNavy = Color(0xFF1E293B)       // Lighter Navy - Surface variant

// ============================================
// Glass Colors
// ============================================
val GlassWhite = Color(0xFFFFFFFF).copy(alpha = 0.10f)
val GlassWhiteStrong = Color(0xFFFFFFFF).copy(alpha = 0.20f)
val GlassDark = Color(0xFF000000).copy(alpha = 0.30f)
val GlassDarkStrong = Color(0xFF000000).copy(alpha = 0.50f)

// ============================================
// Text Colors
// ============================================
val TextWhite = Color(0xFFFFFFFF)
val TextGray = Color(0xFF94A3B8)
val TextDark = Color(0xFF0F172A)

// ============================================
// Material Theme Mapping
// ============================================
val Primary = ElectricCyan
val OnPrimary = TextWhite
val PrimaryContainer = ElectricCyan.copy(alpha = 0.2f)
val OnPrimaryContainer = ElectricCyan

val Surface = VoidBlack
val OnSurface = TextWhite
val SurfaceVariant = DeepNavy
val OnSurfaceVariant = TextGray

val Background = MidnightBlue
val OnBackground = TextWhite

val Error = Color(0xFFFF5252)
val OnError = TextWhite

// ============================================
// Legacy Colors (for backward compatibility)
// ============================================
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// ============================================
// Light Theme Colors (Frosted Glass Background + Solid Cards)
// ============================================
// Backgrounds - Frosted/Milky effect relative to Clinic
val ClinicMilk = Color(0xFFEEF4F9)      // Trắng sữa hơi ngả xanh, cảm giác phòng khám sạch – mát
val SoftClinicMist = Color(0xFFE1ECF5)  // Đậm hơn chút, tạo chiều sâu nhưng vẫn rất sáng

val DaylightWhite = ClinicMilk      // Map to ClinicMilk
val SoftMist = SoftClinicMist       // Map to SoftClinicMist

// Orbs for Light Theme
val TealOrb = Color(0xFF00C4DB)
val AmberOrb = Color(0xFFFFB347)
val SoftGreenOrb = Color(0xFFA7F3D0)

val FrostedOverlay = Color(0xFFFFFFFF).copy(alpha = 0.85f)  // Overlay for liquid effect

// Surface - Solid white cards
val LightSurfaceLow = Color(0xFFFFFFFF)    // Card solid white
val LightSurfaceHigh = Color(0xFFFFFFFF)   // Card solid white

// Glass Colors (Light Mode) - NumerologyApp style
val LightGlassBase = Color(0xFFFFFFFF).copy(alpha = 0.70f)           // Base white, glassy
val LightGlassBorder = Color(0xFFCBD5F5)         // Border with soft blue-gray
val LightGlassBorderFaint = Color(0xFFE5E7EB).copy(alpha = 0.30f)    // Secondary outline
val LightGlassShadow = Color(0xFF94A3B8).copy(alpha = 0.18f)         // Soft gray shadow

// Text Colors (Light Mode) - Pure black
val LightTextPrimary = Color(0xFF000000)   // Pure black
val LightTextSecondary = Color(0xFF374151) // Gray-700
val LightTextTertiary = Color(0xFF6B7280)  // Gray-500

// Accents (Light Mode - Reduced Saturation)
val LightElectricCyan = Color(0xFF00D5F0)  // Slightly less intense Cyan
val LightElectricPurple = Color(0xFFC000F0) // Adjusted Purple
val LightElectricOrange = Color(0xFFFF6B35) // Orange for light mode


// Light Theme Material Mapping
val LightPrimary = LightElectricCyan
val LightOnPrimary = LightTextPrimary
val LightPrimaryContainer = LightElectricCyan.copy(alpha = 0.15f)
val LightOnPrimaryContainer = Color(0xFF006064)

val LightSurface = LightSurfaceLow
val LightOnSurface = LightTextPrimary
val LightSurfaceVariant = SoftMist
val LightOnSurfaceVariant = LightTextSecondary

val LightBackground = DaylightWhite
val LightOnBackground = LightTextPrimary

val LightError = Color(0xFFDC2626)  // Darker red for light background
val LightOnError = TextWhite