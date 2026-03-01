package com.ictu.gradecalculator.util

import android.content.Context
import android.graphics.drawable.GradientDrawable
import androidx.core.content.ContextCompat
import com.ictu.gradecalculator.R

object GradeBadgeHelper {

    fun getGradeBgColor(context: Context, grade: String): Int {
        return when {
            grade.startsWith("A") -> ContextCompat.getColor(context, R.color.grade_a_bg)
            grade.startsWith("B") -> ContextCompat.getColor(context, R.color.grade_b_bg)
            grade.startsWith("C") -> ContextCompat.getColor(context, R.color.grade_c_bg)
            grade.startsWith("D") -> ContextCompat.getColor(context, R.color.grade_d_bg)
            else -> ContextCompat.getColor(context, R.color.grade_f_bg)
        }
    }

    fun getGradeTextColor(context: Context, grade: String): Int {
        // Navy badge → white text; Gold badge → navy text
        return when {
            grade.startsWith("A") -> ContextCompat.getColor(context, R.color.primary_navy)
            else -> ContextCompat.getColor(context, R.color.white)
        }
    }

    fun applyGradeBadge(context: Context, grade: String, view: android.widget.TextView) {
        val bgColor = getGradeBgColor(context, grade)
        val textColor = getGradeTextColor(context, grade)

        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 20f * context.resources.displayMetrics.density
            setColor(bgColor)
        }
        view.background = drawable
        view.setTextColor(textColor)
        view.text = grade
    }
}
