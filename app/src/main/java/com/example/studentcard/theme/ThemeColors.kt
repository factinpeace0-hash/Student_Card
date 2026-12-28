package com.example.studentcard.theme

import android.graphics.Color

object ThemeColors {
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
    // THEME PILL TRACK
    val lightTrack = Color.rgb(229, 233, 239)
    val darkTrack = Color.rgb(38, 51, 70)
    // THEME PILL THUMB
    val lightThumb = Color.WHITE
    val darkThumb = Color.rgb(57, 73, 96)
    // SUN AND MOON SIDE ICONS
    val lightSideIcon = Color.rgb(127, 139, 154)
    val darkSideIcon = Color.rgb(181, 194, 210)
    // STUDENT CARD GRADIENT THEMES
    val cardGradients = arrayOf(
        intArrayOf(Color.rgb(23, 43, 69), Color.rgb(49, 76, 105)),
        intArrayOf(Color.rgb(91, 39, 58), Color.rgb(143, 67, 83)),
        intArrayOf(35, 75, 67).map { it }.let { intArrayOf(Color.rgb(35, 75, 67), Color.rgb(67, 117, 99)) },
        intArrayOf(Color.rgb(57, 49, 91), Color.rgb(99, 83, 145)),
        intArrayOf(Color.rgb(31, 82, 96), Color.rgb(60, 126, 139))
    )
    // STUDENT CARD PILL AND TEXT COLORS
    val cardPill = Color.rgb(247, 244, 236)
    val cardPillText = Color.rgb(35, 49, 67)
    val cardPillMuted = Color.rgb(102, 113, 128)
    val cardLabel = Color.rgb(235, 220, 188)
    val cardValue = Color.WHITE
    // DARK EDIT FORM INPUTS
    val darkInput = Color.rgb(29, 41, 57)
    val darkHint = Color.rgb(145, 159, 178)
    // VALIDATION MESSAGE
    val error = Color.rgb(198, 40, 40)
}
