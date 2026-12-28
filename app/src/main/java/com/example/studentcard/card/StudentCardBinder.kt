package com.example.studentcard.card
import android.widget.TextView
import com.example.studentcard.R
import com.example.studentcard.Student

class StudentCardBinder(private val findText: (Int) -> TextView) {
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
    }
}
