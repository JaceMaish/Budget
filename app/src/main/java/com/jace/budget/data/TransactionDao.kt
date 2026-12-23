package com.jace.budget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(transactions: List<TransactionEntity>)

    @Delete
    fun deleteTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE date = :date AND amount = :amount AND note = :note")
    fun deleteMatching(date: Long, amount: Double, note: String)

    @Query("DELETE FROM transactions")
    fun deleteAll()
}
