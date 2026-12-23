package com.jace.budget.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jace.budget.Transaction

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val date: Long,
    val category: String,
    val emoji: String
) {
    fun toDomainModel(): Transaction = Transaction(
        amount = amount,
        isExpense = isExpense,
        note = note,
        date = date,
        category = category,
        emoji = emoji
    )

    companion object {
        fun fromDomainModel(domain: Transaction): TransactionEntity = TransactionEntity(
            amount = domain.amount,
            isExpense = domain.isExpense,
            note = domain.note,
            date = domain.date,
            category = domain.category,
            emoji = domain.emoji
        )
    }
}
