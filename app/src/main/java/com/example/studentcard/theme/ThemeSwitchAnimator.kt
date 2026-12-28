package com.example.studentcard.theme

import com.example.studentcard.R

import android.animation.*
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*

class ThemeSwitchAnimator(
    private val root: View, private val title: TextView, private val portal: TextView,
    private val identity: TextView, private val settingsButton: View,
    private val settingsIcon: ImageView, private val track: FrameLayout,
    private val thumb: FrameLayout, private val icon: ImageView,
    private val sun: ImageView, private val moon: ImageView,
    private val onThemeChanged: (Boolean) -> Unit
) {
    var isAnimating = false
        private set

    fun applyTheme(dark: Boolean) {
        val page = if (dark) ThemeColors.darkPage else ThemeColors.lightPage
        val primary = if (dark) ThemeColors.darkPrimary else ThemeColors.lightPrimary
        val muted = if (dark) ThemeColors.darkMuted else ThemeColors.lightMuted
        root.setBackgroundColor(page)
        title.setTextColor(primary)
        portal.setTextColor(muted)
        identity.setTextColor(muted)
        settingsButton.background = shape(
            if (dark) ThemeColors.darkSurface else ThemeColors.lightSurface,
            if (dark) ThemeColors.darkBorder else ThemeColors.lightBorder, dp(24)
        )
        settingsIcon.imageTintList = ColorStateList.valueOf(primary)
        track.background = shape(
            if (dark) ThemeColors.darkTrack else ThemeColors.lightTrack,
            if (dark) ThemeColors.darkBorder else ThemeColors.lightBorder, dp(24)
        )
        thumb.background = shape(
            if (dark) ThemeColors.darkThumb else ThemeColors.lightThumb,
            if (dark) ThemeColors.darkBorder else ThemeColors.lightBorder, dp(20)
        )
        thumb.translationX = if (dark) dp(48) else 0f
        icon.setImageResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun)
        icon.imageTintList = ColorStateList.valueOf(primary)
        sun.imageTintList = ColorStateList.valueOf(muted)
        moon.imageTintList = ColorStateList.valueOf(muted)
        track.contentDescription = if (dark) "Switch to light mode" else "Switch to dark mode"
    }

    fun snapThumb(dark: Boolean) {
        thumb.animate().translationX(if (dark) dp(48) else 0f).setDuration(130L).start()
    }

    fun toggle(wasDark: Boolean) {
        if (isAnimating) return
        val dark = !wasDark
        isAnimating = true
        val from = if (dark) 0f else 1f
        val to = if (dark) 1f else 0f
        val colors = ValueAnimator.ofFloat(from, to).apply {
            addUpdateListener {
                val p = it.animatedValue as Float
                root.setBackgroundColor(blend(ThemeColors.lightPage, ThemeColors.darkPage, p))
                title.setTextColor(blend(ThemeColors.lightPrimary, ThemeColors.darkPrimary, p))
                portal.setTextColor(blend(ThemeColors.lightMuted, ThemeColors.darkMuted, p))
                identity.setTextColor(blend(ThemeColors.lightMuted, ThemeColors.darkMuted, p))
                settingsButton.background = shape(
                    blend(ThemeColors.lightSurface, ThemeColors.darkSurface, p),
                    blend(ThemeColors.lightBorder, ThemeColors.darkBorder, p), dp(24)
                )
                settingsIcon.imageTintList = ColorStateList.valueOf(
                    blend(ThemeColors.lightPrimary, ThemeColors.darkPrimary, p))
                track.background = shape(
                    blend(ThemeColors.lightTrack, ThemeColors.darkTrack, p),
                    blend(ThemeColors.lightBorder, ThemeColors.darkBorder, p), dp(24)
                )
                thumb.background = shape(
                    blend(ThemeColors.lightThumb, ThemeColors.darkThumb, p),
                    blend(ThemeColors.lightBorder, ThemeColors.darkBorder, p), dp(20)
                )
                val side = ColorStateList.valueOf(
                    blend(ThemeColors.lightSideIcon, ThemeColors.darkSideIcon, p))
                sun.imageTintList = side
                moon.imageTintList = side
                onThemeChanged(p >= 0.5f)
            }
        }
        val targetX = if (dark) dp(48) else 0f
        val slide = ObjectAnimator.ofFloat(thumb, View.TRANSLATION_X, thumb.translationX, targetX)
        val iconFade = ValueAnimator.ofFloat(0f, 1f).apply {
            var changed = false
            addUpdateListener {
                val p = it.animatedValue as Float
                if (p >= 0.5f && !changed) {
                    icon.setImageResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun)
                    changed = true
                }
                icon.alpha = if (p < 0.5f) 1f - p * 2f else (p - 0.5f) * 2f
            }
        }
        val morph = ObjectAnimator.ofPropertyValuesHolder(
            thumb,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 0.96f, 1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 0.96f, 1f)
        )
        AnimatorSet().apply {
            playTogether(colors, slide, iconFade, morph)
            duration = 260L
            interpolator = AccelerateDecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    applyTheme(dark)
                    thumb.scaleX = 1f
                    thumb.scaleY = 1f
                    icon.alpha = 1f
                    isAnimating = false
                }
            })
            start()
        }
    }

    private fun blend(a: Int, b: Int, p: Float): Int = ArgbEvaluator().evaluate(p, a, b) as Int
    private fun shape(fill: Int, border: Int, radius: Float) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(fill)
        setStroke(dp(1).toInt(), border)
        cornerRadius = radius
    }
    private fun dp(value: Int): Float = value * root.resources.displayMetrics.density
}
