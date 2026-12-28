package com.example.studentcard

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.example.studentcard.card.StudentCardBinder
import com.example.studentcard.navigation.SettingsNavigator
import com.example.studentcard.theme.ThemeColors
import com.example.studentcard.theme.ThemeSwitchAnimator
import kotlin.math.abs

class MainActivity : android.app.Activity() {
    private lateinit var student: Student
    private lateinit var theme: ThemeSwitchAnimator
    private lateinit var settings: SettingsNavigator
    private lateinit var card: StudentCardBinder
    private var swipeStartX = 0f
    private var swipeStartThumbX = 0f
    private var swipeMoved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val settingsButton = findViewById<FrameLayout>(R.id.menuButton)
        val settingsIcon = findViewById<ImageView>(R.id.settingsIcon)
        val themeSwitch = findViewById<FrameLayout>(R.id.themeSwitch)
        val themeThumb = findViewById<FrameLayout>(R.id.themeThumb)
        val portalButton = findViewById<FrameLayout>(R.id.portalButton)
        val portalMenu = findViewById<LinearLayout>(R.id.portalMenu)
        val portalArrow = findViewById<ImageView>(R.id.portalArrow)

        theme = ThemeSwitchAnimator(
            findViewById(R.id.mainRoot), findViewById(R.id.portalLabel),
            findViewById(R.id.digitalIdentityLabel), settingsButton, settingsIcon,
            themeSwitch, themeThumb, findViewById(R.id.thumbIcon),
            findViewById(R.id.sunIcon), findViewById(R.id.moonIcon)
        ) { updateSystemBars(it) }

        portalButton.setOnClickListener {
            val expand = portalMenu.visibility != View.VISIBLE
            portalMenu.animate().cancel()
            portalArrow.animate().cancel()

            if (expand) {
                portalMenu.visibility = View.VISIBLE
                portalMenu.alpha = 0f
                portalMenu.translationY = -dp(6)
                portalMenu.animate().alpha(1f).translationY(0f).setDuration(180).start()
            } else {
                portalMenu.animate().alpha(0f).translationY(-dp(6)).setDuration(140)
                    .withEndAction { portalMenu.visibility = View.GONE }
                    .start()
            }
            portalArrow.animate().rotation(if (expand) 180f else 0f).setDuration(180).start()
        }

        settings = SettingsNavigator(this, settingsIcon)
        card = StudentCardBinder({ findViewById(it) }) { findViewById(R.id.studentCard) }
        student = Student(
            "Haseeb Gondal", "007", "UCP", "Computer Science",
            "ADP Computer Science", "3rd Semester", "2025-27"
        )

        theme.applyTheme(ThemeState.isDark)
        updateSystemBars(ThemeState.isDark)

        val swipeListener = View.OnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    swipeStartX = event.rawX
                    swipeStartThumbX = themeThumb.translationX
                    swipeMoved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val distance = event.rawX - swipeStartX
                    if (abs(distance) > dp(8)) swipeMoved = true
                    if (swipeMoved) {
                        themeThumb.translationX =
                            (swipeStartThumbX + distance).coerceIn(0f, dp(48))
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (swipeMoved) {
                        val shouldBeDark = themeThumb.translationX >= dp(24)
                        if (shouldBeDark != ThemeState.isDark) toggleTheme()
                        else theme.snapThumb(ThemeState.isDark)
                    } else {
                        toggleTheme()
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    theme.snapThumb(ThemeState.isDark)
                    true
                }
                else -> false
            }
        }

        themeSwitch.setOnTouchListener(swipeListener)
        themeThumb.setOnTouchListener(swipeListener)
        settingsButton.setOnClickListener { settings.open(student) }
        card.show(student)
    }

    private fun toggleTheme() {
        if (theme.isAnimating) return
        val previous = ThemeState.isDark
        ThemeState.isDark = !previous
        theme.toggle(previous)
    }

    private fun dp(value: Int): Float = value * resources.displayMetrics.density

    override fun onResume() {
        super.onResume()
        if (::settings.isInitialized) settings.onReturn()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != SettingsNavigator.REQUEST_EDIT || resultCode != RESULT_OK || data == null) return

        student = Student(
            data.getStringExtra("name") ?: student.name,
            data.getStringExtra("registrationNumber") ?: student.registrationNumber,
            data.getStringExtra("university") ?: student.university,
            data.getStringExtra("department") ?: student.department,
            data.getStringExtra("program") ?: student.program,
            data.getStringExtra("semester") ?: student.semester,
            data.getStringExtra("session") ?: student.session
        )
        card.show(student)
        Toast.makeText(this, R.string.student_updated, Toast.LENGTH_SHORT).show()
    }

    private fun updateSystemBars(dark: Boolean) {
        val page = if (dark) ThemeColors.darkPage else ThemeColors.lightPage
        window.statusBarColor = page
        window.navigationBarColor = page

        val lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            if (Build.VERSION.SDK_INT >= 26) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
        window.decorView.systemUiVisibility = if (dark) {
            window.decorView.systemUiVisibility and lightFlags.inv()
        } else {
            window.decorView.systemUiVisibility or lightFlags
        }
    }
}
