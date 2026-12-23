package com.jace.budget.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jace.budget.RecurringTransaction

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey
    val id: String,
    val amount: Double,
    val isExpense: Boolean,
    val note: String,
    val category: String,
    val interval: String,
    val lastProcessedDate: Long
) {
    fun toDomainModel(): RecurringTransaction = RecurringTransaction(
        id = id,
        amount = amount,
        isExpense = isExpense,
        note = note,
        category = category,
        interval = interval,
        lastProcessedDate = lastProcessedDate
    )

    companion object {
        fun fromDomainModel(domain: RecurringTransaction): RecurringTransactionEntity = RecurringTransactionEntity(
            id = domain.id,
            amount = domain.amount,
            isExpense = domain.isExpense,
            note = domain.note,
            category = domain.category,
            interval = domain.interval,
            lastProcessedDate = domain.lastProcessedDate
        )
    }
}
