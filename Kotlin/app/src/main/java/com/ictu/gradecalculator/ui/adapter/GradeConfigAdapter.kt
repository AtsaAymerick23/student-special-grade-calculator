package com.ictu.gradecalculator.ui.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ictu.gradecalculator.R
import com.ictu.gradecalculator.model.GradeThreshold

class GradeConfigAdapter(
    private var thresholds: MutableList<GradeThreshold>
) : RecyclerView.Adapter<GradeConfigAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGradeBadge: TextView = itemView.findViewById(R.id.tv_grade_badge)
        val tvGradeLabel: TextView = itemView.findViewById(R.id.tv_grade_label)
        val tilMinScore: TextInputLayout = itemView.findViewById(R.id.til_min_score)
        val etMinScore: TextInputEditText = itemView.findViewById(R.id.et_min_score)
        var textWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grade_config, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val threshold = thresholds[position]
        val context = holder.itemView.context

        holder.tvGradeBadge.text = threshold.grade
        holder.tvGradeLabel.text = threshold.label

        holder.textWatcher?.let { holder.etMinScore.removeTextChangedListener(it) }

        holder.etMinScore.setText(
            if (threshold.minScore == threshold.minScore.toLong().toDouble())
                threshold.minScore.toLong().toString()
            else "%.1f".format(threshold.minScore)
        )

        val bgColor = getGradeColor(context, threshold.grade)
        val textColor = when {
            threshold.grade.startsWith("A") -> ContextCompat.getColor(context, R.color.primary_navy)
            else -> ContextCompat.getColor(context, R.color.white)
        }

        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 20f * context.resources.displayMetrics.density
            setColor(bgColor)
        }
        holder.tvGradeBadge.background = drawable
        holder.tvGradeBadge.setTextColor(textColor)

        if (threshold.grade == "F") {
            holder.etMinScore.isEnabled = false
            holder.tilMinScore.alpha = 0.5f
        } else {
            holder.etMinScore.isEnabled = true
            holder.tilMinScore.alpha = 1f
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val pos = holder.bindingAdapterPosition
                if (pos >= 0 && pos < thresholds.size) {
                    val value = s?.toString()?.trim()?.toDoubleOrNull() ?: return
                    thresholds[pos] = thresholds[pos].copy(minScore = value)
                }
            }
        }
        holder.textWatcher = watcher
        holder.etMinScore.addTextChangedListener(watcher)
    }

    override fun getItemCount() = thresholds.size

    private fun getGradeColor(context: Context, grade: String): Int = when {
        grade.startsWith("A") -> ContextCompat.getColor(context, R.color.grade_a_bg)
        grade.startsWith("B") -> ContextCompat.getColor(context, R.color.grade_b_bg)
        grade.startsWith("C") -> ContextCompat.getColor(context, R.color.grade_c_bg)
        grade.startsWith("D") -> ContextCompat.getColor(context, R.color.grade_d_bg)
        else -> ContextCompat.getColor(context, R.color.grade_f_bg)
    }

    fun updateData(newThresholds: MutableList<GradeThreshold>) {
        thresholds = newThresholds
        notifyDataSetChanged()
    }

    fun getUpdatedThresholds(): List<GradeThreshold> = thresholds.toList()
}
