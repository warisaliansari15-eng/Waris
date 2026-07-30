package com.example.model

enum class Operator(
    val displayName: String,
    val brandColorHex: Long,
    val tagLine: String
) {
    JIO("Jio", 0xFF0A2540, "5G Speed & Unlimited Calls"),
    AIRTEL("Airtel", 0xFFE40000, "Fast Network & Entertainment"),
    VI("Vi", 0xFFE31837, "Hero Unlimited Night Data"),
    BSNL("BSNL", 0xFFFF6600, "Best Value & Long Validity");

    companion object {
        fun fromName(name: String): Operator {
            return values().find { it.displayName.equals(name, ignoreCase = true) } ?: JIO
        }
    }
}

data class RechargePlan(
    val id: String,
    val operator: Operator,
    val amount: Int,
    val validity: String,
    val dataPerDay: String,
    val voice: String = "Truly Unlimited",
    val sms: String = "100 SMS/day",
    val tag: String? = null,
    val description: String
)

object RechargePlanRepository {
    val jioPlans = listOf(
        RechargePlan("j179", Operator.JIO, 179, "18 Days", "1 GB/Day", tag = "Budget Saver", description = "Unlimited Voice + 100 SMS/day + JioTV, JioCinema"),
        RechargePlan("j199", Operator.JIO, 199, "23 Days", "1.5 GB/Day", tag = "Popular", description = "Unlimited Voice + 100 SMS/day + Jio Suite Apps"),
        RechargePlan("j239", Operator.JIO, 239, "28 Days", "1.5 GB/Day", tag = "Best Seller", description = "Unlimited Voice + 100 SMS/day + 5G Unlimited Trial"),
        RechargePlan("j299", Operator.JIO, 299, "28 Days", "2 GB/Day", tag = "5G Special", description = "Unlimited Voice + 100 SMS/day + True 5G Unlimited"),
        RechargePlan("j349", Operator.JIO, 349, "28 Days", "2.5 GB/Day", tag = "Heavy Data", description = "Unlimited Voice + 100 SMS/day + True 5G"),
        RechargePlan("j399", Operator.JIO, 399, "28 Days", "3 GB/Day", tag = "Max Data", description = "Unlimited Voice + 100 SMS/day + JioTV Premium Access"),
        RechargePlan("j629", Operator.JIO, 629, "56 Days", "2 GB/Day", tag = "2 Months", description = "Unlimited Voice + 100 SMS/day + True 5G"),
        RechargePlan("j799", Operator.JIO, 799, "84 Days", "1.5 GB/Day", tag = "Long Term", description = "Unlimited Voice + 100 SMS/day + JioApps"),
        RechargePlan("j859", Operator.JIO, 859, "84 Days", "2 GB/Day", tag = "Super Value", description = "Unlimited Voice + 100 SMS/day + True 5G Data"),
        RechargePlan("j899", Operator.JIO, 899, "90 Days", "2 GB/Day + 20GB", tag = "Extra Data", description = "Unlimited Voice + 20GB Bonus + True 5G"),
        RechargePlan("j979", Operator.JIO, 979, "84 Days", "2 GB/Day", tag = "Swiggy One", description = "Unlimited Voice + Swiggy One Lite + True 5G")
    )

    val airtelPlans = listOf(
        RechargePlan("a199", Operator.AIRTEL, 199, "24 Days", "1 GB/Day", tag = "Starter", description = "Unlimited Calls + Free Hellotunes + Wynk Music"),
        RechargePlan("a239", Operator.AIRTEL, 239, "24 Days", "1.5 GB/Day", tag = "Popular", description = "Unlimited Calls + 100 SMS/day + Wynk Free"),
        RechargePlan("a299", Operator.AIRTEL, 299, "28 Days", "1.5 GB/Day", tag = "Best Seller", description = "Unlimited Calls + Unlimited 5G Data + Apollo 24|7"),
        RechargePlan("a349", Operator.AIRTEL, 349, "28 Days", "2 GB/Day", tag = "5G Unlimited", description = "Unlimited Calls + Unlimited 5G Data + Wynk Music"),
        RechargePlan("a399", Operator.AIRTEL, 399, "28 Days", "3 GB/Day", tag = "Extreme Data", description = "Unlimited Calls + Disney+ Hotstar Mobile 3 Months"),
        RechargePlan("a649", Operator.AIRTEL, 649, "56 Days", "2 GB/Day", tag = "56 Days Pack", description = "Unlimited Calls + Unlimited 5G + Wynk Music"),
        RechargePlan("a859", Operator.AIRTEL, 859, "84 Days", "1.5 GB/Day", tag = "84 Days Pack", description = "Unlimited Calls + Apollo 24|7 + Free Hellotunes")
    )

    val viPlans = listOf(
        RechargePlan("v199", Operator.VI, 199, "18 Days", "1 GB/Day", tag = "Daily Pack", description = "Unlimited Calls + Vi Movies & TV Access"),
        RechargePlan("v239", Operator.VI, 239, "24 Days", "1 GB/Day", tag = "Popular", description = "Unlimited Calls + 100 SMS/day + Vi App Rewards"),
        RechargePlan("v299", Operator.VI, 299, "28 Days", "1.5 GB/Day", tag = "Hero Pack", description = "Unlimited Calls + Binge All Night (12AM-6AM Data Free)"),
        RechargePlan("v349", Operator.VI, 349, "28 Days", "2 GB/Day", tag = "Data Delight", description = "Unlimited Calls + Weekend Data Rollover + 2GB/month Backup"),
        RechargePlan("v399", Operator.VI, 399, "28 Days", "2.5 GB/Day", tag = "Max Benefits", description = "Unlimited Calls + Disney+ Hotstar Mobile Subscription")
    )

    val bsnlPlans = listOf(
        RechargePlan("b199", Operator.BSNL, 199, "30 Days", "2 GB/Day", tag = "Best Value", description = "Unlimited Voice Calls + 100 SMS/day + BSNL Tunes"),
        RechargePlan("b239", Operator.BSNL, 239, "1 Month", "2 GB/Day + Gaming", tag = "Eros Now", description = "Unlimited Calls + Gaming Service + Zing Music"),
        RechargePlan("b299", Operator.BSNL, 299, "30 Days", "3 GB/Day", tag = "Heavy Data", description = "Unlimited Calls + 100 SMS/day + Free Tunes & OTT")
    )

    fun getPlansForOperator(operator: Operator): List<RechargePlan> {
        return when (operator) {
            Operator.JIO -> jioPlans
            Operator.AIRTEL -> airtelPlans
            Operator.VI -> viPlans
            Operator.BSNL -> bsnlPlans
        }
    }
}
