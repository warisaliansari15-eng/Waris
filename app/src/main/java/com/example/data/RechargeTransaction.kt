package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recharge_transactions")
data class RechargeTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mobileNumber: String,
    val operatorName: String,
    val amount: Int,
    val validity: String,
    val dataPerDay: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Paid"
)
