package com.jace.budget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class RecurringTransaction(
    val id: String = System.currentTimeMillis().toString(),
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val category: String,
    val interval: String = "Monthly", // "Monthly" or "Weekly"
    val lastProcessedDate: Long = System.currentTimeMillis()
)

data class SavingsGoal(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val emoji: String = "🎯"
)

object TransactionStorage {
    private const val PREFS = "budget_prefs"
    private const val KEY = "transactions"
    private const val RECURRING_KEY = "recurring_transactions"
    private const val SAVINGS_KEY = "savings_goals"

    fun save(context: Context, list: List<Transaction>) {
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().apply {
                put("amount", it.amount)
                put("isExpense", it.isExpense)
                put("note", it.note)
                put("date", it.date)
                put("category", it.category)
                put("emoji", it.emoji)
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
                amount = o.getDouble("amount"),
                isExpense = o.getBoolean("isExpense"),
                note = o.getString("note"),
                date = o.getLong("date"),
                category = o.optString("category", "Other"),
                emoji = o.optString("emoji", "💰")
            )
        }
    }

    fun saveRecurring(context: Context, list: List<RecurringTransaction>) {
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().apply {
                put("id", it.id)
                put("amount", it.amount)
                put("isExpense", it.isExpense)
                put("note", it.note)
                put("category", it.category)
                put("interval", it.interval)
                put("lastProcessedDate", it.lastProcessedDate)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(RECURRING_KEY, array.toString()).apply()
    }

    fun loadRecurring(context: Context): List<RecurringTransaction> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(RECURRING_KEY, null) ?: return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            RecurringTransaction(
                id = o.optString("id", System.currentTimeMillis().toString()),
                amount = o.getDouble("amount"),
                isExpense = o.getBoolean("isExpense"),
                note = o.getString("note"),
                category = o.optString("category", "Other"),
                interval = o.optString("interval", "Monthly"),
                lastProcessedDate = o.getLong("lastProcessedDate")
            )
        }
    }

    fun checkAndProcessRecurring(context: Context) {
        val recurringList = loadRecurring(context).toMutableList()
        if (recurringList.isEmpty()) return

        val transactions = load(context).toMutableList()
        val currentTime = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        var updated = false

        val updatedRecurring = recurringList.map { rec ->
            calendar.timeInMillis = rec.lastProcessedDate
            val intervalDays = if (rec.interval == "Weekly") 7 else 30
            calendar.add(Calendar.DAY_OF_YEAR, intervalDays)

            if (currentTime >= calendar.timeInMillis) {
                transactions.add(0, Transaction(
                    amount = rec.amount,
                    isExpense = rec.isExpense,
                    note = "[Recurring] ${rec.note}",
                    date = currentTime,
                    category = rec.category,
                    emoji = "🔄"
                ))
                updated = true
                rec.copy(lastProcessedDate = currentTime)
            } else {
                rec
            }
        }

        if (updated) {
            save(context, transactions)
            saveRecurring(context, updatedRecurring)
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

    fun saveNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun loadNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("notifications_enabled", true)
    }

    fun exportJson(context: Context): String {
        val list = load(context)
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().apply {
                put("amount", it.amount)
                put("isExpense", it.isExpense)
                put("note", it.note)
                put("date", it.date)
                put("category", it.category)
                put("emoji", it.emoji)
            })
        }
        return array.toString()
    }

    fun importJson(context: Context, jsonString: String): Boolean {
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<Transaction>()
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                list.add(
                    Transaction(
                        amount = o.getDouble("amount"),
                        isExpense = o.getBoolean("isExpense"),
                        note = o.getString("note"),
                        date = o.getLong("date"),
                        category = o.optString("category", "Other"),
                        emoji = o.optString("emoji", "💰")
                    )
                )
            }
            save(context, list)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun saveSavingsGoals(context: Context, list: List<SavingsGoal>) {
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("targetAmount", it.targetAmount)
                put("currentAmount", it.currentAmount)
                put("emoji", it.emoji)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(SAVINGS_KEY, array.toString()).apply()
    }

    fun loadSavingsGoals(context: Context): List<SavingsGoal> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(SAVINGS_KEY, null) ?: return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            SavingsGoal(
                id = o.optString("id", System.currentTimeMillis().toString()),
                title = o.getString("title"),
                targetAmount = o.getDouble("targetAmount"),
                currentAmount = o.optDouble("currentAmount", 0.0),
                emoji = o.optString("emoji", "🎯")
            )
        }
    }

    fun clearTransactions(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY).apply()
    }

    fun clearRecurring(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(RECURRING_KEY).apply()
    }

    fun clearBudgets(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove("daily_budget")
            .remove("monthly_budget")
            .apply()
    }

    fun clearAllData(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY)
            .remove(RECURRING_KEY)
            .remove(SAVINGS_KEY)
            .remove("daily_budget")
            .remove("monthly_budget")
            .apply()
    }
}
