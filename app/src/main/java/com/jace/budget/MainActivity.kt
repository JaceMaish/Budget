
package com.jace.budget

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import com.jace.budget.ui.components.CategoryBadge
import com.jace.budget.ui.components.EmptyStateCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

val Green = Color(0xFF2EC4B6)
val LightGreen = Color(0xFF1B3B36)
val DarkText = Color(0xFFF1F5F3)
val SubtextGray = Color(0xFFA0AEA8)
val Red = Color(0xFFE63946)
val BgDark = Color(0xFF0F1412)
val CardDark = Color(0xFF18221D)
val categories = listOf(
    "Food", "Transport", "Rent", "Airtime", "Personal", "Savings", "Other"
)

fun categoryToIconKey(category: String): String {
    return when (category.lowercase()) {
        "food" -> "restaurant"
        "transport" -> "directions_bus"
        "rent" -> "home"
        "airtime" -> "wifi"
        "personal" -> "shopping_bag"
        "savings" -> "savings"
        "school" -> "school"
        "medical" -> "medical"
        "entertainment" -> "entertainment"
        "income" -> "income"
        else -> "other"
    }
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    var savedPasscode by remember { mutableStateOf(TransactionStorage.loadPasscode(context)) }
    var isSettingUp by remember { mutableStateOf(savedPasscode.isNullOrBlank()) }
    var isAuthenticated by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BgDark
    ) {
        if (isAuthenticated) {
            MainAppScaffold(onLock = {
                if (!savedPasscode.isNullOrBlank()) {
                    isAuthenticated = false
                }
            })
        } else {
            LoginScreen(
                isSettingUp = isSettingUp,
                onSuccess = { enteredPasscode ->
                    if (isSettingUp) {
                        TransactionStorage.savePasscode(context, enteredPasscode)
                        savedPasscode = enteredPasscode
                        isSettingUp = false
                        isAuthenticated = true
                        Toast.makeText(context, "Passcode saved successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        if (enteredPasscode == savedPasscode) {
                            isAuthenticated = true
                            Toast.makeText(context, "Successfully logged in!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Wrong password", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onReset = {
                    isSettingUp = true
                },
                onBiometric = {
                    val activity = context.findActivity()
                    if (activity != null) {
                        val biometricManager = BiometricManager.from(activity)
                        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
                        when (biometricManager.canAuthenticate(authenticators)) {
                            BiometricManager.BIOMETRIC_SUCCESS -> {
                                val executor = ContextCompat.getMainExecutor(activity)
                                val biometricPrompt = BiometricPrompt(activity, executor,
                                    object : BiometricPrompt.AuthenticationCallback() {
                                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                            super.onAuthenticationSucceeded(result)
                                            isAuthenticated = true
                                            Toast.makeText(context, "Biometric login successful!", Toast.LENGTH_SHORT).show()
                                        }
                                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                            super.onAuthenticationError(errorCode, errString)
                                            Toast.makeText(context, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
                                        }
                                        override fun onAuthenticationFailed() {
                                            super.onAuthenticationFailed()
                                            Toast.makeText(context, "Authentication failed", Toast.LENGTH_SHORT).show()
                                        }
                                    })

                                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                                    .setTitle("Unlock MyBudget")
                                    .setSubtitle("Log in using your biometric credential")
                                    .setNegativeButtonText("Use Passcode")
                                    .build()

                                biometricPrompt.authenticate(promptInfo)
                            }
                            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                                Toast.makeText(context, "Device does not support biometric authentication", Toast.LENGTH_SHORT).show()
                            }
                            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                                Toast.makeText(context, "Biometric hardware is currently unavailable", Toast.LENGTH_SHORT).show()
                            }
                            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                                Toast.makeText(context, "No biometrics enrolled. Please set up fingerprint/face unlock in device settings.", Toast.LENGTH_LONG).show()
                            }
                            else -> {
                                Toast.makeText(context, "Biometric authentication unavailable", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Biometrics not supported on this context", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

fun android.content.Context.findActivity(): FragmentActivity? {
    var ctx = this
    while (ctx is android.content.ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

data class Transaction(
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val date: Long = System.currentTimeMillis(),
    val category: String = "Other",
    val emoji: String = "💰"
)

fun formatKsh(amount: Double): String {
    return "KSh " +
            NumberFormat.getNumberInstance(Locale("en", "KE"))
                .format(amount)
}

fun exportTransactionsCsv(transactions: List<Transaction>): String {
    val sb = StringBuilder()
    sb.append("Date,Type,Category,Amount (KES),Note\n")
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    transactions.forEach { t ->
        val dateStr = sdf.format(Date(t.date))
        val type = if (t.isExpense) "Expense" else "Income"
        val noteSafe = t.note.replace(",", " ")
        sb.append("$dateStr,$type,${t.category},${t.amount},$noteSafe\n")
    }
    return sb.toString()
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
fun BudgetScreen(onLock: () -> Unit) {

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
    var monthlyBudgetGoal by remember {
        mutableDoubleStateOf(
            TransactionStorage.loadMonthlyBudget(context)
        )
    }
    var monthlyBudgetText by remember { mutableStateOf("") }

    var inputError by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Food") }
    var filterCategory by remember { mutableStateOf("All") }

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

    val monthlyProgress = if (monthlyBudgetGoal > 0) {
        (monthlyExpenses / monthlyBudgetGoal).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    val categoryExpenses = categories.associateWith { cat ->
        monthlyTransactions
            .filter { it.isExpense && it.category == cat }
            .sumOf { it.amount }
    }.filter { it.value > 0 }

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
        color = BgDark
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MyBudget",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Green
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Take control of your money.",
                        color = SubtextGray,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardDark,
                        modifier = Modifier.size(42.dp),
                        onClick = {
                            val csv = exportTransactionsCsv(transactions)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "MyBudget Transactions Backup")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(intent, "Export Transactions CSV"))
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Export data",
                                tint = Green,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardDark,
                        modifier = Modifier.size(42.dp),
                        onClick = onLock
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Lock app",
                                tint = Green,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightGreen,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Green,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))

            // BALANCE CARD

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Green
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Available Balance",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                "KES",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        formatKsh(balance),
                        fontSize = 32.sp,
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

            if (categoryExpenses.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))

                Text(
                    "Spending by Category",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        categoryExpenses.forEach { (cat, amount) ->
                            val percentage = if (monthlyExpenses > 0) (amount / monthlyExpenses).toFloat().coerceIn(0f, 1f) else 0f

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CategoryBadge(
                                            iconKey = categoryToIconKey(cat),
                                            color = Green,
                                            size = 32.dp,
                                            iconSize = 16.dp
                                        )
                                        Text(
                                            cat,
                                            fontWeight = FontWeight.Medium,
                                            color = DarkText,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Text(
                                        formatKsh(amount),
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { percentage },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Green,
                                    trackColor = LightGreen
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // DAILY BUDGET

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardDark
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        "Daily Spending Limit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkText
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

            // MONTHLY BUDGET GOAL

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardDark
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        "Monthly Budget Goal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkText
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = monthlyBudgetText,
                        onValueChange = {
                            monthlyBudgetText = it
                        },
                        label = { Text("Enter monthly goal") },
                        textStyle = LocalTextStyle.current.copy(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Green,
                            unfocusedBorderColor = SubtextGray,
                            focusedLabelColor = Green,
                            unfocusedLabelColor = SubtextGray,
                            cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val value = monthlyBudgetText.toDoubleOrNull()

                            if (value != null && value > 0) {
                                monthlyBudgetGoal = value
                                TransactionStorage.saveMonthlyBudget(
                                    context,
                                    monthlyBudgetGoal
                                )
                                monthlyBudgetText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Monthly Goal")
                    }

                    if (monthlyBudgetGoal > 0) {

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Monthly spent: ${formatKsh(monthlyExpenses)} / ${formatKsh(monthlyBudgetGoal)}",
                            color = DarkText,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { monthlyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (monthlyExpenses > monthlyBudgetGoal) Red else Green,
                            trackColor = LightGreen
                        )

                        if (monthlyExpenses > monthlyBudgetGoal) {
                            Spacer(Modifier.height(8.dp))

                            Text(
                                "You have exceeded your monthly budget goal.",
                                color = Red,
                                fontSize = 13.sp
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
                fontWeight = FontWeight.Bold,
                color = DarkText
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

            Spacer(Modifier.height(12.dp))

            Text(
                "Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText
            )

            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            if (inputError) {
                Spacer(Modifier.height(8.dp))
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
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Filter by Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText
            )

            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = filterCategory == "All",
                        onClick = { filterCategory = "All" },
                        label = { Text("All") }
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = filterCategory == cat,
                        onClick = { filterCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            val displayedTransactions = if (filterCategory == "All") {
                transactions
            } else {
                transactions.filter { it.category == filterCategory }
            }

            if (displayedTransactions.isEmpty()) {

                EmptyStateCard(
                    icon = Icons.Rounded.Receipt,
                    title = "No transactions found",
                    subtitle = "Add your first transaction or select a different category filter."
                )

            } else {

                displayedTransactions.take(15).forEach { transaction ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CategoryBadge(
                                    iconKey = categoryToIconKey(transaction.category),
                                    color = if (transaction.isExpense) Red else Green,
                                    size = 42.dp,
                                    iconSize = 20.dp
                                )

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
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = DarkText
                                    )

                                    Spacer(Modifier.height(3.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            transaction.category,
                                            color = Green,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text("•", color = Color.Gray, fontSize = 11.sp)
                                        Text(
                                            timeOf(transaction.date),
                                            color = Color.Gray,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = (if (transaction.isExpense) "- " else "+ ") +
                                            formatKsh(transaction.amount),
                                    color = if (transaction.isExpense) Red else Green,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )

                                IconButton(
                                    onClick = {
                                        transactions.remove(transaction)
                                        TransactionStorage.save(context, transactions)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete transaction",
                                        tint = Color.Gray.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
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
            containerColor = CardDark
        ),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                title,
                color = SubtextGray,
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
