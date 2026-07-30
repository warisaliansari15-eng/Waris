package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AmsLogoEmblem
import com.example.ui.components.PointsEarnedDialog
import com.example.ui.components.RewardUnlockedDialog
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.theme.AhmadMobileShopTheme
import com.example.ui.theme.GreenPrimary
import com.example.viewmodel.RechargeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AhmadMobileShopTheme {
                AhmadMobileShopApp()
            }
        }
    }
}

enum class NavigationTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    RECHARGE("Recharge", Icons.Filled.Smartphone, Icons.Outlined.Smartphone),
    PAYMENT("Payment", Icons.Filled.QrCode, Icons.Outlined.QrCode),
    HISTORY("History", Icons.Filled.History, Icons.Outlined.History),
    CONTACT("Contact", Icons.Filled.Phone, Icons.Outlined.Phone)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhmadMobileShopApp(
    viewModel: RechargeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val rewardRecords by viewModel.rewardRecords.collectAsStateWithLifecycle()
    val totalPoints by viewModel.totalPoints.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initDatabase(context)
    }

    // Render Popups when triggered
    uiState.earnedPointsToShow?.let { points ->
        PointsEarnedDialog(
            pointsEarned = points,
            onDismiss = { viewModel.dismissPointsDialog() }
        )
    }

    uiState.unlockedRewardToShow?.let { rewardTitle ->
        RewardUnlockedDialog(
            rewardTitle = rewardTitle,
            onDismiss = { viewModel.dismissRewardDialog() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        AmsLogoEmblem(size = 38)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ahmad Mobile Shop",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Leduwa • 9621104700",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.makePhoneCall(context) }) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Shop",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationTab.values().forEachIndexed { index, tab ->
                    val isSelected = uiState.currentTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GreenPrimary,
                            selectedTextColor = GreenPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (uiState.currentTab) {
                0 -> HomeScreen(
                    totalPoints = totalPoints,
                    onNavigateToTab = { viewModel.selectTab(it) },
                    onSelectPlanAndPay = { plan ->
                        viewModel.selectPlan(plan, navigateToPayment = true)
                    }
                )

                1 -> RechargeScreen(
                    mobileNumber = uiState.mobileNumber,
                    mobileError = uiState.mobileError,
                    selectedOperator = uiState.selectedOperator,
                    selectedPlan = uiState.selectedPlan,
                    onMobileNumberChanged = { viewModel.onMobileNumberChanged(it) },
                    onOperatorSelected = { viewModel.selectOperator(it) },
                    onPlanSelected = { plan ->
                        viewModel.selectPlan(plan, navigateToPayment = true)
                    }
                )

                2 -> PaymentScreen(
                    mobileNumber = uiState.mobileNumber,
                    selectedOperator = uiState.selectedOperator,
                    selectedPlan = uiState.selectedPlan,
                    hasPaid = uiState.hasPaid,
                    onHasPaidChanged = { viewModel.setHasPaid(it) },
                    onSendWhatsApp = { viewModel.sendOnWhatsApp(context) },
                    onNavigateToRecharge = { viewModel.selectTab(1) }
                )

                3 -> HistoryScreen(
                    transactions = transactions,
                    rewardRecords = rewardRecords,
                    totalPoints = totalPoints,
                    onDeleteTransaction = { viewModel.deleteTransaction(it) },
                    onClearAllHistory = { viewModel.clearHistory() },
                    onRechargeAgain = { number, operator ->
                        viewModel.setupRechargeAgain(number, operator)
                    },
                    onNavigateToRecharge = { viewModel.selectTab(1) }
                )

                4 -> ContactScreen(
                    onCallClick = { viewModel.makePhoneCall(context) },
                    onWhatsAppClick = { viewModel.sendOnWhatsApp(context) },
                    onMapClick = { viewModel.openMaps(context) }
                )
            }
        }
    }
}
