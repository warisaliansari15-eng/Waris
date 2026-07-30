package com.example.model

enum class RewardLevel(
    val title: String,
    val icon: String,
    val minPoints: Int,
    val maxPoints: Int,
    val nextThreshold: Int
) {
    BRONZE("Bronze", "🥉", 0, 49, 50),
    SILVER("Silver", "🥈", 50, 99, 100),
    GOLD("Gold", "🥇", 100, 199, 200),
    PLATINUM("Platinum", "💎", 200, Int.MAX_VALUE, 200);

    companion object {
        fun getLevel(points: Int): RewardLevel {
            return when {
                points >= 200 -> PLATINUM
                points >= 100 -> GOLD
                points >= 50 -> SILVER
                else -> BRONZE
            }
        }
    }
}

data class RewardPerk(
    val requiredPoints: Int,
    val title: String,
    val icon: String,
    val description: String
)

object RewardRepository {
    val availableRewards = listOf(
        RewardPerk(50, "₹50 Accessories Discount", "🎁", "Valid on chargers, cables, or earphones at Ahmad Mobile Shop"),
        RewardPerk(100, "Free Tempered Glass", "🎁", "Premium HD tempered glass installed free for your smartphone"),
        RewardPerk(200, "Free Neckband", "🎁", "High quality Wireless Bluetooth Neckband with deep bass")
    )

    fun calculateRewardPoints(amount: Int): Int {
        if (amount < 349) return 0
        return when (amount) {
            349 -> 3
            399 -> 4
            579 -> 5
            629 -> 6
            649 -> 6
            799 -> 8
            859 -> 8
            899 -> 9
            979 -> 10
            else -> (amount / 100).coerceAtLeast(3)
        }
    }
}
