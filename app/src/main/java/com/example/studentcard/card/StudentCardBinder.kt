package com.example.studentcard.card

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import com.example.studentcard.R
import com.example.studentcard.Student
import com.example.studentcard.theme.ThemeColors

class StudentCardBinder(
    private val findText: (Int) -> TextView,
    private val findCard: () -> View
) {
    private var colorIndex = 0
    private var touchX = 0f
    private var isFlipping = false

    fun show(student: Student) {
        findText(R.id.studentInitials).text = student.name.trim().split(" ")
            .filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
        findText(R.id.studentName).text = student.name
        findText(R.id.registrationNumber).text = student.registrationNumber
        findText(R.id.university).text = student.university
        findText(R.id.department).text = student.department
        findText(R.id.program).text = student.program
        findText(R.id.semester).text = student.semester
        findText(R.id.session).text = student.session

        val card = findCard()
        card.background = cardBackground(colorIndex)
        card.cameraDistance = 10000 * card.resources.displayMetrics.density
        card.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) touchX = event.x
            false
        }
        card.setOnClickListener {
            if (!isFlipping) flip(card, if (touchX < card.width / 2f) -1f else 1f)
        }
    }

    private fun flip(card: View, direction: Float) {
        isFlipping = true
        var colorChanged = false
        ObjectAnimator.ofFloat(card, View.ROTATION_Y, 0f, direction * 180f).apply {
            duration = 440
            addUpdateListener {
                if (!colorChanged && kotlin.math.abs(card.rotationY) >= 90f) {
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
        isFlipping = false
    }

    private fun cardBackground(index: Int) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR, ThemeColors.cardGradients[index]
    ).apply {
        shape = GradientDrawable.RECTANGLE
        setStroke(dp(1), Color.argb(55, 255, 255, 255))
        cornerRadius = dp(22).toFloat()
    }

    private fun dp(value: Int) = (value * findCard().resources.displayMetrics.density).toInt()
}
