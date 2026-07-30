package com.example.data

import kotlinx.coroutines.flow.Flow

class RechargeRepository(
    private val transactionDao: RechargeTransactionDao,
    private val rewardDao: RewardRecordDao
) {

    val allTransactions: Flow<List<RechargeTransaction>> = transactionDao.getAllTransactions()
    val allRewardRecords: Flow<List<RewardRecord>> = rewardDao.getAllRewardRecords()
    val totalRewardPoints: Flow<Int?> = rewardDao.getTotalRewardPoints()

    suspend fun insertTransaction(transaction: RechargeTransaction): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Int) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun clearAll() {
        transactionDao.clearAllTransactions()
        rewardDao.clearAllRewardRecords()
    }

    suspend fun insertRewardRecord(record: RewardRecord): Long {
        return rewardDao.insertRewardRecord(record)
    }
}
