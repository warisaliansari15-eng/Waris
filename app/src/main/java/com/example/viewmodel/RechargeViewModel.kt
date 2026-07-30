package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.RechargeRepository
import com.example.data.RechargeTransaction
import com.example.data.RewardRecord
import com.example.model.Operator
import com.example.model.RechargePlan
import com.example.model.RechargePlanRepository
import com.example.model.RewardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class RechargeUiState(
    val currentTab: Int = 0,
    val mobileNumber: String = "",
    val selectedOperator: Operator = Operator.JIO,
    val selectedPlan: RechargePlan? = RechargePlanRepository.jioPlans.find { it.amount == 239 },
    val hasPaid: Boolean = false,
    val mobileError: String? = null,
    val earnedPointsToShow: Int? = null,
    val unlockedRewardToShow: String? = null
)

class RechargeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RechargeUiState())
    val uiState: StateFlow<RechargeUiState> = _uiState.asStateFlow()

    private val _transactions = MutableStateFlow<List<RechargeTransaction>>(emptyList())
    val transactions: StateFlow<List<RechargeTransaction>> = _transactions.asStateFlow()

    private val _rewardRecords = MutableStateFlow<List<RewardRecord>>(emptyList())
    val rewardRecords: StateFlow<List<RewardRecord>> = _rewardRecords.asStateFlow()

    private val _totalPoints = MutableStateFlow(0)
    val totalPoints: StateFlow<Int> = _totalPoints.asStateFlow()

    private var repository: RechargeRepository? = null

    fun initDatabase(context: Context) {
        if (repository == null) {
            val database = AppDatabase.getDatabase(context)
            val repo = RechargeRepository(database.rechargeTransactionDao(), database.rewardRecordDao())
            repository = repo

            viewModelScope.launch {
                repo.allTransactions.collect { list ->
                    _transactions.value = list
                }
            }

            viewModelScope.launch {
                repo.allRewardRecords.collect { list ->
                    _rewardRecords.value = list
                }
            }

            viewModelScope.launch {
                repo.totalRewardPoints.collect { total ->
                    _totalPoints.value = total ?: 0
                }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(currentTab = tabIndex)
    }

    fun onMobileNumberChanged(number: String) {
        val filtered = number.filter { it.isDigit() }.take(10)
        val error = when {
            filtered.isNotEmpty() && filtered.length < 10 -> "Mobile number must be 10 digits"
            else -> null
        }
        _uiState.value = _uiState.value.copy(
            mobileNumber = filtered,
            mobileError = error
        )
    }

    fun selectOperator(operator: Operator) {
        val plans = RechargePlanRepository.getPlansForOperator(operator)
        val currentPlan = _uiState.value.selectedPlan
        val newPlan = plans.find { it.amount == currentPlan?.amount } ?: plans.firstOrNull()

        _uiState.value = _uiState.value.copy(
            selectedOperator = operator,
            selectedPlan = newPlan
        )
    }

    fun selectPlan(plan: RechargePlan, navigateToPayment: Boolean = true) {
        _uiState.value = _uiState.value.copy(
            selectedOperator = plan.operator,
            selectedPlan = plan,
            currentTab = if (navigateToPayment) 2 else _uiState.value.currentTab
        )
    }

    fun setHasPaid(paid: Boolean) {
        _uiState.value = _uiState.value.copy(hasPaid = paid)
    }

    fun setupRechargeAgain(mobileNumber: String, operator: Operator) {
        val plans = RechargePlanRepository.getPlansForOperator(operator)
        _uiState.value = _uiState.value.copy(
            mobileNumber = mobileNumber,
            selectedOperator = operator,
            selectedPlan = plans.firstOrNull(),
            currentTab = 1,
            mobileError = null
        )
    }

    fun dismissPointsDialog() {
        _uiState.value = _uiState.value.copy(earnedPointsToShow = null)
    }

    fun dismissRewardDialog() {
        _uiState.value = _uiState.value.copy(unlockedRewardToShow = null)
    }

    fun getWhatsAppMessageText(): String {
        val state = _uiState.value
        val number = if (state.mobileNumber.length == 10) state.mobileNumber else "Not Provided"
        val opName = state.selectedOperator.displayName
        val planAmount = state.selectedPlan?.amount?.toString() ?: "Not Selected"

        return """
Ahmad Mobile Shop

Mobile Number: $number
Operator: $opName
Recharge Plan: ₹$planAmount

Payment Status: Paid
        """.trimIndent()
    }

    fun sendOnWhatsApp(context: Context) {
        val state = _uiState.value
        if (!state.hasPaid) {
            Toast.makeText(context, "Please check 'I Have Paid' before sending on WhatsApp", Toast.LENGTH_LONG).show()
            return
        }

        if (state.mobileNumber.length != 10) {
            Toast.makeText(context, "Please enter a valid 10-digit mobile number in Recharge Screen", Toast.LENGTH_LONG).show()
            return
        }

        val plan = state.selectedPlan
        if (plan != null) {
            val pointsEarned = RewardRepository.calculateRewardPoints(plan.amount)
            val prevPoints = _totalPoints.value
            val newTotalPoints = prevPoints + pointsEarned

            // Check if any reward milestone was reached with this purchase
            var rewardUnlockedText: String? = null
            if (prevPoints < 50 && newTotalPoints >= 50) {
                rewardUnlockedText = "🎁 ₹50 Accessories Discount"
            } else if (prevPoints < 100 && newTotalPoints >= 100) {
                rewardUnlockedText = "🎁 Free Tempered Glass"
            } else if (prevPoints < 200 && newTotalPoints >= 200) {
                rewardUnlockedText = "🎁 Free Neckband"
            }

            // Save transaction & reward to local Room database
            viewModelScope.launch {
                repository?.insertTransaction(
                    RechargeTransaction(
                        mobileNumber = state.mobileNumber,
                        operatorName = state.selectedOperator.displayName,
                        amount = plan.amount,
                        validity = plan.validity,
                        dataPerDay = plan.dataPerDay,
                        timestamp = System.currentTimeMillis(),
                        status = "Paid"
                    )
                )

                if (pointsEarned > 0) {
                    repository?.insertRewardRecord(
                        RewardRecord(
                            mobileNumber = state.mobileNumber,
                            planDetails = "${state.selectedOperator.displayName} ₹${plan.amount} Plan",
                            pointsEarned = pointsEarned,
                            totalPointsAfter = newTotalPoints,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }

            // Trigger Popups
            _uiState.value = _uiState.value.copy(
                earnedPointsToShow = if (pointsEarned > 0) pointsEarned else null,
                unlockedRewardToShow = rewardUnlockedText
            )
        }

        val targetPhone = "919621104700"
        val messageText = getWhatsAppMessageText()

        try {
            val encodedMessage = URLEncoder.encode(messageText, StandardCharsets.UTF_8.toString())
            val whatsappUri = Uri.parse("https://api.whatsapp.com/send?phone=$targetPhone&text=$encodedMessage")

            val intent = Intent(Intent.ACTION_VIEW, whatsappUri).apply {
                setPackage("com.whatsapp")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }

            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                val browserIntent = Intent(Intent.ACTION_VIEW, whatsappUri).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(browserIntent)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to launch WhatsApp: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository?.deleteTransaction(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository?.clearAll()
        }
    }

    fun makePhoneCall(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:9621104700")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open dialer: 9621104700", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMaps(context: Context) {
        try {
            val gmmIntentUri = Uri.parse("geo:0,0?q=Leduwa+Mahuwa+Bakhira+Sant+Kabir+Nagar")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(mapIntent)
        } catch (e: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=Leduwa+Mahuwa+Bakhira+Sant+Kabir+Nagar")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(webIntent)
        }
    }
}
