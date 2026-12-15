package com.jace.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jace.budget.ui.components.EmptyStateCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecurringTransactionsScreen(
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    val context = LocalContext.current
    val recurringList = remember {
        mutableStateListOf<RecurringTransaction>().apply {
            addAll(TransactionStorage.loadRecurring(context))
        }
    }

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food") }
    var selectedInterval by remember { mutableStateOf("Monthly") }
    var inputError by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = Green, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Recurring Transactions", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = currentText)
            }
            Spacer(Modifier.height(4.dp))
            Text("Automatically log fixed expenses or income like rent or salary.", fontSize = 13.sp, color = currentSubtext)
        }

        // Add Recurring Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = currentCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Recurring Transaction", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it; inputError = false },
                        label = { Text("Amount (KSh)") },
                        textStyle = LocalTextStyle.current.copy(color = currentText),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = currentText, unfocusedTextColor = currentText,
                            focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                            focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Description (e.g. Rent, Salary)") },
                        textStyle = LocalTextStyle.current.copy(color = currentText),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = currentText, unfocusedTextColor = currentText,
                            focusedBorderColor = Green, unfocusedBorderColor = currentSubtext,
                            focusedLabelColor = Green, unfocusedLabelColor = currentSubtext, cursorColor = Green
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = currentText)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = cat == selectedCategory,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Interval", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = currentText)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Monthly", "Weekly").forEach { interval ->
                            FilterChip(
                                selected = interval == selectedInterval,
                                onClick = { selectedInterval = interval },
                                label = { Text(interval) }
                            )
                        }
                    }

                    if (inputError) {
                        Spacer(Modifier.height(8.dp))
                        Text("Please enter a valid amount greater than zero.", color = Red, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                val amt = amountText.toDoubleOrNull()
                                if (amt != null && amt > 0) {
                                    val newRec = RecurringTransaction(
                                        amount = amt,
                                        isExpense = false,
                                        note = noteText.ifBlank { "Income" },
                                        category = selectedCategory,
                                        interval = selectedInterval
                                    )
                                    recurringList.add(newRec)
                                    TransactionStorage.saveRecurring(context, recurringList)
                                    amountText = ""
                                    noteText = ""
                                } else {
                                    inputError = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Green)
                        ) {
                            Text("Add Income")
                        }
                        Button(
                            onClick = {
                                val amt = amountText.toDoubleOrNull()
                                if (amt != null && amt > 0) {
                                    val newRec = RecurringTransaction(
                                        amount = amt,
                                        isExpense = true,
                                        note = noteText.ifBlank { "Expense" },
                                        category = selectedCategory,
                                        interval = selectedInterval
                                    )
                                    recurringList.add(newRec)
                                    TransactionStorage.saveRecurring(context, recurringList)
                                    amountText = ""
                                    noteText = ""
                                } else {
                                    inputError = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Red)
                        ) {
                            Text("Add Expense")
                        }
                    }
                }
            }
        }

        item {
            Text("Active Recurring Items", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = currentText)
        }

        if (recurringList.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Repeat,
                    title = "No Recurring Transactions",
                    subtitle = "Add recurring bills or income to automate your tracking."
                )
            }
        } else {
            items(recurringList) { rec ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = currentCard),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.note, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentText)
                            Spacer(Modifier.height(4.dp))
                            Text("${rec.category} • ${rec.interval}", fontSize = 13.sp, color = currentSubtext)
                            Spacer(Modifier.height(2.dp))
                            Text("Last: ${dateFormat.format(Date(rec.lastProcessedDate))}", fontSize = 11.sp, color = currentSubtext)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = (if (rec.isExpense) "-" else "+") + formatKsh(rec.amount),
                                fontWeight = FontWeight.Bold,
                                color = if (rec.isExpense) Red else Green,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(onClick = {
                                recurringList.remove(rec)
                                TransactionStorage.saveRecurring(context, recurringList)
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = currentSubtext)
                            }
                        }
                    }
                }
            }
        }
    }
}
