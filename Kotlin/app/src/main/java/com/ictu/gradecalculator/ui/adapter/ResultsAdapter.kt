package com.ictu.gradecalculator.ui.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ictu.gradecalculator.R
import com.ictu.gradecalculator.model.StudentRecord

class ResultsAdapter(
    private val records: List<StudentRecord>
) : RecyclerView.Adapter<ResultsAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rowContainer: LinearLayout = itemView.findViewById(R.id.row_container)
        val tvStudentName: TextView = itemView.findViewById(R.id.tv_student_name)
        val tvCaScore: TextView = itemView.findViewById(R.id.tv_ca_score)
        val tvTestScore: TextView = itemView.findViewById(R.id.tv_test_score)
        val tvTotalScore: TextView = itemView.findViewById(R.id.tv_total_score)
        val tvGradeBadge: TextView = itemView.findViewById(R.id.tv_grade_badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_result_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        val context = holder.itemView.context

        // Alternate row backgrounds
        holder.rowContainer.setBackgroundColor(
            if (position % 2 == 0) ContextCompat.getColor(context, android.R.color.white)
            else ContextCompat.getColor(context, R.color.cream_background)
        )

        holder.tvStudentName.text = record.studentName
        holder.tvCaScore.text = formatScore(record.caScore)
        holder.tvTestScore.text = formatScore(record.testScore)
        holder.tvTotalScore.text = formatScore(record.totalScore)

        // Grade badge
        val bgColor = getGradeColor(context, record.grade)
        val textColor = when {
            record.grade.startsWith("A") -> ContextCompat.getColor(context, R.color.primary_navy)
            else -> ContextCompat.getColor(context, R.color.white)
        }

        val dp = context.resources.displayMetrics.density
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 16f * dp
            setColor(bgColor)
        }
        holder.tvGradeBadge.background = drawable
        holder.tvGradeBadge.setTextColor(textColor)
        holder.tvGradeBadge.text = record.grade
    }

    override fun getItemCount() = records.size

    private fun formatScore(score: Double): String {
        return if (score == score.toLong().toDouble()) score.toLong().toString()
        else "%.1f".format(score)
    }

    private fun getGradeColor(context: Context, grade: String): Int = when {
        grade.startsWith("A") -> ContextCompat.getColor(context, R.color.grade_a_bg)
        grade.startsWith("B") -> ContextCompat.getColor(context, R.color.grade_b_bg)
        grade.startsWith("C") -> ContextCompat.getColor(context, R.color.grade_c_bg)
        grade.startsWith("D") -> ContextCompat.getColor(context, R.color.grade_d_bg)
        else -> ContextCompat.getColor(context, R.color.grade_f_bg)
    }
}
