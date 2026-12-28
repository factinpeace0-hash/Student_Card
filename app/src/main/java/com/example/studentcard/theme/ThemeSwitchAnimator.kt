package com.example.studentcard.theme

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.example.studentcard.R

class ThemeSwitchAnimator(
    private val root: View,
    private val identity: TextView,
    private val portal: FrameLayout,
    private val portalLabel: TextView,
    private val portalArrow: ImageView,
    private val settingsButton: View,
    private val settingsIcon: ImageView,
    private val track: FrameLayout,
    private val thumb: FrameLayout,
    private val icon: ImageView,
    private val sun: ImageView,
    private val moon: ImageView,
    private val onThemeChanged: (Boolean) -> Unit
) {
    var isAnimating = false
        private set

    fun applyTheme(dark: Boolean) {
        applyColors(if (dark) 1f else 0f)
        val primary = if (dark) ThemeColors.darkPrimary else ThemeColors.lightPrimary
        settingsIcon.imageTintList = ColorStateList.valueOf(primary)
        icon.setImageResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun)
        icon.imageTintList = ColorStateList.valueOf(primary)
        thumb.translationX = if (dark) dp(48) else 0f
        track.contentDescription = if (dark) "Switch to light mode" else "Switch to dark mode"
    }

    fun snapThumb(dark: Boolean) {
        thumb.animate().translationX(if (dark) dp(48) else 0f).setDuration(130L).start()
    }

    fun toggle(wasDark: Boolean) {
        if (isAnimating) return
        val dark = !wasDark
        isAnimating = true
        var barsUpdated = wasDark

        val colors = ValueAnimator.ofFloat(if (dark) 0f else 1f, if (dark) 1f else 0f).apply {
            addUpdateListener {
                val progress = it.animatedValue as Float
                applyColors(progress)
                val crossedMidpoint = progress >= 0.5f
                if (crossedMidpoint != barsUpdated) {
                    barsUpdated = crossedMidpoint
                    onThemeChanged(crossedMidpoint)
                }
            }
        }
        val slide = ObjectAnimator.ofFloat(
            thumb, View.TRANSLATION_X, thumb.translationX, if (dark) dp(48) else 0f
        )
        val iconFade = ValueAnimator.ofFloat(0f, 1f).apply {
            var changed = false
            addUpdateListener {
                val progress = it.animatedValue as Float
                if (progress >= 0.5f && !changed) {
                    icon.setImageResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun)
                    changed = true
                }
                icon.alpha = if (progress < 0.5f) 1f - progress * 2f else (progress - 0.5f) * 2f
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

    private fun applyColors(progress: Float) {
        fun mix(light: Int, dark: Int) = ArgbEvaluator().evaluate(progress, light, dark) as Int

        root.setBackgroundColor(mix(ThemeColors.lightPage, ThemeColors.darkPage))
        identity.setTextColor(mix(ThemeColors.lightMuted, ThemeColors.darkMuted))

        val border = mix(ThemeColors.lightBorder, ThemeColors.darkBorder)
        val primary = ColorStateList.valueOf(mix(ThemeColors.lightPrimary, ThemeColors.darkPrimary))
        val trackColor = mix(ThemeColors.lightTrack, ThemeColors.darkTrack)

        portal.background = shape(trackColor, border, dp(24))
        portalLabel.setTextColor(primary)
        portalArrow.imageTintList = primary
        settingsButton.background = shape(
            mix(ThemeColors.lightSurface, ThemeColors.darkSurface), border, dp(24)
        )
        settingsIcon.imageTintList = primary
        track.background = shape(trackColor, border, dp(24))
        thumb.background = shape(
            mix(ThemeColors.lightThumb, ThemeColors.darkThumb), border, dp(20)
        )

        val sideTint = ColorStateList.valueOf(mix(ThemeColors.lightSideIcon, ThemeColors.darkSideIcon))
        sun.imageTintList = sideTint
        moon.imageTintList = sideTint
    }

    private fun shape(fill: Int, border: Int, radius: Float) = GradientDrawable().apply {
        setColor(fill)
        setStroke(dp(1).toInt(), border)
        cornerRadius = radius
    }

    private fun dp(value: Int) = value * root.resources.displayMetrics.density
}
