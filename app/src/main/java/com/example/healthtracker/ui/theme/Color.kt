package com.example.healthtracker.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// PREMIUM SMART HOME COLOR PALETTE
// Dark navy blue gradient with mint accents
// Matching original design image
// ============================================================

// Primary Colors - Soft Mint / Teal
val PrimaryMint = Color(0xFF7CDAC4)          // Soft mint green - main accent
val PrimaryMintLight = Color(0xFFA0E8D8)     // Lighter mint for highlights
val PrimaryMintDark = Color(0xFF5CC4AE)      // Darker mint for pressed states
val OnPrimaryLight = Color(0xFF1A2A35)       // Dark text on mint backgrounds

// Background Gradient - Dark Navy Blue (matching original design)
val BackgroundGradientTop = Color(0xFF1E3040)    // Dark navy top
val BackgroundGradientMid = Color(0xFF162530)    // Deeper navy mid
val BackgroundGradientBottom = Color(0xFF101C25) // Darkest navy bottom

// Surface Colors - Dark theme
val SurfaceLight = Color(0xFF243442)         // Dark surface
val SurfaceElevated = Color(0xFF2A3E4E)      // Slightly lighter for cards
val SurfaceVariant = Color(0xFF1E3040)       // Dark variant
val SurfaceContainer = Color(0xFF182835)     // Container background

// Card Colors - Dark theme
val CardBackground = Color(0xFF243442)       // Dark cards
val CardBackgroundActive = Color(0xFF2A4048) // Slightly lighter when active
val CardBorder = Color(0xFF3A4E5E)           // Subtle border

// Text Colors - Light on dark
val TextPrimary = Color(0xFFFFFFFF)          // White text
val TextSecondary = Color(0xFFB0C0CC)        // Light gray-blue
val TextTertiary = Color(0xFF708090)         // Muted gray
val TextOnDark = Color(0xFFFFFFFF)           // White text on dark

// Accent Colors - Soft pastels on dark
val AccentMint = Color(0xFF7CDAC4)           // Primary mint
val AccentCyan = Color(0xFF70C8DC)           // Soft cyan
val AccentTeal = Color(0xFF60B8AC)           // Soft teal
val AccentIvory = Color(0xFFFFF8E8)          // Warm ivory
val AccentPeach = Color(0xFFFFD0C0)          // Soft peach
val AccentLavender = Color(0xFFD0C0F8)       // Soft lavender
val AccentSky = Color(0xFFC0E0F8)            // Soft sky blue

// Selected / Active States - Dark theme
val SelectedBackground = Color(0xFF2A4850)   // Dark mint-tinted background
val SelectedBorder = Color(0xFF7CDAC4)       // Mint border
val SelectedGlow = Color(0x407CDAC4)         // Mint glow with transparency

// Unselected / Inactive States - Dark theme
val UnselectedBackground = Color(0xFF243442) // Dark gray
val UnselectedText = Color(0xFF708090)       // Muted gray
val UnselectedBorder = Color(0xFF3A4E5E)     // Subtle border

// Status Colors
val SuccessGreen = Color(0xFF60C890)         // Soft green
val ErrorSoft = Color(0xFFE07070)            // Soft red
val WarningAmber = Color(0xFFE0C060)         // Soft amber
val InfoBlue = Color(0xFF70B0E0)             // Soft blue

// Switch & Toggle Colors - Dark theme
val SwitchTrackOn = Color(0xFF7CDAC4)        // Mint when on
val SwitchTrackOff = Color(0xFF3A4E5E)       // Dark gray when off
val SwitchThumb = Color(0xFFFFFFFF)          // White thumb

// Shadows & Overlays
val ShadowColor = Color(0x40000000)          // Dark shadow
val OverlayLight = Color(0x10FFFFFF)         // Subtle white overlay
val OverlayDark = Color(0x20000000)          // Subtle dark overlay

// Legacy compatibility
val PrimaryMintDarkLegacy = PrimaryMintDark
val OnPrimaryDark = OnPrimaryLight
val SurfaceDark = SurfaceVariant
val SurfaceVariantDark = SurfaceVariant
val SurfaceContainerDark = SurfaceContainer
val OnSurfaceWhite = TextPrimary
val OnSurfaceGray = TextSecondary
val OnSurfaceDim = TextTertiary
val ErrorRed = ErrorSoft
val SuccessGreenLegacy = SuccessGreen

// Pastel Chip Colors (for selections) - Richer tones
val PastelPink = Color(0xFFFFD8DE)
val PastelPeach = Color(0xFFFFE0D0)
val PastelMint = Color(0xFFD0EDE5)
val PastelLavender = Color(0xFFE0D8F8)
val PastelBlue = Color(0xFFD8E8F8)
val PastelYellow = Color(0xFFFFF0C8)

// Accent colors for backward compatibility
val AccentYellow = Color(0xFFFFE082)
val AccentBlue = Color(0xFF81D4FA)
val AccentPurple = Color(0xFFB39DDB)
val AccentOrange = Color(0xFFFFAB91)

// Legacy colors (kept for compatibility)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
val WarningOrange = WarningAmber
