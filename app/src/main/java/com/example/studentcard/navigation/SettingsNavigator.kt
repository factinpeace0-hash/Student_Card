package com.example.studentcard.navigation

import android.app.Activity
import android.content.Intent
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import com.example.studentcard.EditStudentActivity
import com.example.studentcard.R
import com.example.studentcard.Student

class SettingsNavigator(private val activity: Activity, private val gearIcon: ImageView) {
    private var opening = false

    fun open(student: Student) {
        if (opening) return
        opening = true
        gearIcon.isEnabled = false
        gearIcon.animate().rotationBy(75f).setDuration(220L)
            .setInterpolator(DecelerateInterpolator()).withEndAction {
                val intent = Intent(activity, EditStudentActivity::class.java).apply {
                    putExtra("name", student.name)
                    putExtra("registrationNumber", student.registrationNumber)
                    putExtra("university", student.university)
                    putExtra("department", student.department)
                    putExtra("program", student.program)
                    putExtra("semester", student.semester)
                    putExtra("session", student.session)
                }
                activity.startActivityForResult(intent, REQUEST_EDIT)
                activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }.start()
    }

    fun onReturn() {
        if (!opening) return
        opening = false
        gearIcon.isEnabled = true
        gearIcon.animate().rotation(0f).setDuration(150L).start()
    }

    companion object { const val REQUEST_EDIT = 1 }
}
