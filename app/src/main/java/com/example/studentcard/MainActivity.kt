package com.example.studentcard

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : android.app.Activity() {

    private lateinit var student: Student
    private lateinit var rootView: ScrollView
    private lateinit var pageTitle: TextView
    private lateinit var portalLabel: TextView
    private lateinit var identityLabel: TextView
    private lateinit var bottomHint: TextView
    private lateinit var settingsButton: ImageButton
    private lateinit var themeSwitch: FrameLayout
    private lateinit var themeThumb: FrameLayout
    private lateinit var thumbIcon: ImageView
    private lateinit var sunIcon: ImageView
    private lateinit var moonIcon: ImageView

    private var themeAnimationRunning = false
    private var openingEditor = false

    private val lightPage = Color.rgb(244, 242, 237)
    private val darkPage = Color.rgb(17, 24, 35)
    private val lightPrimary = Color.rgb(23, 43, 69)
    private val darkPrimary = Color.rgb(239, 243, 249)
    private val lightMuted = Color.rgb(104, 117, 134)
    private val darkMuted = Color.rgb(163, 176, 194)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rootView = findViewById(R.id.mainRoot)
        pageTitle = findViewById(R.id.pageTitle)
        portalLabel = findViewById(R.id.portalLabel)
        identityLabel = findViewById(R.id.digitalIdentityLabel)
        bottomHint = findViewById(R.id.bottomHint)
        settingsButton = findViewById(R.id.menuButton)
        themeSwitch = findViewById(R.id.themeSwitch)
        themeThumb = findViewById(R.id.themeThumb)
        thumbIcon = findViewById(R.id.thumbIcon)
        sunIcon = findViewById(R.id.sunIcon)
        moonIcon = findViewById(R.id.moonIcon)

        student = Student(
            "Your Name",
            "Your Registration No.",
            "Your University",
            "Computer Science",
            "ADP Computer Science",
            "1st Semester",
            "2026 - 2028"
        )

        applyThemeColors(ThemeState.isDark)
        themeSwitch.setOnClickListener { toggleTheme() }

        settingsButton.setOnClickListener {
            if (openingEditor) return@setOnClickListener

            openingEditor = true
            settingsButton.isEnabled = false
            settingsButton.animate()
                .rotationBy(75f)
                .setDuration(260L)
                .setInterpolator(DecelerateInterpolator())
                .withEndAction {
                    val intent = Intent(this, EditStudentActivity::class.java)
                    intent.putExtra("name", student.name)
                    intent.putExtra("registrationNumber", student.registrationNumber)
                    intent.putExtra("university", student.university)
                    intent.putExtra("department", student.department)
                    intent.putExtra("program", student.program)
                    intent.putExtra("semester", student.semester)
                    intent.putExtra("session", student.session)
                    startActivityForResult(intent, 1)
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                }
                .start()
        }

        showStudentDetails()
    }

    override fun onResume() {
        super.onResume()
        if (openingEditor && ::settingsButton.isInitialized) {
            openingEditor = false
            settingsButton.isEnabled = true
            settingsButton.animate().rotation(0f).setDuration(180L).start()
        }
    }

    private fun toggleTheme() {
        if (themeAnimationRunning) return

        val dark = !ThemeState.isDark
        ThemeState.isDark = dark
        themeAnimationRunning = true

        val from = if (dark) 0f else 1f
        val to = if (dark) 1f else 0f
        val colorAnimator = ValueAnimator.ofFloat(from, to).apply {
            addUpdateListener { animation ->
                val amount = animation.animatedValue as Float
                rootView.setBackgroundColor(blend(lightPage, darkPage, amount))
                pageTitle.setTextColor(blend(lightPrimary, darkPrimary, amount))
                portalLabel.setTextColor(blend(lightMuted, darkMuted, amount))
                identityLabel.setTextColor(blend(lightMuted, darkMuted, amount))
                bottomHint.setTextColor(blend(lightMuted, darkMuted, amount))

                settingsButton.background = roundedDrawable(
                    blend(Color.WHITE, Color.rgb(38, 50, 67), amount),
                    blend(Color.rgb(217, 222, 229), Color.rgb(58, 73, 94), amount),
                    dp(12)
                )
                settingsButton.imageTintList = ColorStateList.valueOf(
                    blend(lightPrimary, darkPrimary, amount)
                )

                themeSwitch.background = roundedDrawable(
                    blend(Color.rgb(229, 233, 239), Color.rgb(38, 51, 70), amount),
                    blend(Color.rgb(211, 218, 227), Color.rgb(59, 75, 96), amount),
                    dp(26)
                )
                themeThumb.background = roundedDrawable(
                    blend(Color.WHITE, Color.rgb(57, 73, 96), amount),
                    blend(Color.rgb(218, 224, 232), Color.rgb(83, 101, 126), amount),
                    dp(24)
                )
                val iconColor = blend(lightPrimary, Color.WHITE, amount)
                thumbIcon.imageTintList = ColorStateList.valueOf(iconColor)
                sunIcon.imageTintList = ColorStateList.valueOf(
                    blend(Color.rgb(127, 139, 154), Color.rgb(181, 194, 210), amount)
                )
                moonIcon.imageTintList = sunIcon.imageTintList

                window.statusBarColor = blend(lightPage, darkPage, amount)
                window.navigationBarColor = blend(lightPage, darkPage, amount)
                updateSystemBarIcons(amount < 0.5f)
            }
        }

        val thumbDistance = dp(64)
        val thumbAnimator = ObjectAnimator.ofFloat(
            themeThumb,
            View.TRANSLATION_X,
            if (dark) 0f else thumbDistance,
            if (dark) thumbDistance else 0f
        )

        val iconAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            var iconChanged = false
            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float
                if (progress >= 0.5f && !iconChanged) {
                    thumbIcon.setImageResource(
                        if (dark) R.drawable.ic_moon else R.drawable.ic_sun
                    )
                    iconChanged = true
                }
                thumbIcon.alpha = if (progress < 0.5f) {
                    1f - (progress * 2f)
                } else {
                    (progress - 0.5f) * 2f
                }
            }
        }

        val thumbMorph = ObjectAnimator.ofPropertyValuesHolder(
            themeThumb,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 0.95f, 1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 0.95f, 1f)
        )

        AnimatorSet().apply {
            playTogether(colorAnimator, thumbAnimator, iconAnimator, thumbMorph)
            duration = 650L
            interpolator = AccelerateDecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    applyThemeColors(dark)
                    themeThumb.scaleX = 1f
                    themeThumb.scaleY = 1f
                    thumbIcon.alpha = 1f
                    themeAnimationRunning = false
                }
            })
            start()
        }
    }

    private fun applyThemeColors(dark: Boolean) {
        val page = if (dark) darkPage else lightPage
        val primary = if (dark) darkPrimary else lightPrimary
        val muted = if (dark) darkMuted else lightMuted
        val surface = if (dark) Color.rgb(38, 50, 67) else Color.WHITE
        val border = if (dark) Color.rgb(58, 73, 94) else Color.rgb(217, 222, 229)
        val track = if (dark) Color.rgb(38, 51, 70) else Color.rgb(229, 233, 239)
        val thumb = if (dark) Color.rgb(57, 73, 96) else Color.WHITE

        rootView.setBackgroundColor(page)
        pageTitle.setTextColor(primary)
        portalLabel.setTextColor(muted)
        identityLabel.setTextColor(muted)
        bottomHint.setTextColor(muted)
        settingsButton.background = roundedDrawable(surface, border, dp(12))
        settingsButton.imageTintList = ColorStateList.valueOf(primary)

        themeSwitch.background = roundedDrawable(track, border, dp(26))
        themeThumb.background = roundedDrawable(thumb, border, dp(24))
        themeThumb.translationX = if (dark) dp(64) else 0f
        thumbIcon.setImageResource(if (dark) R.drawable.ic_moon else R.drawable.ic_sun)
        thumbIcon.imageTintList = ColorStateList.valueOf(primary)
        thumbIcon.alpha = 1f
        sunIcon.imageTintList = ColorStateList.valueOf(muted)
        moonIcon.imageTintList = ColorStateList.valueOf(muted)
        themeSwitch.contentDescription =
            if (dark) "Switch to light mode" else "Switch to dark mode"

        window.statusBarColor = page
        window.navigationBarColor = page
        updateSystemBarIcons(!dark)
    }

    private fun updateSystemBarIcons(lightIcons: Boolean) {
        var flags = window.decorView.systemUiVisibility
        flags = if (lightIcons) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            flags = if (lightIcons) {
                flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            } else {
                flags and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            }
        }
        window.decorView.systemUiVisibility = flags
    }

    private fun showStudentDetails() {
        findViewById<TextView>(R.id.studentInitials).text =
            student.name.trim().split(" ").filter { it.isNotEmpty() }
                .take(2).joinToString("") { it.first().uppercase() }

        findViewById<TextView>(R.id.studentName).text = student.name
        findViewById<TextView>(R.id.registrationNumber).text = student.registrationNumber
        findViewById<TextView>(R.id.university).text = student.university
        findViewById<TextView>(R.id.department).text = student.department
        findViewById<TextView>(R.id.program).text = student.program
        findViewById<TextView>(R.id.semester).text = student.semester
        findViewById<TextView>(R.id.session).text = student.session
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            student = Student(
                data.getStringExtra("name") ?: student.name,
                data.getStringExtra("registrationNumber") ?: student.registrationNumber,
                data.getStringExtra("university") ?: student.university,
                data.getStringExtra("department") ?: student.department,
                data.getStringExtra("program") ?: student.program,
                data.getStringExtra("semester") ?: student.semester,
                data.getStringExtra("session") ?: student.session
            )

            showStudentDetails()
            Toast.makeText(this, "Student card updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun blend(start: Int, end: Int, amount: Float): Int {
        return ArgbEvaluator().evaluate(amount, start, end) as Int
    }

    private fun roundedDrawable(fill: Int, stroke: Int, radius: Float) =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            setStroke(dp(1).toInt(), stroke)
            cornerRadius = radius
        }

    private fun dp(value: Int): Float =
        value * resources.displayMetrics.density
}
