package com.example.studentcard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.studentcard.editor.EditorTheme

class EditStudentActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student)
        ResponsiveLayout.apply(this, R.id.editRoot, R.id.editContent)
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

        val fields = listOf(
            name to findViewById<TextView>(R.id.nameError),
            registration to findViewById<TextView>(R.id.registrationError),
            university to findViewById<TextView>(R.id.universityError),
            department to findViewById<TextView>(R.id.departmentError),
            program to findViewById<TextView>(R.id.programError),
            semester to findViewById<TextView>(R.id.semesterError),
            session to findViewById<TextView>(R.id.sessionError)
        )

        fields.forEach { (input, error) ->
            input.addTextChangedListener(SimpleTextWatcher { error.visibility = TextView.GONE })
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            val values = fields.map { (input, error) ->
                val value = input.text.toString().trim()
                error.visibility = if (value.isEmpty()) TextView.VISIBLE else TextView.GONE
                value
            }
            if (values.any { it.isEmpty() }) return@setOnClickListener

            val result = Intent().apply {
                putExtra("name", values[0])
                putExtra("registrationNumber", values[1])
                putExtra("university", values[2])
                putExtra("department", values[3])
                putExtra("program", values[4])
                putExtra("semester", values[5])
                putExtra("session", values[6])
            }
            setResult(RESULT_OK, result)
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
