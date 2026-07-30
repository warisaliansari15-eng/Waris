package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RechargeTransactionDao {

    @Query("SELECT * FROM recharge_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<RechargeTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: RechargeTransaction): Long

    @Query("DELETE FROM recharge_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)

    @Query("DELETE FROM recharge_transactions")
    suspend fun clearAllTransactions()
}
