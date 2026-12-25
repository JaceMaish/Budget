package com.jace.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Savings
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
import com.jace.budget.ui.components.EmptyStateCard

@Composable
fun SavingsGoalsScreen(
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    val context = LocalContext.current
    val goalsList = remember {
        mutableStateListOf<SavingsGoal>().apply {
            addAll(TransactionStorage.loadSavingsGoals(context))
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoalForDeposit by remember { mutableStateOf<SavingsGoal?>(null) }
    var depositAmountText by remember { mutableStateOf("") }

    val totalSaved = goalsList.sumOf { it.currentAmount }
    val totalTarget = goalsList.sumOf { it.targetAmount }
    val overallProgress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f

    if (showAddDialog) {
        var goalTitle by remember { mutableStateOf("") }
        var goalTargetText by remember { mutableStateOf("") }
        var goalEmoji by remember { mutableStateOf("🎯") }
        var goalError by remember { mutableStateOf(false) }
        val goalEmojis = listOf("🎯", "🚗", "🏠", "💻", "✈️", "🎓", "📱", "🛡️", "🏖️", "💍")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Goal Jar", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it; goalError = false },
                        label = { Text("Goal Name (e.g. Emergency Fund)") },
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
                    Text("Select Emoji", fontSize = 12.sp, color = currentSubtext)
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
                TextButton(
                    onClick = {
                        val target = goalTargetText.toDoubleOrNull()
                        if (goalTitle.isNotBlank() && target != null && target > 0) {
                            val newGoal = SavingsGoal(
                                title = goalTitle.trim(),
                                targetAmount = target,
                                currentAmount = 0.0,
                                emoji = goalEmoji
                            )
                            goalsList.add(newGoal)
                            TransactionStorage.saveSavingsGoals(context, goalsList)
                            showAddDialog = false
                        } else {
                            goalError = true
                        }
                    }
                ) {
                    Text("Create Jar", color = Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = currentSubtext)
                }
            },
            containerColor = currentCard
        )
    }

    if (selectedGoalForDeposit != null) {
        val goal = selectedGoalForDeposit!!
        AlertDialog(
            onDismissRequest = { selectedGoalForDeposit = null },
            title = { Text("Deposit to ${goal.title}", fontWeight = FontWeight.Bold, color = currentText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Current Saved: ${formatKsh(goal.currentAmount)} / ${formatKsh(goal.targetAmount)}",
                        color = currentSubtext,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = depositAmountText,
                        onValueChange = { depositAmountText = it },
                        label = { Text("Deposit Amount (KSh)") },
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
                        val deposit = depositAmountText.toDoubleOrNull()
                        if (deposit != null && deposit > 0) {
                            val index = goalsList.indexOf(goal)
                            if (index != -1) {
                                val updatedGoal = goal.copy(currentAmount = goal.currentAmount + deposit)
                                goalsList[index] = updatedGoal
                                TransactionStorage.saveSavingsGoals(context, goalsList)
                            }
                            selectedGoalForDeposit = null
                            depositAmountText = ""
                        }
                    }
                ) {
                    Text("Add Funds", color = Green, fontWeight = FontWeight.Bold)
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Savings, contentDescription = null, tint = Green, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Savings Goals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = currentText)
                        Spacer(Modifier.height(2.dp))
                        Text("Track your goal jars and savings progress.", fontSize = 13.sp, color = currentSubtext)
                    }
                }

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Jar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // OVERALL SAVINGS SUMMARY CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = currentCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Total Saved Across Goals", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(formatKsh(totalSaved), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Green)
                        Text("Target: ${formatKsh(totalTarget)}", fontSize = 13.sp, color = currentSubtext)
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { overallProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Green,
                        trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                    )
                }
            }
        }

        item {
            Text("Goal Jars (${goalsList.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = currentText)
        }

        if (goalsList.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Savings,
                    title = "No Savings Goals Yet",
                    subtitle = "Tap 'New Jar' above to create your first goal jar like Emergency Fund or New Laptop!"
                )
            }
        } else {
            items(goalsList) { goal ->
                val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                val isCompleted = goal.currentAmount >= goal.targetAmount

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = currentCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isDarkMode) LightGreen else Color(0xFFE4F3ED)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(goal.emoji, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "${formatKsh(goal.currentAmount)} / ${formatKsh(goal.targetAmount)}",
                                        fontSize = 13.sp,
                                        color = currentSubtext
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { selectedGoalForDeposit = goal },
                                    colors = ButtonDefaults.buttonColors(containerColor = Green.copy(alpha = 0.15f), contentColor = Green),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("+ Deposit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = {
                                        goalsList.remove(goal)
                                        TransactionStorage.saveSavingsGoals(context, goalsList)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete Goal",
                                        tint = Color.Gray.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isCompleted) Green else Green,
                                trackColor = if (isDarkMode) LightGreen else Color(0xFFE4F3ED)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isCompleted) Green else currentText
                            )
                        }

                        if (isCompleted) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = Green.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "🎉 Goal Completed!",
                                    color = Green,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
