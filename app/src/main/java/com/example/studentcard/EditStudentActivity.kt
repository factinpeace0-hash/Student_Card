package com.example.studentcard
import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.studentcard.editor.EditorTheme

class EditStudentActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student)
        EditorTheme(this).apply()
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

        val fields = listOf(name to R.id.nameError, registration to R.id.registrationError,
            university to R.id.universityError, department to R.id.departmentError,
            program to R.id.programError, semester to R.id.semesterError, session to R.id.sessionError)
        findViewById<Button>(R.id.saveButton).setOnClickListener {
            var invalid = false
            fields.forEach { (input, errorId) ->
                val error = findViewById<TextView>(errorId)
                error.visibility = if (input.text.toString().trim().isEmpty()) {
                    invalid = true; TextView.VISIBLE
                } else TextView.GONE
            }
            if (invalid) return@setOnClickListener
            val result = android.content.Intent().apply {
                putExtra("name", name.text.toString().trim())
                putExtra("registrationNumber", registration.text.toString().trim())
                putExtra("university", university.text.toString().trim())
                putExtra("department", department.text.toString().trim())
                putExtra("program", program.text.toString().trim())
                putExtra("semester", semester.text.toString().trim())
                putExtra("session", session.text.toString().trim())
            }
            setResult(RESULT_OK, result); finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
        fields.forEach { (input, errorId) ->
            input.addTextChangedListener(SimpleTextWatcher {
                findViewById<TextView>(errorId).visibility = TextView.GONE
            })
        }
    }
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
