package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Operator
import com.example.model.RechargePlan
import com.example.model.RechargePlanRepository
import com.example.model.RewardLevel
import com.example.model.RewardRepository
import com.example.ui.components.AmsHeaderBanner
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenPrimaryContainer

@Composable
fun HomeScreen(
    totalPoints: Int,
    onNavigateToTab: (Int) -> Unit,
    onSelectPlanAndPay: (RechargePlan) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLevel = RewardLevel.getLevel(totalPoints)

    // Animated progress bar calculation
    val progress = remember(totalPoints) {
        when (currentLevel) {
            RewardLevel.BRONZE -> (totalPoints / 50f).coerceIn(0f, 1f)
            RewardLevel.SILVER -> ((totalPoints - 50) / 50f).coerceIn(0f, 1f)
            RewardLevel.GOLD -> ((totalPoints - 100) / 100f).coerceIn(0f, 1f)
            RewardLevel.PLATINUM -> 1f
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "Reward Progress"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Header Banner with AMS Logo
        item {
            AmsHeaderBanner(
                onRechargeClick = { onNavigateToTab(1) }
            )
        }

        // ==========================================
        // 🏆 MY REWARD POINTS (GREEN GRADIENT CARD)
        // ==========================================
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTab(3) }
                    .shadow(6.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF005224),
                                    Color(0xFF006D32),
                                    Color(0xFF00A859)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🏆",
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "My Reward Points",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Recharge ≥ ₹349 to earn points",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            // Total Points Chip
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Total Points",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "$totalPoints",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = GoldStar
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Current Level Badge Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Current Level : ${currentLevel.icon} ${currentLevel.title}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = if (currentLevel == RewardLevel.PLATINUM) "Max Level!" else "$totalPoints / ${currentLevel.nextThreshold} pts",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Animated Progress Bar
                        LinearProgressIndicator(
                            progress = animatedProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = GoldStar,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Level Tier Indicators (Bronze, Silver, Gold, Platinum)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RewardTierChip("🥉 Bronze\n(0-49)", active = currentLevel == RewardLevel.BRONZE)
                            RewardTierChip("🥈 Silver\n(50-99)", active = currentLevel == RewardLevel.SILVER)
                            RewardTierChip("🥇 Gold\n(100-199)", active = currentLevel == RewardLevel.GOLD)
                            RewardTierChip("💎 Platinum\n(200+)", active = currentLevel == RewardLevel.PLATINUM)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick View Rewards Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Reward Perks & History",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Navigation Grid
        item {
            Column {
                Text(
                    text = "Quick Actions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "Mobile Recharge",
                        subtitle = "Jio, Airtel, Vi, BSNL",
                        icon = Icons.Default.Smartphone,
                        backgroundColor = GreenPrimaryContainer,
                        iconColor = GreenPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(1) }
                    )

                    QuickActionCard(
                        title = "Payment QR",
                        subtitle = "Scan & Pay UPI",
                        icon = Icons.Default.QrCode,
                        backgroundColor = Color(0xFFE3F2FD),
                        iconColor = Color(0xFF1976D2),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(2) }
                    )

                    QuickActionCard(
                        title = "Reward Perks",
                        subtitle = "$totalPoints Points Earned",
                        icon = Icons.Default.EmojiEvents,
                        backgroundColor = Color(0xFFFFF8E1),
                        iconColor = Color(0xFFE65100),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(3) }
                    )
                }
            }
        }

        // Supported Operators
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Supported Operators",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        OperatorBadge(Operator.JIO)
                        OperatorBadge(Operator.AIRTEL)
                        OperatorBadge(Operator.VI)
                        OperatorBadge(Operator.BSNL)
                    }
                }
            }
        }

        // Popular Recharge Plans Preview
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Plans (Points Included)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    TextButton(onClick = { onNavigateToTab(1) }) {
                        Text(
                            text = "View All",
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val featuredPlans = listOf(
                    RechargePlanRepository.jioPlans[4], // Jio 349 (3 pts)
                    RechargePlanRepository.jioPlans[5], // Jio 399 (4 pts)
                    RechargePlanRepository.airtelPlans[3], // Airtel 349 (3 pts)
                    RechargePlanRepository.viPlans[3] // Vi 349 (3 pts)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredPlans) { plan ->
                        FeaturedPlanCard(
                            plan = plan,
                            onSelect = { onSelectPlanAndPay(plan) }
                        )
                    }
                }
            }
        }

        // Shop Contact Mini Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7F4))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GreenPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Shop",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ahmad Mobile Shop",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                        Text(
                            text = "Leduwa, Mahuwa, Bakhira, Sant Kabir Nagar",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Call/WhatsApp: 9621104700",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = { onNavigateToTab(4) }) {
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Contact",
                            tint = GreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardTierChip(
    text: String,
    active: Boolean
) {
    Surface(
        color = if (active) GoldStar else Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = if (active) FontWeight.Black else FontWeight.Normal,
            color = if (active) Color(0xFF3E2723) else Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .height(115.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = Color.Black.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun OperatorBadge(operator: Operator) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(operator.brandColorHex)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = operator.displayName.take(1),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = operator.displayName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FeaturedPlanCard(
    plan: RechargePlan,
    onSelect: () -> Unit
) {
    val points = RewardRepository.calculateRewardPoints(plan.amount)

    Card(
        modifier = Modifier
            .width(185.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(plan.operator.brandColorHex),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = plan.operator.displayName,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                if (points > 0) {
                    Surface(
                        color = Color(0xFFFFF8E1),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "+$points Pts",
                            color = Color(0xFFE65100),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "₹${plan.amount}",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GreenPrimary
            )

            Text(
                text = "${plan.validity} • ${plan.dataPerDay}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Select & Pay",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
