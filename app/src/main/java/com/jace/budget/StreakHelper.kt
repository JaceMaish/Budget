package com.jace.budget

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean
)

data class StreakSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val badges: List<Badge>
)

object StreakHelper {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun calculateStreakAndBadges(
        transactions: List<Transaction>,
        dailyBudget: Double,
        hasPasscode: Boolean
    ): StreakSummary {
        val expenseByDate = transactions
            .filter { it.isExpense }
            .groupBy { dateFormat.format(Date(it.date)) }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val todayCal = Calendar.getInstance()
        var currentStreak = 0
        var bestStreak = 0

        val tempCal = todayCal.clone() as Calendar
        var checkingToday = true
        var tempStreak = 0

        for (i in 0..365) {
            val dateStr = dateFormat.format(tempCal.time)
            val daySpend = expenseByDate[dateStr] ?: 0.0
            val isUnderBudget = if (dailyBudget > 0) daySpend <= dailyBudget else true

            if (isUnderBudget) {
                tempStreak++
                if (checkingToday || currentStreak > 0) {
                    currentStreak = tempStreak
                }
            } else {
                if (checkingToday) {
                    tempStreak = 0
                    currentStreak = 0
                } else {
                    break
                }
            }
            if (tempStreak > bestStreak) {
                bestStreak = tempStreak
            }
            tempCal.add(Calendar.DAY_OF_YEAR, -1)
            checkingToday = false
        }

        val currentMonthTransactions = transactions.filter { isCurrentMonth(it.date) }
        val monthlyIncome = currentMonthTransactions.filter { !it.isExpense }.sumOf { it.amount }
        val monthlyExpenses = currentMonthTransactions.filter { it.isExpense }.sumOf { it.amount }
        val netSavings = monthlyIncome - monthlyExpenses

        val badges = listOf(
            Badge(
                id = "first_log",
                title = "Budget Starter",
                description = "Log your first transaction in the app",
                icon = "🎯",
                isUnlocked = transactions.isNotEmpty()
            ),
            Badge(
                id = "streak_3",
                title = "3-Day Saver",
                description = "Keep daily spending under budget for 3 consecutive days",
                icon = "🔥",
                isUnlocked = currentStreak >= 3
            ),
            Badge(
                id = "streak_7",
                title = "Week Warrior",
                description = "Keep daily spending under budget for 7 consecutive days",
                icon = "⚡",
                isUnlocked = currentStreak >= 7
            ),
            Badge(
                id = "streak_30",
                title = "30-Day Champion",
                description = "Maintain budget discipline for 30 consecutive days",
                icon = "🏆",
                isUnlocked = currentStreak >= 30
            ),
            Badge(
                id = "super_saver",
                title = "Super Saver",
                description = "Achieve net positive savings for the current month",
                icon = "💰",
                isUnlocked = netSavings > 0
            ),
            Badge(
                id = "vault_secured",
                title = "Fort Knox",
                description = "Secure your app with a passcode or biometric login",
                icon = "🔒",
                isUnlocked = hasPasscode
            )
        )

        return StreakSummary(
            currentStreak = currentStreak,
            bestStreak = maxOf(currentStreak, bestStreak),
            badges = badges
        )
    }
}
