package com.jace.budget.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jace.budget.*
import java.util.Calendar

data class BurnRateSummary(
    val dailyBurnRate: Double,
    val spentSoFar: Double,
    val projectedTotalSpent: Double,
    val remainingBudget: Double,
    val elapsedDays: Int,
    val totalDaysInMonth: Int,
    val projectedExhaustionDay: Int?,
    val statusMessage: String,
    val statusColor: Color
)

fun calculateBurnRateSummary(
    transactions: List<Transaction>,
    monthlyBudgetGoal: Double
): BurnRateSummary {
    val calendar = Calendar.getInstance()
    val elapsedDays = calendar.get(Calendar.DAY_OF_MONTH)
    val totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val currentMonthTransactions = transactions.filter { isCurrentMonth(it.date) }
    val spentSoFar = currentMonthTransactions.filter { it.isExpense }.sumOf { it.amount }

    val dailyBurnRate = spentSoFar / maxOf(1, elapsedDays)
    val projectedTotalSpent = dailyBurnRate * totalDaysInMonth
    val remainingBudget = monthlyBudgetGoal - spentSoFar

    var projectedExhaustionDay: Int? = null
    var statusMessage: String
    var statusColor: Color

    if (monthlyBudgetGoal > 0) {
        if (spentSoFar >= monthlyBudgetGoal) {
            statusMessage = "Exhausted: You have used 100% of your monthly budget goal."
            statusColor = Red
        } else if (dailyBurnRate == 0.0) {
            statusMessage = "Pacing Great: No expenses recorded this month yet!"
            statusColor = Green
        } else {
            val remainingDaysRunway = (remainingBudget / dailyBurnRate).toInt()
            val exhaustionDay = elapsedDays + remainingDaysRunway

            if (exhaustionDay <= totalDaysInMonth) {
                projectedExhaustionDay = exhaustionDay
                val daysEarly = totalDaysInMonth - exhaustionDay
                statusMessage = "At ${formatKsh(dailyBurnRate)}/day, budget will exhaust around Day $exhaustionDay of the month ($daysEarly days early)."
                statusColor = Red
            } else {
                val projectedLeftover = monthlyBudgetGoal - projectedTotalSpent
                statusMessage = "On Track: At ${formatKsh(dailyBurnRate)}/day, you'll finish the month with ${formatKsh(projectedLeftover)} left over."
                statusColor = Green
            }
        }
    } else {
        statusMessage = "At current spending, your average burn rate is ${formatKsh(dailyBurnRate)}/day."
        statusColor = Green
    }

    return BurnRateSummary(
        dailyBurnRate = dailyBurnRate,
        spentSoFar = spentSoFar,
        projectedTotalSpent = projectedTotalSpent,
        remainingBudget = remainingBudget,
        elapsedDays = elapsedDays,
        totalDaysInMonth = totalDaysInMonth,
        projectedExhaustionDay = projectedExhaustionDay,
        statusMessage = statusMessage,
        statusColor = statusColor
    )
}

@Composable
fun BurnRateCard(
    transactions: List<Transaction>,
    monthlyBudgetGoal: Double,
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    val summary = calculateBurnRateSummary(transactions, monthlyBudgetGoal)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = currentCard),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = Green, modifier = Modifier.size(22.dp))
                    Text("Monthly Burn Rate & Forecast", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = summary.statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (summary.projectedExhaustionDay != null) "Pacing Risk" else "Healthy Pace",
                        color = summary.statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Daily Burn Rate", fontSize = 12.sp, color = currentSubtext)
                    Spacer(Modifier.height(2.dp))
                    Text(formatKsh(summary.dailyBurnRate) + "/day", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Projected Month Spend", fontSize = 12.sp, color = currentSubtext)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        formatKsh(summary.projectedTotalSpent),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (monthlyBudgetGoal > 0 && summary.projectedTotalSpent > monthlyBudgetGoal) Red else Green
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = currentSubtext.copy(alpha = 0.15f))
            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = summary.statusColor, modifier = Modifier.size(18.dp))
                Text(
                    summary.statusMessage,
                    fontSize = 13.sp,
                    color = currentSubtext,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
