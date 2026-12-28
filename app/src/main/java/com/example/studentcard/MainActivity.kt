package com.example.studentcard
import android.content.Intent
import android.os.Bundle
import android.widget.*
import com.example.studentcard.card.StudentCardBinder
import com.example.studentcard.editor.EditorTheme
import com.example.studentcard.navigation.SettingsNavigator
import com.example.studentcard.theme.ThemeColors
import com.example.studentcard.theme.ThemeSwitchAnimator

class MainActivity : android.app.Activity() {
    private lateinit var student: Student
    private lateinit var theme: ThemeSwitchAnimator
    private lateinit var settings: SettingsNavigator
    private lateinit var card: StudentCardBinder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val settingsButton = findViewById<ImageButton>(R.id.menuButton)
        theme = ThemeSwitchAnimator(
            findViewById(R.id.mainRoot), findViewById(R.id.pageTitle),
            findViewById(R.id.portalLabel), findViewById(R.id.digitalIdentityLabel),
            findViewById(R.id.bottomHint), settingsButton,
            findViewById(R.id.themeSwitch), findViewById(R.id.themeThumb),
            findViewById(R.id.thumbIcon), findViewById(R.id.sunIcon),
            findViewById(R.id.moonIcon)
        ) { updateSystemBars(it) }
        settings = SettingsNavigator(this, settingsButton)
        card = StudentCardBinder { findViewById(it) }
        student = Student("Your Name", "Your Registration No.", "Your University",
            "Computer Science", "ADP Computer Science", "1st Semester", "2026 - 2028")

        theme.applyTheme(ThemeState.isDark)
        updateSystemBars(ThemeState.isDark)
        findViewById<FrameLayout>(R.id.themeSwitch).setOnClickListener {
            if (!theme.isAnimating) {
                val previous = ThemeState.isDark
                ThemeState.isDark = !previous
                theme.toggle(previous)
            }
        }
        settingsButton.setOnClickListener { settings.open(student) }
        card.show(student)
    }

    override fun onResume() {
        super.onResume()
        if (::settings.isInitialized) settings.onReturn()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SettingsNavigator.REQUEST_EDIT && resultCode == RESULT_OK && data != null) {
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
    }

    private fun updateSystemBars(dark: Boolean) {
        val page = if (dark) ThemeColors.darkPage else ThemeColors.lightPage
        window.statusBarColor = page
        window.navigationBarColor = page
        var flags = window.decorView.systemUiVisibility
        flags = if (dark) flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        else flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            flags = if (dark) flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            else flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
        window.decorView.systemUiVisibility = flags
    }
}
