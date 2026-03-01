package com.ictu.gradecalculator.util

import android.content.Context
import com.ictu.gradecalculator.model.GradeThreshold
import org.json.JSONArray
import org.json.JSONObject

object PreferencesManager {

    private const val PREFS_NAME = "ictu_grade_prefs"
    private const val KEY_THRESHOLDS = "grade_thresholds"

    fun saveThresholds(context: Context, thresholds: List<GradeThreshold>) {
        val jsonArray = JSONArray()
        thresholds.forEach { t ->
            val obj = JSONObject().apply {
                put("grade", t.grade)
                put("label", t.label)
                put("minScore", t.minScore)
            }
            jsonArray.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THRESHOLDS, jsonArray.toString())
            .apply()
    }

    fun loadThresholds(context: Context): List<GradeThreshold> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_THRESHOLDS, null)
            ?: return GradeThreshold.defaults()

        return try {
            val jsonArray = JSONArray(json)
            val thresholds = mutableListOf<GradeThreshold>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                thresholds.add(GradeThreshold(
                    grade = obj.getString("grade"),
                    label = obj.getString("label"),
                    minScore = obj.getDouble("minScore")
                ))
            }
            thresholds
        } catch (e: Exception) {
            GradeThreshold.defaults()
        }
    }

    fun resetToDefaults(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_THRESHOLDS)
            .apply()
    }
}
