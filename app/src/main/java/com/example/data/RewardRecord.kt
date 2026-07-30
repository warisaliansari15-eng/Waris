package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reward_history")
data class RewardRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mobileNumber: String,
    val planDetails: String, // e.g. "Jio ₹349 Plan"
    val pointsEarned: Int,
    val totalPointsAfter: Int,
    val timestamp: Long = System.currentTimeMillis()
)
