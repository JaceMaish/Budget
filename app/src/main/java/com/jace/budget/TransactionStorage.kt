package com.jace.budget

import android.content.Context
import com.jace.budget.data.AppDatabase
import com.jace.budget.data.RecurringTransactionEntity
import com.jace.budget.data.SavingsGoalEntity
import com.jace.budget.data.TransactionEntity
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
    private const val MIGRATED_KEY = "room_migrated"

    @Synchronized
    private fun migrateFromSharedPreferencesIfNecessary(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(MIGRATED_KEY, false)) return

        val db = AppDatabase.getInstance(context)

        // Migrate Transactions
        val jsonTransactions = prefs.getString(KEY, null)
        if (!jsonTransactions.isNullOrBlank()) {
            try {
                val array = JSONArray(jsonTransactions)
                val entities = List(array.length()) { i ->
                    val o = array.getJSONObject(i)
                    TransactionEntity(
                        amount = o.getDouble("amount"),
                        isExpense = o.getBoolean("isExpense"),
                        note = o.getString("note"),
                        date = o.getLong("date"),
                        category = o.optString("category", "Other"),
                        emoji = o.optString("emoji", "💰")
                    )
                }
                if (entities.isNotEmpty()) {
                    db.transactionDao().insertAll(entities)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Migrate Recurring
        val jsonRecurring = prefs.getString(RECURRING_KEY, null)
        if (!jsonRecurring.isNullOrBlank()) {
            try {
                val array = JSONArray(jsonRecurring)
                val entities = List(array.length()) { i ->
                    val o = array.getJSONObject(i)
                    RecurringTransactionEntity(
                        id = o.optString("id", System.currentTimeMillis().toString() + i),
                        amount = o.getDouble("amount"),
                        isExpense = o.getBoolean("isExpense"),
                        note = o.getString("note"),
                        category = o.optString("category", "Other"),
                        interval = o.optString("interval", "Monthly"),
                        lastProcessedDate = o.optLong("lastProcessedDate", System.currentTimeMillis())
                    )
                }
                if (entities.isNotEmpty()) {
                    db.recurringTransactionDao().insertAll(entities)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Migrate Savings Goals
        val jsonSavings = prefs.getString(SAVINGS_KEY, null)
        if (!jsonSavings.isNullOrBlank()) {
            try {
                val array = JSONArray(jsonSavings)
                val entities = List(array.length()) { i ->
                    val o = array.getJSONObject(i)
                    SavingsGoalEntity(
                        id = o.optString("id", System.currentTimeMillis().toString() + i),
                        title = o.getString("title"),
                        targetAmount = o.getDouble("targetAmount"),
                        currentAmount = o.optDouble("currentAmount", 0.0),
                        emoji = o.optString("emoji", "🎯")
                    )
                }
                if (entities.isNotEmpty()) {
                    db.savingsGoalDao().insertAll(entities)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Mark migration complete and remove legacy JSON keys
        prefs.edit()
            .putBoolean(MIGRATED_KEY, true)
            .remove(KEY)
            .remove(RECURRING_KEY)
            .remove(SAVINGS_KEY)
            .apply()
    }

    fun save(context: Context, list: List<Transaction>) {
        migrateFromSharedPreferencesIfNecessary(context)
        val dao = AppDatabase.getInstance(context).transactionDao()
        dao.deleteAll()
        dao.insertAll(list.map { TransactionEntity.fromDomainModel(it) })
    }

    fun load(context: Context): List<Transaction> {
        migrateFromSharedPreferencesIfNecessary(context)
        return AppDatabase.getInstance(context)
            .transactionDao()
            .getAllTransactions()
            .map { it.toDomainModel() }
    }

    fun saveRecurring(context: Context, list: List<RecurringTransaction>) {
        migrateFromSharedPreferencesIfNecessary(context)
        val dao = AppDatabase.getInstance(context).recurringTransactionDao()
        dao.deleteAll()
        dao.insertAll(list.map { RecurringTransactionEntity.fromDomainModel(it) })
    }

    fun loadRecurring(context: Context): List<RecurringTransaction> {
        migrateFromSharedPreferencesIfNecessary(context)
        return AppDatabase.getInstance(context)
            .recurringTransactionDao()
            .getAllRecurring()
            .map { it.toDomainModel() }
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

    fun saveCategoryBudgets(context: Context, map: Map<String, Double>) {
        val json = JSONObject()
        map.forEach { (cat, limit) ->
            json.put(cat, limit)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("category_budgets", json.toString()).apply()
    }

    fun loadCategoryBudgets(context: Context): Map<String, Double> {
        val jsonString = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("category_budgets", null) ?: return emptyMap()
        return try {
            val json = JSONObject(jsonString)
            val map = mutableMapOf<String, Double>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = json.getDouble(key)
            }
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }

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
        migrateFromSharedPreferencesIfNecessary(context)
        val dao = AppDatabase.getInstance(context).savingsGoalDao()
        dao.deleteAll()
        dao.insertAll(list.map { SavingsGoalEntity.fromDomainModel(it) })
    }

    fun loadSavingsGoals(context: Context): List<SavingsGoal> {
        migrateFromSharedPreferencesIfNecessary(context)
        return AppDatabase.getInstance(context)
            .savingsGoalDao()
            .getAllGoals()
            .map { it.toDomainModel() }
    }

    fun clearTransactions(context: Context) {
        migrateFromSharedPreferencesIfNecessary(context)
        AppDatabase.getInstance(context).transactionDao().deleteAll()
    }

    fun clearRecurring(context: Context) {
        migrateFromSharedPreferencesIfNecessary(context)
        AppDatabase.getInstance(context).recurringTransactionDao().deleteAll()
    }

    fun clearBudgets(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove("daily_budget")
            .remove("monthly_budget")
            .apply()
    }

    fun clearAllData(context: Context) {
        migrateFromSharedPreferencesIfNecessary(context)
        val db = AppDatabase.getInstance(context)
        db.transactionDao().deleteAll()
        db.recurringTransactionDao().deleteAll()
        db.savingsGoalDao().deleteAll()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove("daily_budget")
            .remove("monthly_budget")
            .apply()
    }
}
