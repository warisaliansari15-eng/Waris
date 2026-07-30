package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardRecordDao {

    @Query("SELECT * FROM reward_history ORDER BY timestamp DESC")
    fun getAllRewardRecords(): Flow<List<RewardRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewardRecord(record: RewardRecord): Long

    @Query("SELECT SUM(pointsEarned) FROM reward_history")
    fun getTotalRewardPoints(): Flow<Int?>

    @Query("DELETE FROM reward_history")
    suspend fun clearAllRewardRecords()
}
