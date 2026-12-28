package com.example.studentcard

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class EditStudentActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student)
        applyEditorTheme()

        val name = findViewById<EditText>(R.id.nameInput)
        val registration = findViewById<EditText>(R.id.registrationInput)
        val university = findViewById<EditText>(R.id.universityInput)
        val department = findViewById<EditText>(R.id.departmentInput)
        val program = findViewById<EditText>(R.id.programInput)
        val semester = findViewById<EditText>(R.id.semesterInput)
        val session = findViewById<EditText>(R.id.sessionInput)

        name.setText(intent.getStringExtra("name"))
        registration.setText(intent.getStringExtra("registrationNumber"))
        university.setText(intent.getStringExtra("university"))
        department.setText(intent.getStringExtra("department"))
        program.setText(intent.getStringExtra("program"))
        semester.setText(intent.getStringExtra("semester"))
        session.setText(intent.getStringExtra("session"))

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            val fields = listOf(
                Pair(name, findViewById<TextView>(R.id.nameError)),
                Pair(registration, findViewById<TextView>(R.id.registrationError)),
                Pair(university, findViewById<TextView>(R.id.universityError)),
                Pair(department, findViewById<TextView>(R.id.departmentError)),
                Pair(program, findViewById<TextView>(R.id.programError)),
                Pair(semester, findViewById<TextView>(R.id.semesterError)),
                Pair(session, findViewById<TextView>(R.id.sessionError))
            )

            var hasError = false

            for ((input, errorText) in fields) {
                if (input.text.toString().trim().isEmpty()) {
                    errorText.visibility = TextView.VISIBLE
                    hasError = true
                } else {
                    errorText.visibility = TextView.GONE
                }
            }

            if (hasError) return@setOnClickListener

            val result = android.content.Intent()
            result.putExtra("name", name.text.toString().trim())
            result.putExtra("registrationNumber", registration.text.toString().trim())
            result.putExtra("university", university.text.toString().trim())
            result.putExtra("department", department.text.toString().trim())
            result.putExtra("program", program.text.toString().trim())
            result.putExtra("semester", semester.text.toString().trim())
            result.putExtra("session", session.text.toString().trim())

            setResult(RESULT_OK, result)
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        name.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.nameError).visibility = TextView.GONE
        })
        registration.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.registrationError).visibility = TextView.GONE
        })
        university.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.universityError).visibility = TextView.GONE
        })
        department.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.departmentError).visibility = TextView.GONE
        })
        program.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.programError).visibility = TextView.GONE
        })
        semester.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.semesterError).visibility = TextView.GONE
        })
        session.addTextChangedListener(SimpleTextWatcher {
            findViewById<TextView>(R.id.sessionError).visibility = TextView.GONE
        })
    }

    private fun applyEditorTheme() {
        if (!ThemeState.isDark) return

        val root = findViewById<View>(R.id.editRoot)
        root.setBackgroundColor(Color.rgb(17, 24, 35))
        styleEditorViews(root)
    }

    private fun styleEditorViews(view: View) {
        when (view) {
            is EditText -> {
                view.setTextColor(Color.rgb(239, 243, 249))
                view.setHintTextColor(Color.rgb(145, 159, 178))
                view.background = GradientDrawable().apply {
                    setColor(Color.rgb(29, 41, 57))
                    setStroke(dp(1).toInt(), Color.rgb(58, 73, 94))
                    cornerRadius = dp(9)
                }
            }
            is TextView -> {
                val resourceName = if (view.id == View.NO_ID) "" else {
                    resources.getResourceEntryName(view.id)
                }
                when {
                    resourceName.endsWith("Error") ->
                        view.setTextColor(Color.rgb(198, 40, 40))
                    view.id == R.id.saveButton ->
                        view.setTextColor(Color.WHITE)
                    view.textSize / resources.displayMetrics.scaledDensity <= 11.5f ->
                        view.setTextColor(Color.rgb(163, 176, 194))
                    else ->
                        view.setTextColor(Color.rgb(239, 243, 249))
                }
            }
        }

        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                styleEditorViews(view.getChildAt(index))
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    private fun dp(value: Int): Float =
        value * resources.displayMetrics.density
}
