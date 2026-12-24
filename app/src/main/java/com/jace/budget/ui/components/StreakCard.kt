package com.jace.budget.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jace.budget.Badge
import com.jace.budget.Green
import com.jace.budget.LightGreen
import com.jace.budget.StreakSummary

@Composable
fun StreakCard(
    streakSummary: StreakSummary,
    isDarkMode: Boolean,
    currentCard: Color,
    currentText: Color,
    currentSubtext: Color
) {
    var selectedBadge by remember { mutableStateOf<Badge?>(null) }

    if (selectedBadge != null) {
        val badge = selectedBadge!!
        AlertDialog(
            onDismissRequest = { selectedBadge = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(badge.icon, fontSize = 28.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(badge.title, fontWeight = FontWeight.Bold, color = currentText)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(badge.description, color = currentSubtext, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = if (badge.isUnlocked) Green.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (badge.isUnlocked) "Unlocked ✓" else "Locked 🔒",
                            color = if (badge.isUnlocked) Green else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBadge = null }) {
                    Text("OK", color = Green, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = currentCard
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = currentCard),
        shape = RoundedCornerShape(18.dp)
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isDarkMode) LightGreen else Color(0xFFE4F3ED)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔥", fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${streakSummary.currentStreak} Day Savings Streak!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = currentText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Best Streak: ${streakSummary.bestStreak} days",
                            fontSize = 12.sp,
                            color = currentSubtext
                        )
                    }
                }

                Surface(
                    color = Green.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${streakSummary.badges.count { it.isUnlocked }}/${streakSummary.badges.size} Badges",
                        color = Green,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = currentSubtext.copy(alpha = 0.15f))
            Spacer(Modifier.height(14.dp))

            Text("Achievement Badges", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = currentSubtext)
            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(streakSummary.badges) { badge ->
                    Card(
                        modifier = Modifier
                            .width(88.dp)
                            .alpha(if (badge.isUnlocked) 1.0f else 0.45f)
                            .clickable { selectedBadge = badge },
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) (if (isDarkMode) Color(0xFF22332A) else Color(0xFFEEF8F4)) else (if (isDarkMode) Color(0xFF1F2422) else Color(0xFFF0F0F0))
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(badge.icon, fontSize = 26.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = badge.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = currentText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
