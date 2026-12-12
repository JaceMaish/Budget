package com.jace.budget

import android.os.Bundle
import android.view.SurfaceControl
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import kotlin.Boolean
import kotlin.Double
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme{
                BudgetScreen()

            }
        }
    }
}
data class Transaction(
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val date: Long = System.currentTimeMillis()
)

fun dayOf(time: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(time))

fun timeOf(time: Long): String =
    SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(time))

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
    var dailyBudget by remember { mutableStateOf(TransactionStorage.loadBudget(context)) }

    val balance = transactions.sumOf {
        if (it.isExpense) -it.amount else it.amount
    }
    val today = dayOf(System.currentTimeMillis())
    val spentToday = transactions
        .filter { it.isExpense && dayOf(it.date) == today }
        .sumOf { it.amount }
    val overBudget = dailyBudget > 0 && spentToday > dailyBudget
    val red = Color(0xFFC62828)
    val green = Color(0xFF2E7D32)

    val addTransaction = { isExpense: Boolean ->
        val amount = amountText.toDoubleOrNull()
        if (amount != null) {
            transactions.add(0, Transaction(amount, isExpense, noteText))
            TransactionStorage.save(context, transactions)
            amountText = ""
            noteText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("My Budget", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Balance: $balance", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = it },
                label = { Text("Daily budget") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                dailyBudget = budgetText.toDoubleOrNull() ?: 0.0
                TransactionStorage.saveBudget(context, dailyBudget)
            }) {
                Text("Set")
            }
        }


        if (dailyBudget > 0) {
            Spacer(Modifier.height(8.dp))
            Text("Spent today: $spentToday of $dailyBudget")
            LinearProgressIndicator(
                progress = { (spentToday / dailyBudget).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = if (overBudget) red else green
            )
            if (overBudget) {
                Text("You went over your budget today!", color = red)
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("What was it for?") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { addTransaction(false) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = green)
            ) {
                Text("Income")
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = { addTransaction(true) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = red)
            ) {
                Text("Expense")
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("History", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(transactions) { t ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            if (t.note.isBlank()) {
                                if (t.isExpense) "Expense" else "Income"
                            } else t.note
                        )
                        Text(timeOf(t.date), style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = if (t.isExpense) "-${t.amount}" else "+${t.amount}",
                        color = if (t.isExpense) red else green
                    )
                }
            }
        }
    }
}
