package com.example.studentcard

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class EditStudentActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student)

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

            if (hasError) {
                return@setOnClickListener
            }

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
}
