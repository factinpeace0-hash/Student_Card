package com.example.studentcard.card

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.TextView
import com.example.studentcard.R
import com.example.studentcard.Student
import com.example.studentcard.theme.ThemeColors
import kotlin.math.abs

class StudentCardBinder(
    private val findText: (Int) -> TextView,
    private val findCard: () -> View
) {
    private var colorIndex = 0
    private var touchX = 0f
    private var touchY = 0f
    private var isFlipping = false

    fun show(student: Student) {
        bindStudentDetails(student)

        val card = findCard()
        startAvatarAnimation(card.findViewById(R.id.studentAvatarIcon))
        card.background = cardBackground(colorIndex)
        card.cameraDistance = 12000 * card.resources.displayMetrics.density

        card.setOnClickListener {
            if (!isFlipping) {
                val direction = if (touchX < card.width / 2f) -1f else 1f
                flip(card, direction)
            }
        }

        // Handle taps at the card level while allowing ScrollView gestures to take over.
        val touchSlop = ViewConfiguration.get(card.context).scaledTouchSlop
        card.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touchX = event.x
                    touchY = event.y
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val isTap = abs(event.x - touchX) <= touchSlop &&
                        abs(event.y - touchY) <= touchSlop
                    if (isTap) view.performClick()
                    true
                }

                MotionEvent.ACTION_CANCEL -> true
                else -> true
            }
        }
    }

    private fun startAvatarAnimation(avatar: ImageView) {
        val floatAnimation = ObjectAnimator.ofFloat(avatar, View.TRANSLATION_Y, 0f, -dp(2).toFloat()).apply {
            duration = 1400L
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
        val pulseAnimation = ObjectAnimator.ofFloat(avatar, View.ALPHA, 0.86f, 1f).apply {
            duration = 1400L
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = LinearInterpolator()
        }

        avatar.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) {
                floatAnimation.start()
                pulseAnimation.start()
            }

            override fun onViewDetachedFromWindow(view: View) {
                floatAnimation.cancel()
                pulseAnimation.cancel()
            }
        })
        if (avatar.isAttachedToWindow) {
            floatAnimation.start()
            pulseAnimation.start()
        }
    }

    private fun bindStudentDetails(student: Student) {
        val initials = student.name.trim()
            .split(Regex("\\s+"))
            .filter(String::isNotEmpty)
            .take(2)
            .joinToString("") { it.first().uppercase() }

        findText(R.id.studentName).text = student.name
        findText(R.id.registrationNumber).text = student.registrationNumber
        findText(R.id.university).text = student.university
        findText(R.id.department).text = student.department
        findText(R.id.program).text = student.program
        findText(R.id.semester).text = student.semester
        findText(R.id.session).text = student.session
    }

    private fun flip(card: View, direction: Float) {
        isFlipping = true
        var colorChanged = false
        card.setLayerType(View.LAYER_TYPE_HARDWARE, null)

        ObjectAnimator.ofFloat(card, View.ROTATION_Y, 0f, direction * 180f).apply {
            duration = 560L
            interpolator = AccelerateDecelerateInterpolator()

            addUpdateListener {
                if (!colorChanged && abs(card.rotationY) >= 90f) {
                    colorChanged = true
                    colorIndex = (colorIndex + 1) % ThemeColors.cardGradients.size
                    card.background = cardBackground(colorIndex)
                    card.scaleX = -1f
                }
            }

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) = reset(card)
                override fun onAnimationCancel(animation: Animator) = reset(card)
            })
            start()
        }
    }

    private fun reset(card: View) {
        card.rotationY = 0f
        card.scaleX = 1f
        card.setLayerType(View.LAYER_TYPE_NONE, null)
        isFlipping = false
    }

    private fun cardBackground(index: Int) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        ThemeColors.cardGradients[index]
    ).apply {
        shape = GradientDrawable.RECTANGLE
        setStroke(dp(1), Color.argb(55, 255, 255, 255))
        cornerRadius = dp(22).toFloat()
    }

    private fun dp(value: Int): Int {
        val density = findCard().resources.displayMetrics.density
        return (value * density).toInt()
    }
}
