package com.example.studentcard

import android.app.Activity
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Keeps screen content readable on phones and centered on wider displays.
 * The ScrollView remains responsible for short screens and landscape layouts.
 */
object ResponsiveLayout {

    fun apply(
        activity: Activity,
        scrollViewId: Int,
        contentId: Int,
        compactHeader: Boolean = false
    ) {
        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val scrollView = activity.findViewById<ScrollView>(scrollViewId)
        scrollView.isFillViewport = true

        val screenWidthDp = activity.resources.configuration.screenWidthDp
        val sideMarginDp = if (screenWidthDp < 360) 16 else 22
        val contentWidthDp = (screenWidthDp - sideMarginDp * 2).coerceAtMost(720)

        val content = activity.findViewById<LinearLayout>(contentId)
        content.layoutParams = FrameLayout.LayoutParams(
            dp(contentWidthDp),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        )
        content.setPadding(0, dp(22), 0, dp(22))

        if (compactHeader && screenWidthDp < 360) {
            val portal = activity.findViewById<FrameLayout>(R.id.portalButton)
            val portalLabel = activity.findViewById<TextView>(R.id.portalLabel)
            val portalArrow = activity.findViewById<ImageView>(R.id.portalArrow)
            val themeSwitch = activity.findViewById<FrameLayout>(R.id.themeSwitch)
            val settings = activity.findViewById<FrameLayout>(R.id.menuButton)

            portal.minimumWidth = dp(104)
            portal.setPadding(dp(8), portal.paddingTop, dp(8), portal.paddingBottom)
            portalLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            portalLabel.setPadding(
                portalLabel.paddingLeft,
                portalLabel.paddingTop,
                dp(14),
                portalLabel.paddingBottom
            )
            portalArrow.layoutParams = portalArrow.layoutParams.apply {
                width = dp(14)
            }
            (portal.layoutParams as LinearLayout.LayoutParams).marginEnd = dp(4)
            (settings.layoutParams as LinearLayout.LayoutParams).marginStart = dp(4)

            // Keep the theme switch's original width because its thumb travel uses that geometry.
            themeSwitch.requestLayout()
        }
    }
}
