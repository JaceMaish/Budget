package com.jace.budget

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch
import com.jace.budget.ui.components.BurnRateCard
import com.jace.budget.ui.components.CategoryBadge
import com.jace.budget.ui.components.EmptyStateCard
import com.jace.budget.ui.components.StreakCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainAppScaffold(onLock: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })

    val transactions = remember {
        mutableStateListOf<Transaction>().apply {
            addAll(TransactionStorage.load(context))
        }
    }
    var dailyBudget by remember { mutableDoubleStateOf(TransactionStorage.loadBudget(context)) }
    var monthlyBudgetGoal by remember { mutableDoubleStateOf(TransactionStorage.loadMonthlyBudget(context)) }
    var isDarkMode by remember { mutableStateOf(TransactionStorage.loadDarkMode(context)) }

    LaunchedEffect(Unit) {
        TransactionStorage.checkAndProcessRecurring(context)
    }

    val currentBg = if (isDarkMode) BgDark else Color(0xFFF5F7F6)
    val currentCard = if (isDarkMode) CardDark else Color.White
    val currentText = if (isDarkMode) DarkText else Color(0xFF172B25)
    val currentSubtext = if (isDarkMode) SubtextGray else Color.Gray

    Scaffold(
        containerColor = currentBg,
        bottomBar = {
            NavigationBar(
                containerColor = currentCard,
                contentColor = Green
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = pagerState.currentPage == 0,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Green,
                        selectedTextColor = Green,
                        unselectedIconColor = currentSubtext,
                        unselectedTextColor = currentSubtext,
                        indicatorColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Receipt, contentDescription = "Transactions") },
                    label = { Text("Transactions") },
                    selected = pagerState.currentPage == 1,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(1)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Green,
                        selectedTextColor = Green,
                        unselectedIconColor = currentSubtext,
                        unselectedTextColor = currentSubtext,
                        indicatorColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.BarChart, contentDescription = "Analytics") },
                    label = { Text("Analytics") },
                    selected = pagerState.currentPage == 2,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(2)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Green,
                        selectedTextColor = Green,
                        unselectedIconColor = currentSubtext,
                        unselectedTextColor = currentSubtext,
                        indicatorColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Repeat, contentDescription = "Recurring") },
                    label = { Text("Recurring") },
                    selected = pagerState.currentPage == 3,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(3)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Green,
                        selectedTextColor = Green,
                        unselectedIconColor = currentSubtext,
                        unselectedTextColor = currentSubtext,
                        indicatorColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Savings, contentDescription = "Savings") },
                    label = { Text("Savings") },
                    selected = pagerState.currentPage == 4,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(4)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Green,
                        selectedTextColor = Green,
                        unselectedIconColor = currentSubtext,
                        unselectedTextColor = currentSubtext,
                        indicatorColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                )
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> DashboardScreen(
                    transactions = transactions,
                    dailyBudget = dailyBudget,
                    onUpdateDailyBudget = { newBudget ->
                        dailyBudget = newBudget
                        TransactionStorage.saveBudget(context, newBudget)
                    },
                    monthlyBudgetGoal = monthlyBudgetGoal,
                    onUpdateMonthlyBudget = { newGoal ->
                        monthlyBudgetGoal = newGoal
                        TransactionStorage.saveMonthlyBudget(context, newGoal)
                    },
                    onAddTransaction = { newTx ->
                        transactions.add(0, newTx)
                        TransactionStorage.save(context, transactions)
                    },
                    onClearAllData = {
                        transactions.clear()
                        dailyBudget = 0.0
                        monthlyBudgetGoal = 0.0
                        TransactionStorage.clearAllData(context)
                    },
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = {
                        isDarkMode = !isDarkMode
                        TransactionStorage.saveDarkMode(context, isDarkMode)
                    },
                    currentCard = currentCard,
                    currentText = currentText,
                    currentSubtext = currentSubtext,
                    onLock = onLock
                )
                1 -> TransactionsScreen(
                    transactions = transactions,
                    onEditTransaction = { oldTx, newTx ->
                        val index = transactions.indexOf(oldTx)
                        if (index != -1) {
                            transactions[index] = newTx
                            TransactionStorage.save(context, transactions)
                        }
                    },
                    onDeleteTransaction = { tx ->
                        transactions.remove(tx)
                        TransactionStorage.save(context, transactions)
                    },
                    onClearAllTransactions = {
                        transactions.clear()
                        TransactionStorage.clearTransactions(context)
                    },
                    isDarkMode = isDarkMode,
                    currentCard = currentCard,
                    currentText = currentText,
                    currentSubtext = currentSubtext
                )
                2 -> AnalyticsScreen(
                    transactions = transactions,
                    monthlyBudgetGoal = monthlyBudgetGoal,
                    isDarkMode = isDarkMode,
                    currentCard = currentCard,
                    currentText = currentText,
                    currentSubtext = currentSubtext
                )
                3 -> RecurringTransactionsScreen(
                    isDarkMode = isDarkMode,
                    currentCard = currentCard,
                    currentText = currentText,
                    currentSubtext = currentSubtext
                )
                4 -> SavingsGoalsScreen(
                    isDarkMode = isDarkMode,
                    currentCard = currentCard,
                    currentText = currentText,
                    currentSubtext = currentSubtext
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    transactions: List<Transaction>,
    dailyBudget: Double,
    onUpdateDailyBudget: (Double) -> Unit,
    monthlyBudgetGoal: Double,
    onUpdateMonthlyBudget: (Double) -> Unit,
    onAddTransaction: (Transaction) -> Unit,
    onClearAllData: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color,
    onLock: () -> Unit
) {
    val context = LocalContext.current
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("") }
    var monthlyBudgetText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Food") }
    var selectedEmoji by remember { mutableStateOf("💰") }
    var showClearDialog by remember { mutableStateOf(false) }

    val savingsGoals = remember {
        mutableStateListOf<SavingsGoal>().apply {
            addAll(TransactionStorage.loadSavingsGoals(context))
        }
    }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoalForDeposit by remember { mutableStateOf<SavingsGoal?>(null) }

    val hasPasscode = remember(context) { !TransactionStorage.loadPasscode(context).isNullOrBlank() }
    val streakSummary = remember(transactions.size, transactions.map { it.date }, dailyBudget, hasPasscode) {
        StreakHelper.calculateStreakAndBadges(transactions, dailyBudget, hasPasscode)
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All App Data?", fontWeight = FontWeight.Bold, color = currentText) },
            text = { Text("This will delete all transactions, recurring items, savings goals, and budget limits so you can start fresh for testing.", color = currentSubtext) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                        savingsGoals.clear()
                        android.widget.Toast.makeText(context, "All transactions & budget values cleared!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Clear All", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

    if (showAddGoalDialog) {
        var goalTitle by remember { mutableStateOf("") }
        var goalTargetText by remember { mutableStateOf("") }
        var goalEmoji by remember { mutableStateOf("🎯") }
        var goalError by remember { mutableStateOf(false) }
        val goalEmojis = listOf("🎯", "🚗", "🏠", "💻", "✈️", "🎓", "📱", "🛡️", "🏖️", "💍")

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("New Savings Goal", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it; goalError = false },
                        label = { Text("Goal Title (e.g. Emergency Fund)") },
                        textStyle = LocalTextStyle.current.copy(color = currentText),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = currentText, unfocusedTextColor = currentText,
                            focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                            focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = goalTargetText,
                        onValueChange = { goalTargetText = it; goalError = false },
                        label = { Text("Target Amount (KSh)") },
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
                    Text("Select Icon", fontSize = 13.sp, color = currentSubtext)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(goalEmojis) { emoji ->
                            FilterChip(
                                selected = emoji == goalEmoji,
                                onClick = { goalEmoji = emoji },
                                label = { Text(emoji, fontSize = 16.sp) }
                            )
                        }
                    }
                    if (goalError) {
                        Text("Please enter a valid title and target amount.", color = Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = goalTargetText.toDoubleOrNull()
                        if (goalTitle.isNotBlank() && target != null && target > 0) {
                            val newGoal = SavingsGoal(
                                title = goalTitle.trim(),
                                targetAmount = target,
                                emoji = goalEmoji
                            )
                            savingsGoals.add(newGoal)
                            TransactionStorage.saveSavingsGoals(context, savingsGoals)
                            showAddGoalDialog = false
                        } else {
                            goalError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Create Goal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

    selectedGoalForDeposit?.let { goal ->
        var depositText by remember { mutableStateOf("") }
        var depositError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { selectedGoalForDeposit = null },
            title = { Text("Deposit to ${goal.title}", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current progress: ${formatKsh(goal.currentAmount)} / ${formatKsh(goal.targetAmount)}", fontSize = 13.sp, color = currentSubtext)
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it; depositError = false },
                        label = { Text("Amount to Deposit (KSh)") },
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
                    if (depositError) {
                        Text("Please enter a valid deposit amount.", color = Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = depositText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            val index = savingsGoals.indexOfFirst { it.id == goal.id }
                            if (index != -1) {
                                val updatedGoal = goal.copy(currentAmount = goal.currentAmount + amount)
                                savingsGoals[index] = updatedGoal
                                TransactionStorage.saveSavingsGoals(context, savingsGoals)
                            }
                            selectedGoalForDeposit = null
                        } else {
                            depositError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Deposit")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedGoalForDeposit = null }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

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

    // FINANCIAL HEALTH CALCULATION
    val calendar = java.util.Calendar.getInstance()
    val currentDayOfMonth = calendar.get(java.util.Calendar.DAY_OF_MONTH)
    val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

    var healthScore = 100
    if (monthlyIncome > 0) {
        val ratio = (monthlyExpenses / monthlyIncome) * 100
        if (ratio > 100) healthScore -= 45
        else if (ratio > 85) healthScore -= 30
        else if (ratio > 70) healthScore -= 15
    } else if (monthlyExpenses > 0) {
        healthScore -= 25
    }

    if (monthlyBudgetGoal > 0) {
        val expectedMaxSoFar = (monthlyBudgetGoal / daysInMonth) * currentDayOfMonth
        if (monthlyExpenses > monthlyBudgetGoal) healthScore -= 35
        else if (monthlyExpenses > expectedMaxSoFar) healthScore -= 15
    }

    if (dailyBudget > 0 && spentToday > dailyBudget) {
        healthScore -= 15
    }

    val finalScore = healthScore.coerceIn(5, 100)
    val (scoreRating, scoreColor, scoreEmoji) = when {
        finalScore >= 80 -> Triple("Excellent Pace", Green, "🌟")
        finalScore >= 60 -> Triple("Good Shape", Green, "👍")
        finalScore >= 40 -> Triple("Moderate Caution", Color(0xFFFF9F1C), "⚠️")
        else -> Triple("High Spending Alert", Red, "🚨")
    }

    val healthAdvice = when {
        monthlyTransactions.isEmpty() -> "No transactions logged this month. Add income & expenses to calculate insights!"
        monthlyBudgetGoal > 0 && monthlyExpenses > monthlyBudgetGoal -> "Exceeded monthly goal of ${formatKsh(monthlyBudgetGoal)}. Limit discretionary spending."
        monthlyIncome > 0 && monthlyExpenses > monthlyIncome -> "Expenses exceed income by ${formatKsh(monthlyExpenses - monthlyIncome)}. Watch out for high expenses."
        dailyBudget > 0 && spentToday > dailyBudget -> "Exceeded today's daily limit of ${formatKsh(dailyBudget)}. Try to spend less tomorrow."
        monthlyBudgetGoal > 0 -> {
            val remaining = monthlyBudgetGoal - monthlyExpenses
            val daysLeft = daysInMonth - currentDayOfMonth + 1
            "You have ${formatKsh(remaining)} remaining for the next $daysLeft days."
        }
        else -> "Your finances are looking stable. Keep tracking your daily expenses!"
    }

    fun addTransaction(isExpense: Boolean) {
        val amount = amountText.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            inputError = true
            return
        }

        val noteDesc = noteText.trim().ifBlank { selectedCategory }
        onAddTransaction(
            Transaction(
                amount = amount,
                isExpense = isExpense,
                note = noteDesc,
                category = selectedCategory,
                emoji = selectedEmoji
            )
        )
        android.widget.Toast.makeText(
            context,
            "Added ${if (isExpense) "Expense" else "Income"}: ${formatKsh(amount)} ($noteDesc) 🎉",
            android.widget.Toast.LENGTH_SHORT
        ).show()

        val newSpentToday = spentToday + if (isExpense) amount else 0.0
        if (dailyBudget > 0 && newSpentToday > dailyBudget) {
            NotificationHelper.sendBudgetAlert(
                context,
                "Daily Budget Exceeded!",
                "You have spent ${formatKsh(newSpentToday)} today, exceeding your daily limit of ${formatKsh(dailyBudget)}."
            )
        }
        val newMonthlyExpenses = monthlyExpenses + if (isExpense) amount else 0.0
        if (monthlyBudgetGoal > 0 && newMonthlyExpenses > monthlyBudgetGoal) {
            NotificationHelper.sendBudgetAlert(
                context,
                "Monthly Budget Goal Exceeded!",
                "Your monthly expenses have reached ${formatKsh(newMonthlyExpenses)}, exceeding your goal of ${formatKsh(monthlyBudgetGoal)}."
            )
        }

        if (isExpense) {
            val categoryBudgets = TransactionStorage.loadCategoryBudgets(context)
            val limit = categoryBudgets[selectedCategory]
            if (limit != null && limit > 0) {
                val currentCategorySpent = monthlyTransactions
                    .filter { it.isExpense && it.category.equals(selectedCategory, ignoreCase = true) }
                    .sumOf { it.amount }
                val newCategorySpent = currentCategorySpent + amount
                if (newCategorySpent > limit) {
                    NotificationHelper.sendBudgetAlert(
                        context,
                        "Category Limit Exceeded!",
                        "Your $selectedCategory spending reached ${formatKsh(newCategorySpent)}, exceeding your limit of ${formatKsh(limit)}."
                    )
                } else if (newCategorySpent >= limit * 0.8) {
                    NotificationHelper.sendBudgetAlert(
                        context,
                        "Category Budget Warning!",
                        "Your $selectedCategory spending reached 80% of your limit (${formatKsh(newCategorySpent)} / ${formatKsh(limit)})."
                    )
                }
            }
        }

        amountText = ""
        noteText = ""
        inputError = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                    color = currentSubtext,
                    fontSize = 14.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = currentCard,
                    modifier = Modifier.size(42.dp),
                    onClick = { showClearDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear all data",
                            tint = Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = currentCard,
                    modifier = Modifier.size(42.dp),
                    onClick = onToggleDarkMode
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = Green,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = currentCard,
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
                    color = currentCard,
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
            }
        }

        Spacer(Modifier.height(22.dp))

        // BALANCE CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Green),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Available Balance", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.2f)) {
                        Text("KES", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(formatKsh(balance), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(16.dp))
                Text("Your current recorded balance", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }

        // FINANCIAL HEALTH SCORE & INSIGHTS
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
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Green, modifier = Modifier.size(22.dp))
                        Text("Financial Health Score", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = scoreColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "$scoreEmoji $finalScore/100 ($scoreRating)",
                            color = scoreColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (finalScore / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = scoreColor,
                    trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = scoreColor, modifier = Modifier.size(18.dp))
                    Text(healthAdvice, fontSize = 13.sp, color = currentSubtext, lineHeight = 18.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // MONTHLY BURN RATE & FORECAST CARD
        BurnRateCard(
            transactions = transactions,
            monthlyBudgetGoal = monthlyBudgetGoal,
            isDarkMode = isDarkMode,
            currentCard = currentCard,
            currentText = currentText,
            currentSubtext = currentSubtext
        )

        Spacer(Modifier.height(18.dp))

        // STREAK & ACHIEVEMENTS CARD
        StreakCard(
            streakSummary = streakSummary,
            isDarkMode = isDarkMode,
            currentCard = currentCard,
            currentText = currentText,
            currentSubtext = currentSubtext
        )

        Spacer(Modifier.height(20.dp))

        // MONTHLY OVERVIEW
        Text("Monthly Overview", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = currentText)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(title = "Income", amount = monthlyIncome, color = Green, modifier = Modifier.weight(1f), currentCard = currentCard, currentSubtext = currentSubtext)
            SummaryCard(title = "Expenses", amount = monthlyExpenses, color = Red, modifier = Modifier.weight(1f), currentCard = currentCard, currentSubtext = currentSubtext)
        }

        if (categoryExpenses.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            Text("Spending by Category", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = currentText)
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = currentCard)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    categoryExpenses.forEach { (cat, amount) ->
                        val percentage = if (monthlyExpenses > 0) (amount / monthlyExpenses).toFloat().coerceIn(0f, 1f) else 0f
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CategoryBadge(iconKey = categoryToIconKey(cat), color = Green, size = 32.dp, iconSize = 16.dp)
                                    Text(cat, fontWeight = FontWeight.Medium, color = currentText, fontSize = 14.sp)
                                }
                                Text(formatKsh(amount), fontWeight = FontWeight.Bold, color = currentText, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { percentage },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = Green,
                                trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // SAVINGS VAULTS & GOALS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Savings Vaults & Goals", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = currentText)
            TextButton(onClick = { showAddGoalDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
                    Text("New Goal", color = Green, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (savingsGoals.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = currentCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Savings, contentDescription = null, tint = Green, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No Savings Goals Yet", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                    Spacer(Modifier.height(4.dp))
                    Text("Set up target vaults for emergency funds, tech, or trips.", fontSize = 13.sp, color = currentSubtext)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                savingsGoals.forEach { goal ->
                    val goalProgress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = currentCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(goal.emoji, fontSize = 22.sp)
                                    Column {
                                        Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentText)
                                        Text("${(goalProgress * 100).toInt()}% saved", fontSize = 12.sp, color = currentSubtext)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${formatKsh(goal.currentAmount)} / ${formatKsh(goal.targetAmount)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Green
                                    )
                                    IconButton(
                                        onClick = {
                                            savingsGoals.remove(goal)
                                            TransactionStorage.saveSavingsGoals(context, savingsGoals)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete Goal", tint = currentSubtext, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { goalProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = Green,
                                trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { selectedGoalForDeposit = goal },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("+ Deposit Funds", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // DAILY BUDGET
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentCard),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Daily Spending Limit", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = currentText)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Enter daily limit") },
                    textStyle = LocalTextStyle.current.copy(color = currentText),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = currentText, unfocusedTextColor = currentText,
                        focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                        focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val value = budgetText.toDoubleOrNull()
                        if (value != null && value > 0) {
                            onUpdateDailyBudget(value)
                            budgetText = ""
                            android.widget.Toast.makeText(context, "Daily limit set to ${formatKsh(value)}! ⚙️", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Daily Limit")
                }

                if (dailyBudget > 0) {
                    Spacer(Modifier.height(16.dp))
                    Text("Today's spending: ${formatKsh(spentToday)} / ${formatKsh(dailyBudget)}", color = currentText, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (spentToday > dailyBudget) Red else Green,
                        trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                    if (spentToday > dailyBudget) {
                        Spacer(Modifier.height(8.dp))
                        Text("You have exceeded your daily limit.", color = Red, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // MONTHLY BUDGET GOAL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentCard),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Monthly Budget Goal", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = currentText)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = monthlyBudgetText,
                    onValueChange = { monthlyBudgetText = it },
                    label = { Text("Enter monthly goal") },
                    textStyle = LocalTextStyle.current.copy(color = currentText),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = currentText, unfocusedTextColor = currentText,
                        focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                        focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val value = monthlyBudgetText.toDoubleOrNull()
                        if (value != null && value > 0) {
                            onUpdateMonthlyBudget(value)
                            monthlyBudgetText = ""
                            android.widget.Toast.makeText(context, "Monthly goal set to ${formatKsh(value)}! 🎯", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Monthly Goal")
                }

                if (monthlyBudgetGoal > 0) {
                    Spacer(Modifier.height(16.dp))
                    Text("Monthly spent: ${formatKsh(monthlyExpenses)} / ${formatKsh(monthlyBudgetGoal)}", color = currentText, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { monthlyProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (monthlyExpenses > monthlyBudgetGoal) Red else Green,
                        trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                    if (monthlyExpenses > monthlyBudgetGoal) {
                        Spacer(Modifier.height(8.dp))
                        Text("You have exceeded your monthly budget goal.", color = Red, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // ADD TRANSACTION
        Text("Add Transaction", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = currentText)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it; inputError = false },
            label = { Text("Amount (KSh e.g. 500)") },
            textStyle = LocalTextStyle.current.copy(color = currentText),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = currentText, unfocusedTextColor = currentText,
                focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Description (e.g. Lunch with friends)") },
            textStyle = LocalTextStyle.current.copy(color = currentText),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = currentText, unfocusedTextColor = currentText,
                focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text("Tag Emoji", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = currentText)
        Spacer(Modifier.height(8.dp))
        val transactionEmojis = listOf("💰", "🍕", "🚗", "🏠", "📱", "🛍️", "💡", "🎉", "☕", "🩺", "✈️", "🍔")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(transactionEmojis) { emoji ->
                FilterChip(
                    selected = emoji == selectedEmoji,
                    onClick = { selectedEmoji = emoji },
                    label = { Text(emoji, fontSize = 16.sp) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = currentText)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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
            Text("Please enter a valid amount greater than zero.", color = Red, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { addTransaction(false) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                Text("Income")
            }
            Button(onClick = { addTransaction(true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Text("Expense")
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    onEditTransaction: (Transaction, Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onClearAllTransactions: () -> Unit,
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    val context = LocalContext.current
    var filterCategory by remember { mutableStateOf("All") }
    var filterType by remember { mutableStateOf("All") }
    var filterDateRange by remember { mutableStateOf("All Time") }
    var searchQuery by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Transactions?", fontWeight = FontWeight.Bold, color = currentText) },
            text = { Text("Are you sure you want to delete all recorded transactions?", color = currentSubtext) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllTransactions()
                        android.widget.Toast.makeText(context, "All transactions cleared!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Clear All", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

    if (editingTransaction != null) {
        val txToEdit = editingTransaction!!
        var editAmountText by remember { mutableStateOf(txToEdit.amount.toInt().toString()) }
        var editNoteText by remember { mutableStateOf(txToEdit.note) }
        var editCategory by remember { mutableStateOf(txToEdit.category) }
        var editEmoji by remember { mutableStateOf(txToEdit.emoji) }
        var editIsExpense by remember { mutableStateOf(txToEdit.isExpense) }

        AlertDialog(
            onDismissRequest = { editingTransaction = null },
            title = { Text("Edit Transaction", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editAmountText,
                        onValueChange = { editAmountText = it },
                        label = { Text("Amount (KSh)") },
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
                    OutlinedTextField(
                        value = editNoteText,
                        onValueChange = { editNoteText = it },
                        label = { Text("Description") },
                        textStyle = LocalTextStyle.current.copy(color = currentText),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = currentText, unfocusedTextColor = currentText,
                            focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                            focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = editIsExpense,
                            onClick = { editIsExpense = true },
                            label = { Text("Expense") }
                        )
                        FilterChip(
                            selected = !editIsExpense,
                            onClick = { editIsExpense = false },
                            label = { Text("Income") }
                        )
                    }
                    Text("Category", fontSize = 12.sp, color = currentSubtext)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = cat == editCategory,
                                onClick = { editCategory = cat },
                                label = { Text(cat, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = editAmountText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            val updatedTx = txToEdit.copy(
                                amount = amount,
                                note = editNoteText.trim(),
                                category = editCategory,
                                emoji = editEmoji,
                                isExpense = editIsExpense
                            )
                            onEditTransaction(txToEdit, updatedTx)
                            editingTransaction = null
                        }
                    }
                ) {
                    Text("Save", color = Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTransaction = null }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("All Transactions", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = currentText)
                Spacer(Modifier.height(4.dp))
                Text("View and manage your recorded history.", color = currentSubtext, fontSize = 14.sp)
            }
            if (transactions.isNotEmpty()) {
                TextButton(onClick = { showClearDialog = true }) {
                    Text("Clear All", color = Red, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // DATE RANGE, TYPE & CATEGORY FILTERS
        val nowMs = System.currentTimeMillis()
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMs))
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val startOfWeekMs = calendar.timeInMillis

        val displayedTransactions = transactions.filter { tx ->
            val matchesCategory = filterCategory == "All" || filterCategory.equals(tx.category, ignoreCase = true)
            val matchesType = when (filterType) {
                "Income" -> !tx.isExpense
                "Expense" -> tx.isExpense
                else -> true
            }
            val matchesDate = when (filterDateRange) {
                "Today" -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(tx.date)) == todayStr
                "This Week" -> tx.date >= startOfWeekMs
                "This Month" -> isCurrentMonth(tx.date)
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() || tx.note.contains(searchQuery, ignoreCase = true) || tx.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesType && matchesDate && matchesQuery
        }

        val filteredIncome = displayedTransactions.filter { !it.isExpense }.sumOf { it.amount }
        val filteredExpense = displayedTransactions.filter { it.isExpense }.sumOf { it.amount }

        // SUMMARY CARD FOR FILTERED RESULTS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Filtered Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = currentText)
                    Text("${displayedTransactions.size} items", fontSize = 12.sp, color = currentSubtext)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Income", fontSize = 11.sp, color = currentSubtext)
                        Text(formatKsh(filteredIncome), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Green)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Expenses", fontSize = 11.sp, color = currentSubtext)
                        Text(formatKsh(filteredExpense), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Red)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Net Total", fontSize = 11.sp, color = currentSubtext)
                        val net = filteredIncome - filteredExpense
                        Text(formatKsh(net), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (net >= 0) Green else Red)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search transactions...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = currentSubtext) },
            textStyle = LocalTextStyle.current.copy(color = currentText),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = currentText, unfocusedTextColor = currentText,
                focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        Text("Time Range", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = currentText)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All Time", "Today", "This Week", "This Month").forEach { range ->
                FilterChip(
                    selected = filterDateRange == range,
                    onClick = { filterDateRange = range },
                    label = { Text(range, fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Filter by Type", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = currentText)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Income", "Expense").forEach { type ->
                FilterChip(
                    selected = filterType == type,
                    onClick = { filterType = type },
                    label = { Text(type, fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Filter by Category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = currentText)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            item {
                FilterChip(
                    selected = filterCategory == "All",
                    onClick = { filterCategory = "All" },
                    label = { Text("All", fontSize = 12.sp) }
                )
            }
            items(categories) { cat ->
                FilterChip(
                    selected = filterCategory == cat,
                    onClick = { filterCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (displayedTransactions.isEmpty()) {
            Spacer(Modifier.height(40.dp))
            EmptyStateCard(
                icon = Icons.Rounded.Receipt,
                title = "No transactions found",
                subtitle = "Try adjusting your filters or search query."
            )
        } else {
            displayedTransactions.forEach { transaction ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = currentCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${transaction.emoji} ${transaction.note.ifBlank { if (transaction.isExpense) "Expense" else "Income" }}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = currentText
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(transaction.category, color = Green, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    Text("•", color = Color.Gray, fontSize = 11.sp)
                                    Text(timeOf(transaction.date), color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = (if (transaction.isExpense) "- " else "+ ") + formatKsh(transaction.amount),
                                color = if (transaction.isExpense) Red else Green,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = { editingTransaction = transaction },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit transaction",
                                    tint = Green.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteTransaction(transaction) },
                                modifier = Modifier.size(30.dp)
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

@Composable
fun SummaryCard(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier,
    currentCard: Color,
    currentSubtext: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = currentCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = currentSubtext, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text(formatKsh(amount), color = color, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}
