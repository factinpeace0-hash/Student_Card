package com.example.studentcard.editor
import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import com.example.studentcard.R
import com.example.studentcard.ThemeState
import com.example.studentcard.theme.ThemeColors

class EditorTheme(private val activity: Activity) {
    fun apply() {
        if (!ThemeState.isDark) return
        val root = activity.findViewById<View>(R.id.editRoot)
        root.setBackgroundColor(ThemeColors.darkPage)
        style(root)
    }
    private fun style(view: View) {
        when (view) {
            is EditText -> {
                view.setTextColor(ThemeColors.darkPrimary)
                view.setHintTextColor(ThemeColors.darkHint)
                view.background = GradientDrawable().apply {
                    setColor(ThemeColors.darkInput)
                    setStroke(dp(1), ThemeColors.darkBorder)
                    cornerRadius = dp(9).toFloat()
                }
            }
            is TextView -> {
                val name = if (view.id == View.NO_ID) "" else activity.resources.getResourceEntryName(view.id)
                when {
                    name.endsWith("Error") -> view.setTextColor(ThemeColors.error)
                    view.id == R.id.saveButton -> view.setTextColor(android.graphics.Color.WHITE)
                    view.textSize / activity.resources.displayMetrics.scaledDensity <= 11.5f ->
                        view.setTextColor(ThemeColors.darkMuted)
                    else -> view.setTextColor(ThemeColors.darkPrimary)
                }
            }
        }
        if (view is ViewGroup) for (i in 0 until view.childCount) style(view.getChildAt(i))
    }
    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()
}
