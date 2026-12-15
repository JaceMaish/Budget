package com.jace.budget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object TransactionStorage {
    private const val PREFS = "budget_prefs"
    private const val KEY = "transactions"

    fun save(context: Context, list: List<Transaction>) {
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().apply {
                put("amount", it.amount)
                put("isExpense", it.isExpense)
                put("note", it.note)
                put("date", it.date)
                put("category", it.category)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }

    fun load(context: Context): List<Transaction> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Transaction(
                o.getDouble("amount"),
                o.getBoolean("isExpense"),
                o.getString("note"),
                o.getLong("date"),
                category = o.optString("category", "Other")
            )
        }
    }

    fun saveBudget(context: Context, value: Double) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("daily_budget", value.toString()).apply()
    }

    fun loadBudget(context: Context): Double =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("daily_budget", null)?.toDoubleOrNull() ?: 0.0

    fun savePasscode(context: Context, passcode: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("app_passcode", passcode).apply()
    }

    fun loadPasscode(context: Context): String? {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("app_passcode", null)
    }

    fun saveMonthlyBudget(context: Context, value: Double) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("monthly_budget", value.toString()).apply()
    }

    fun loadMonthlyBudget(context: Context): Double =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("monthly_budget", null)?.toDoubleOrNull() ?: 0.0

    fun saveDarkMode(context: Context, isDark: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("dark_mode", isDark).apply()
    }

    fun loadDarkMode(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("dark_mode", true)
    }
}