package com.example.studentcard.theme

import android.graphics.Color

object ThemeColors {
    // Single source of truth for app-wide theme and card colors.
    // PAGE BACKGROUNDS
    val lightPage = Color.rgb(244, 242, 237)
    val darkPage = Color.rgb(17, 24, 35)

    // PRIMARY TEXT
    val lightPrimary = Color.rgb(23, 43, 69)
    val darkPrimary = Color.rgb(239, 243, 249)

    // MUTED TEXT
    val lightMuted = Color.rgb(104, 117, 134)
    val darkMuted = Color.rgb(163, 176, 194)

    // SETTINGS BUTTON
    val lightSurface = Color.WHITE
    val darkSurface = Color.rgb(38, 50, 67)
    val lightBorder = Color.rgb(217, 222, 229)
    val darkBorder = Color.rgb(58, 73, 94)

    // THEME SWITCH AND STUDENT PORTAL PILL
    val lightTrack = Color.rgb(229, 233, 239)
    val darkTrack = Color.rgb(38, 51, 70)
    val lightThumb = Color.WHITE
    val darkThumb = Color.rgb(57, 73, 96)
    val lightSideIcon = Color.rgb(127, 139, 154)
    val darkSideIcon = Color.rgb(181, 194, 210)

    // STUDENT CARD GRADIENT PALETTES (cycled on every card flip)
    val cardGradients = arrayOf(
        intArrayOf(Color.rgb(25, 48, 78), Color.rgb(66, 105, 151)),  // Midnight blue
        intArrayOf(Color.rgb(65, 39, 70), Color.rgb(125, 72, 117)), // Plum
        intArrayOf(Color.rgb(27, 66, 59), Color.rgb(58, 132, 105)), // Forest green
        intArrayOf(Color.rgb(31, 67, 82), Color.rgb(62, 135, 157)), // Deep teal
        intArrayOf(Color.rgb(65, 43, 49), Color.rgb(137, 77, 87))   // Burgundy
    )

    // STUDENT CARD PROFILE PILL
    val cardPill = Color.rgb(247, 244, 236)
    val cardPillText = Color.rgb(30, 43, 61)
    val cardPillMuted = Color.rgb(91, 105, 122)

    // STUDENT CARD DETAILS
    val cardLabel = Color.rgb(244, 218, 169)
    val cardValue = Color.WHITE
    val cardAccent = Color.rgb(224, 190, 119)

    // DARK EDIT FORM INPUTS
    val darkInput = Color.rgb(29, 41, 57)
    val darkHint = Color.rgb(145, 159, 178)

    // VALIDATION MESSAGE
    val error = Color.rgb(198, 40, 40)
}
