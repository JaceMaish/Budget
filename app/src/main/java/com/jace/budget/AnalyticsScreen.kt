package com.jace.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jace.budget.ui.components.BurnRateCard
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
    val context = LocalContext.current
    val dailyBudget = remember(context) { TransactionStorage.loadBudget(context) }
    val hasPasscode = remember(context) { !TransactionStorage.loadPasscode(context).isNullOrBlank() }

    var categoryBudgets by remember { mutableStateOf(TransactionStorage.loadCategoryBudgets(context)) }
    var selectedCategoryForLimit by remember { mutableStateOf<String?>(null) }
    var limitInputText by remember { mutableStateOf("") }

    val streakSummary = remember(transactions.size, transactions.map { it.date }, dailyBudget, hasPasscode) {
        StreakHelper.calculateStreakAndBadges(transactions, dailyBudget, hasPasscode)
    }

    val monthlyTransactions = transactions.filter { isCurrentMonth(it.date) }
    val monthlyIncome = monthlyTransactions.filter { !it.isExpense }.sumOf { it.amount }
    val monthlyExpenses = monthlyTransactions.filter { it.isExpense }.sumOf { it.amount }
    val netSavings = monthlyIncome - monthlyExpenses

    // Category breakdown for expenses this month
    val expensesByCategory = categories.associateWith { cat ->
        monthlyTransactions.filter { it.isExpense && it.category.equals(cat, true) }
            .sumOf { it.amount }
    }.filter { it.value > 0 }

    if (selectedCategoryForLimit != null) {
        val categoryName = selectedCategoryForLimit!!
        AlertDialog(
            onDismissRequest = { selectedCategoryForLimit = null },
            title = { Text("Set Budget for $categoryName", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Set a max spending limit for $categoryName this month. Enter 0 to remove.",
                        color = currentSubtext,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = limitInputText,
                        onValueChange = { limitInputText = it },
                        label = { Text("Monthly Limit (KSh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = LocalTextStyle.current.copy(color = currentText),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = currentText, unfocusedTextColor = currentText,
                            focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                            focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val limit = limitInputText.toDoubleOrNull()
                        val newMap = categoryBudgets.toMutableMap()
                        if (limit != null && limit > 0) {
                            newMap[categoryName] = limit
                        } else {
                            newMap.remove(categoryName)
                        }
                        categoryBudgets = newMap
                        TransactionStorage.saveCategoryBudgets(context, newMap)
                        selectedCategoryForLimit = null
                        limitInputText = ""
                    }
                ) {
                    Text("Save", color = Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCategoryForLimit = null }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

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

        // Burn Rate & Forecast Card
        item {
            BurnRateCard(
                transactions = transactions,
                monthlyBudgetGoal = monthlyBudgetGoal,
                isDarkMode = isDarkMode,
                currentCard = currentCard,
                currentText = currentText,
                currentSubtext = currentSubtext
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Category Breakdown", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = currentText)
                Text(
                    "Tap category to set limit",
                    fontSize = 12.sp,
                    color = Green,
                    fontWeight = FontWeight.SemiBold
                )
            }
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
                val limit = categoryBudgets[category]
                val progressFraction = if (limit != null && limit > 0) {
                    (amount / limit).toFloat().coerceIn(0f, 1f)
                } else {
                    if (monthlyExpenses > 0) (amount / monthlyExpenses).toFloat().coerceIn(0f, 1f) else 0f
                }

                val isExceeded = limit != null && limit > 0 && amount > limit
                val isWarning = limit != null && limit > 0 && !isExceeded && (amount / limit) >= 0.8

                val barColor = when {
                    isExceeded -> Red
                    isWarning -> Color(0xFFFF9F1C)
                    else -> Green
                }

                val statusText = if (limit != null && limit > 0) {
                    when {
                        amount > limit -> "🚨 Exceeded by ${formatKsh(amount - limit)}"
                        amount / limit >= 0.8 -> "⚠️ 80%+ Used (Limit: ${formatKsh(limit)})"
                        else -> "Limit: ${formatKsh(limit)}"
                    }
                } else {
                    "${((if (monthlyExpenses > 0) amount / monthlyExpenses else 0.0) * 100).toInt()}% of total expenses"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedCategoryForLimit = category
                            limitInputText = limit?.toInt()?.toString() ?: ""
                        },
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
                                    color = barColor,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(category, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Edit limit",
                                            tint = currentSubtext,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        statusText,
                                        fontSize = 12.sp,
                                        color = if (isExceeded) Red else if (isWarning) Color(0xFFFF9F1C) else currentSubtext,
                                        fontWeight = if (isExceeded || isWarning) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                            Text(formatKsh(amount), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                        }

                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = barColor,
                            trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                        )
                    }
                }
            }
        }

        // Achievements & Badges Section
        item {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Green, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("Achievements & Badges", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = currentText)
            }
        }

        items(streakSummary.badges) { badge ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (badge.isUnlocked) 1.0f else 0.55f),
                colors = CardDefaults.cardColors(
                    containerColor = if (badge.isUnlocked) (if (isDarkMode) Color(0xFF1E2B25) else Color(0xFFEFF8F4)) else currentCard
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(badge.icon, fontSize = 32.sp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(badge.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                            Spacer(Modifier.height(2.dp))
                            Text(badge.description, fontSize = 12.sp, color = currentSubtext)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = if (badge.isUnlocked) Green.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (badge.isUnlocked) "Unlocked ✓" else "Locked 🔒",
                            color = if (badge.isUnlocked) Green else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
