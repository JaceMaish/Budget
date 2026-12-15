package com.jace.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jace.budget.ui.components.CategoryBadge
import com.jace.budget.ui.components.EmptyStateCard

@Composable
fun AnalyticsScreen(
    transactions: List<Transaction>,
    monthlyBudgetGoal: Double,
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    val monthlyTransactions = transactions.filter { isCurrentMonth(it.date) }
    val monthlyIncome = monthlyTransactions.filter { !it.isExpense }.sumOf { it.amount }
    val monthlyExpenses = monthlyTransactions.filter { it.isExpense }.sumOf { it.amount }
    val netSavings = monthlyIncome - monthlyExpenses

    // Category breakdown for expenses this month
    val expensesByCategory = categories.associateWith { cat ->
        monthlyTransactions.filter { it.isExpense && it.category.equals(cat, true) }
            .sumOf { it.amount }
    }.filter { it.value > 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = Green, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Spending Analytics", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = currentText)
            }
            Spacer(Modifier.height(4.dp))
            Text("Insights and category breakdown for the current month.", fontSize = 13.sp, color = currentSubtext)
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = currentCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Monthly Overview", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = currentText)
                    Spacer(Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Income", fontSize = 13.sp, color = currentSubtext)
                            Spacer(Modifier.height(2.dp))
                            Text(formatKsh(monthlyIncome), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Green)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Expenses", fontSize = 13.sp, color = currentSubtext)
                            Spacer(Modifier.height(2.dp))
                            Text(formatKsh(monthlyExpenses), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Red)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = currentSubtext.copy(alpha = 0.2f))
                    Spacer(Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Savings", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = currentText)
                        Text(
                            formatKsh(netSavings),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = if (netSavings >= 0) Green else Red
                        )
                    }
                }
            }
        }

        item {
            Text("Category Breakdown", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = currentText)
        }

        if (expensesByCategory.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.BarChart,
                    title = "No Expense Data",
                    subtitle = "Log your expenses this month to see category breakdowns."
                )
            }
        } else {
            items(expensesByCategory.toList()) { (category, amount) ->
                val percentage = if (monthlyExpenses > 0) (amount / monthlyExpenses).toFloat().coerceIn(0f, 1f) else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = currentCard),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryBadge(
                                    iconKey = categoryToIconKey(category),
                                    color = Green,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(category, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                                    Spacer(Modifier.height(2.dp))
                                    Text("${(percentage * 100).toInt()}% of total expenses", fontSize = 12.sp, color = currentSubtext)
                                }
                            }
                            Text(formatKsh(amount), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                        }

                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { percentage },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Green,
                            trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                        )
                    }
                }
            }
        }
    }
}
