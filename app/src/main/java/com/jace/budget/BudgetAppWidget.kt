package com.jace.budget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.text.NumberFormat
import java.util.Locale

class BudgetAppWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val transactions = TransactionStorage.load(context)
        val income = transactions.filter { !it.isExpense }.sumOf { it.amount }
        val expense = transactions.filter { it.isExpense }.sumOf { it.amount }
        val balance = income - expense
        val formattedBalance = "KSh " + NumberFormat.getNumberInstance(Locale("en", "KE")).format(balance)

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(android.graphics.Color.parseColor("#0F1412")))
                        .padding(16.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                ) {
                    Text(
                        text = "💳 MyBudget",
                        style = TextStyle(
                            color = ColorProvider(android.graphics.Color.parseColor("#2EC4B6")),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = formattedBalance,
                        style = TextStyle(
                            color = ColorProvider(android.graphics.Color.parseColor("#F1F5F3")),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = "Tap to open",
                        style = TextStyle(
                            color = ColorProvider(android.graphics.Color.parseColor("#A0AEA8")),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

class BudgetAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BudgetAppWidget()
}
