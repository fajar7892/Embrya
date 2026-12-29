package com.example.embrya.data

import android.content.Context
import com.example.embrya.model.*
import org.json.JSONArray
import org.json.JSONObject

class DemoRules(context: Context, pakarId: Long) {
    private val prefs = context.getSharedPreferences("demo_rules_$pakarId", Context.MODE_PRIVATE)

    fun read(): List<SpkkRule> {
        val data = JSONArray(prefs.getString("rules", "[]") ?: "[]")
        return List(data.length()) { index ->
            val row = data.getJSONObject(index)
            SpkkRule(row.getString("id"), row.getString("name"), row.getString("condition"),
                RiskLevel.valueOf(row.getString("risk")))
        }
    }

    fun encode(rules: List<SpkkRule>): JSONArray {
        val data = JSONArray()
        rules.forEach { rule ->
            data.put(JSONObject().put("id", rule.id).put("name", rule.name)
                .put("condition", rule.condition).put("risk", rule.riskLevel.name))
        }
        return data
    }

    fun save(rules: List<SpkkRule>) {
        prefs.edit().putString("rules", encode(rules).toString()).apply()
    }
}
