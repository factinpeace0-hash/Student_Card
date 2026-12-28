package com.example.studentcard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var student: Student

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        student = Student(
            "Your Name",
            "Your Registration No.",
            "Your University",
            "Computer Science",
            "ADP Computer Science",
            "1st Semester",
            "2026 - 2028"
        )

        findViewById<Button>(R.id.menuButton).setOnClickListener {
            val intent = Intent(this, EditStudentActivity::class.java)
            intent.putExtra("name", student.name)
            intent.putExtra("registrationNumber", student.registrationNumber)
            intent.putExtra("university", student.university)
            intent.putExtra("department", student.department)
            intent.putExtra("program", student.program)
            intent.putExtra("semester", student.semester)
            intent.putExtra("session", student.session)
            startActivityForResult(intent, 1)
        }

        showStudentDetails()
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
}
