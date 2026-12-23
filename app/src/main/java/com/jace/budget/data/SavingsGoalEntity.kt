package com.jace.budget.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jace.budget.SavingsGoal

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val emoji: String
) {
    fun toDomainModel(): SavingsGoal = SavingsGoal(
        id = id,
        title = title,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        emoji = emoji
    )

    companion object {
        fun fromDomainModel(domain: SavingsGoal): SavingsGoalEntity = SavingsGoalEntity(
            id = domain.id,
            title = domain.title,
            targetAmount = domain.targetAmount,
            currentAmount = domain.currentAmount,
            emoji = domain.emoji
        )
    }
}
