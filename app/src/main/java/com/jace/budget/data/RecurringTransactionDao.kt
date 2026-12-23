package com.jace.budget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions")
    fun getAllRecurring(): List<RecurringTransactionEntity>

    @Query("SELECT * FROM recurring_transactions")
    fun observeAllRecurring(): Flow<List<RecurringTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRecurring(item: RecurringTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<RecurringTransactionEntity>)

    @Delete
    fun deleteRecurring(item: RecurringTransactionEntity)

    @Query("DELETE FROM recurring_transactions WHERE id = :id")
    fun deleteById(id: String)

    @Query("DELETE FROM recurring_transactions")
    fun deleteAll()
}
