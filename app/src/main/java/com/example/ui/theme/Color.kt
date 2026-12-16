package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Exact Reference Theme Palette
val SagePrimary = Color(0xFF6D9773)        // Primary / Buttons
val ForestDark = Color(0xFF0C3B2E)         // Primary Dark / App bars / Cards / Headers / Text on light
val AmberSecondary = Color(0xFFB46617)     // Accent / Secondary
val GoldenHighlight = Color(0xFFFFBA00)    // Highlight / Badges / Stars / Active icons
val MintBackground = Color(0xFFEAF6EF)     // Screen background (very light mint)
val PureWhite = Color(0xFFFFFFFF)          // Surface / bottom sheets / white cards
val TextOnDark = Color(0xFFFFFFFF)         // Text on dark green

// Supporting Tints (derived from the exact reference palette)
val TextMutedOnLight = Color(0xFF3E5E52)
val SoftMintElevated = Color(0xFFD9EDE1)
val SoftMintBorder = Color(0xFFCDE2D5)
val SoftGoldSurface = Color(0xFFFFF4D1)
val SoftAmberSurface = Color(0xFFF8EBDF)

// Night Mode Tokens
val DarkForestBg = Color(0xFF07251D)
val DarkForestElevated = Color(0xFF134E3E)
val DarkForestBorder = Color(0xFF1D5E4B)
val DarkMintText = Color(0xFFEAF6EF)
val DarkMutedMintText = Color(0xFFA9C9BA)
val DarkErrorColor = Color(0xFFE57373)

// Semantic Status Colors
val StatusSynced = SagePrimary
val StatusPending = AmberSecondary
val StatusConflict = Color(0xFFC64747)
val StatusInfo = ForestDark
