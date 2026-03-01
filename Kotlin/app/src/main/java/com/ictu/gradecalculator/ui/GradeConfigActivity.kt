package com.ictu.gradecalculator.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.ictu.gradecalculator.R
import com.ictu.gradecalculator.model.GradeThreshold
import com.ictu.gradecalculator.ui.adapter.GradeConfigAdapter
import com.ictu.gradecalculator.util.PreferencesManager

class GradeConfigActivity : AppCompatActivity() {

    private lateinit var rvGradeConfig: RecyclerView
    private lateinit var btnSaveConfig: MaterialButton
    private lateinit var btnResetDefaults: MaterialButton
    private lateinit var btnBack: ImageButton

    private lateinit var adapter: GradeConfigAdapter
    private var thresholds: MutableList<GradeThreshold> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grade_config)

        rvGradeConfig = findViewById(R.id.rv_grade_config)
        btnSaveConfig = findViewById(R.id.btn_save_config)
        btnResetDefaults = findViewById(R.id.btn_reset_defaults)
        btnBack = findViewById(R.id.btn_back)

        thresholds = PreferencesManager.loadThresholds(this).toMutableList()
        setupRecyclerView()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = GradeConfigAdapter(thresholds)
        rvGradeConfig.layoutManager = LinearLayoutManager(this)
        rvGradeConfig.adapter = adapter
        rvGradeConfig.isNestedScrollingEnabled = false
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        btnSaveConfig.setOnClickListener {
            val updated = adapter.getUpdatedThresholds()
            if (validateThresholds(updated)) {
                PreferencesManager.saveThresholds(this, updated)
                Toast.makeText(this, "✅ Grading scale saved!", Toast.LENGTH_SHORT).show()
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        btnResetDefaults.setOnClickListener {
            thresholds = GradeThreshold.defaults().toMutableList()
            adapter.updateData(thresholds)
            Toast.makeText(this, "↺ Reset to defaults", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateThresholds(list: List<GradeThreshold>): Boolean {
        for (item in list) {
            if (item.minScore < 0 || item.minScore > 100) {
                Toast.makeText(
                    this,
                    "⚠ Score for ${item.grade} must be between 0 and 100",
                    Toast.LENGTH_SHORT
                ).show()
                return false
            }
        }
        return true
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}
