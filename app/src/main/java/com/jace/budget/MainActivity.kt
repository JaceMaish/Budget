package com.jace.budget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

private val Green = Color(0xFF176B55)
private val LightGreen = Color(0xFFE4F3ED)
private val DarkText = Color(0xFF172B25)
private val Red = Color(0xFFC62828)
private val categories = listOf(
    "Food", "Transport", "Rent", "Airtime", "Personal", "Savings", "Other"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BudgetScreen()
            }
        }
    }
}

data class Transaction(
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val date: Long = System.currentTimeMillis(),
    val category: String = "Other"
)

fun formatKsh(amount: Double): String {
    return "KSh " +
            NumberFormat.getNumberInstance(Locale("en", "KE"))
                .format(amount)
}

fun timeOf(time: Long): String {
    return SimpleDateFormat(
        "dd MMM, HH:mm",
        Locale.getDefault()
    ).format(Date(time))
}

fun isCurrentMonth(time: Long): Boolean {
    val transactionDate = Calendar.getInstance().apply {
        timeInMillis = time
    }

    val currentDate = Calendar.getInstance()

    return transactionDate.get(Calendar.YEAR) ==
            currentDate.get(Calendar.YEAR) &&
            transactionDate.get(Calendar.MONTH) ==
            currentDate.get(Calendar.MONTH)
}

@Composable
fun BudgetScreen() {

    val context = LocalContext.current

    val transactions = remember {
        mutableStateListOf<Transaction>().apply {
            addAll(TransactionStorage.load(context))
        }
    }

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("") }
    var dailyBudget by remember {
        mutableDoubleStateOf(
            TransactionStorage.loadBudget(context)
        )
    }

    var inputError by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Food") }

    val balance = transactions.sumOf {
        if (it.isExpense) -it.amount else it.amount
    }

    val monthlyTransactions = transactions.filter {
        isCurrentMonth(it.date)
    }

    val monthlyIncome = monthlyTransactions
        .filter { !it.isExpense }
        .sumOf { it.amount }

    val monthlyExpenses = monthlyTransactions
        .filter { it.isExpense }
        .sumOf { it.amount }

    val today = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.getDefault()
    ).format(Date())

    val spentToday = transactions
        .filter {
            it.isExpense &&
                    SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                    ).format(Date(it.date)) == today
        }
        .sumOf { it.amount }

    val progress = if (dailyBudget > 0) {
        (spentToday / dailyBudget).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    fun addTransaction(isExpense: Boolean) {
        val amount = amountText.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            inputError = true
            return
        }

        transactions.add(
            0,
            Transaction(
                amount = amount,
                isExpense = isExpense,
                note = noteText.trim(),
                category = selectedCategory
            )
        )

        TransactionStorage.save(context, transactions)

        amountText = ""
        noteText = ""
        inputError = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF5F7F6)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // HEADER

            Text(
                text = "MyUpkeep",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Green
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Take control of your money.",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(22.dp))

            // BALANCE CARD

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Green
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Text(
                        "Available Balance",
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        formatKsh(balance),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Your current recorded balance",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // MONTHLY SUMMARY

            Text(
                "Monthly Overview",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                SummaryCard(
                    title = "Income",
                    amount = monthlyIncome,
                    color = Green,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Expenses",
                    amount = monthlyExpenses,
                    color = Red,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            // DAILY BUDGET

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        "Daily Spending Limit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = {
                            budgetText = it
                        },
                        label = { Text("Enter daily limit") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val value = budgetText.toDoubleOrNull()

                            if (value != null && value > 0) {
                                dailyBudget = value
                                TransactionStorage.saveBudget(
                                    context,
                                    dailyBudget
                                )
                                budgetText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Daily Limit")
                    }

                    if (dailyBudget > 0) {

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Today's spending: ${
                                formatKsh(spentToday)
                            } / ${formatKsh(dailyBudget)}"
                        )

                        Spacer(Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (spentToday > dailyBudget) {
                                Red
                            } else {
                                Green
                            },
                            trackColor = LightGreen
                        )

                        if (spentToday > dailyBudget) {
                            Spacer(Modifier.height(8.dp))

                            Text(
                                "You have exceeded your daily limit.",
                                color = Red
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // ADD TRANSACTION

            Text(
                "Add Transaction",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    inputError = false
                },
                label = { Text("Amount (KSh)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            // CATEGORY PICKER

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            if (inputError) {
                Text(
                    "Please enter a valid amount greater than zero.",
                    color = Red,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    onClick = { addTransaction(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    )
                ) {
                    Text("Income")
                }

                Button(
                    onClick = { addTransaction(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    )
                ) {
                    Text("Expense")
                }
            }

            Spacer(Modifier.height(24.dp))

            // RECENT TRANSACTIONS

            Text(
                "Recent Transactions",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            if (transactions.isEmpty()) {

                Text(
                    "No transactions yet. Add your first transaction!",
                    color = Color.Gray
                )

            } else {

                transactions.take(5).forEach { transaction ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                transaction.note.ifBlank {
                                    if (transaction.isExpense) {
                                        "Expense"
                                    } else {
                                        "Income"
                                    }
                                },
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                timeOf(transaction.date),
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            text = (if (transaction.isExpense) "- " else "+ ") +
                                    formatKsh(transaction.amount),
                            color = if (transaction.isExpense) Red else Green,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE8EDEA))
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                title,
                color = Color.Gray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                formatKsh(amount),
                color = color,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}