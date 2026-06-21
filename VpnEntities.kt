package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val isPremium: Boolean = false,
    val premiumExpiry: Long = 0L,
    val coins: Int = 50, // Starts with some free coins
    val referralCode: String,
    val referredBy: String = "",
    val currentPlan: String = "Free Basic",
    val registeredAt: Long = System.currentTimeMillis(),
    val isBanned: Boolean = false
)

@Entity(tableName = "vpn_servers")
data class VpnServerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val countryCode: String, // e.g., "US", "BD", "SG", "JP"
    val name: String,
    val type: String, // "Free" or "Premium"
    val category: String, // "General", "Gaming", "Streaming"
    val ipAddress: String,
    val ping: Int,
    val loadPercent: Int,
    val isEnabled: Boolean = true,
    val status: String = "Good",
    val configContent: String? = null,
    val configFileName: String? = null
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val username: String,
    val planName: String,
    val priceUsdt: Double,
    val network: String, // "TRC20", "BEP20" or "ERC20"
    val txHash: String,
    val screenshotPath: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending" // "Pending", "Approved", "Rejected"
)

@Entity(tableName = "connection_history")
data class ConnectionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val serverName: String,
    val countryCode: String,
    val connectedAt: Long = System.currentTimeMillis(),
    val durationSeconds: Int,
    val dataUsageMb: Double,
    val ping: Int,
    val protocol: String // "WireGuard", "OpenVPN", "IKEv2"
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: String = "global",
    val appName: String = "Alif VPN",
    val appLogoEmoji: String = "⚡",
    val supportEmail: String = "support@alifvpn.com",
    val telegramLink: String = "https://t.me/alifvpn",
    val websiteLink: String = "https://alifvpn.com",
    val privacyPolicy: String = "Privacy Policy: Alif VPN ensures zero-logs internet browsing and military-grade encryption.",
    val termsConditions: String = "Terms of Conditions: Play fair, respect server performance, do not use for illegal hacking.",
    val coinsDailyReward: Int = 10,
    val coinsAdReward: Int = 20,
    val coinsReferralReward: Int = 50,
    val adsEnabled: Boolean = true,
    val referralSystemEnabled: Boolean = true,
    val usdtWalletBep20: String = "0x56aD2B52B005...7E68F0de",
    val usdtWalletTrc20: String = "TY45vH79A...L98PknWqz"
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "Notification" // "Offer", "Maintenance", "Notification"
)
