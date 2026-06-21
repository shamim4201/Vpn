package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VpnRepository(private val vpnDao: VpnDao) {

    // Users
    val allUsers: Flow<List<UserEntity>> = vpnDao.getAllUsersFlow()
    suspend fun getUserById(id: Int) = vpnDao.getUserById(id)
    suspend fun getUserByEmail(email: String) = vpnDao.getUserByEmail(email)
    suspend fun getUserByUsername(username: String) = vpnDao.getUserByUsername(username)
    suspend fun insertUser(user: UserEntity): Long = vpnDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = vpnDao.updateUser(user)
    suspend fun deleteUser(id: Int) = vpnDao.deleteUser(id)

    // Servers
    val allServers: Flow<List<VpnServerEntity>> = vpnDao.getAllServersFlow()
    val enabledServers: Flow<List<VpnServerEntity>> = vpnDao.getEnabledServersFlow()
    suspend fun insertServer(server: VpnServerEntity) = vpnDao.insertServer(server)
    suspend fun updateServer(server: VpnServerEntity) = vpnDao.updateServer(server)
    suspend fun deleteServer(id: Int) = vpnDao.deleteServer(id)

    // Transactions
    val allTransactions: Flow<List<TransactionEntity>> = vpnDao.getAllTransactionsFlow()
    fun getTransactionsByUserId(userId: Int) = vpnDao.getTransactionsByUserId(userId)
    suspend fun getTransactionById(id: Int) = vpnDao.getTransactionById(id)
    suspend fun insertTransaction(transaction: TransactionEntity) = vpnDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: TransactionEntity) = vpnDao.updateTransaction(transaction)

    // Connection History
    val allHistory: Flow<List<ConnectionHistoryEntity>> = vpnDao.getAllHistoryFlow()
    fun getHistoryByUserId(userId: Int) = vpnDao.getHistoryByUserId(userId)
    suspend fun insertHistory(history: ConnectionHistoryEntity) = vpnDao.insertHistory(history)

    // Support / Settings
    val appSettingsFlow: Flow<AppSettingsEntity?> = vpnDao.getSettingsFlow()
    suspend fun getSettings() = vpnDao.getSettings()
    suspend fun insertSettings(settings: AppSettingsEntity) = vpnDao.insertSettings(settings)

    // Notifications
    val allNotifications: Flow<List<NotificationEntity>> = vpnDao.getAllNotificationsFlow()
    suspend fun insertNotification(notification: NotificationEntity) = vpnDao.insertNotification(notification)
    suspend fun clearNotifications() = vpnDao.clearAllNotifications()

    // Seeding Logic
    suspend fun seedDatabaseIfEmpty() {
        val existingServers = vpnDao.getAllServers()
        if (existingServers.isEmpty()) {
            // 1. Seed App Settings
            vpnDao.insertSettings(AppSettingsEntity())

            // 2. Seed Servers
            val serversToSeed = listOf(
                VpnServerEntity(name = "USA - Seattle Pro", countryCode = "US", type = "Premium", category = "Gaming", ipAddress = "192.162.25.1", ping = 65, loadPercent = 38, status = "Excellent"),
                VpnServerEntity(name = "Japan - Tokyo Streaming", countryCode = "JP", type = "Premium", category = "Streaming", ipAddress = "210.14.88.92", ping = 78, loadPercent = 25, status = "Excellent"),
                VpnServerEntity(name = "Singapore - Tech Park", countryCode = "SG", type = "Premium", category = "General", ipAddress = "111.40.231.1", ping = 42, loadPercent = 18, status = "Excellent"),
                VpnServerEntity(name = "USA - New York Free", countryCode = "US", type = "Free", category = "General", ipAddress = "192.162.3.4", ping = 115, loadPercent = 75, status = "Good"),
                VpnServerEntity(name = "UK - London Cloud", countryCode = "GB", type = "Free", category = "Streaming", ipAddress = "45.12.33.45", ping = 138, loadPercent = 64, status = "Good"),
                VpnServerEntity(name = "Germany - Frankfurt Free", countryCode = "DE", type = "Free", category = "General", ipAddress = "185.22.41.80", ping = 155, loadPercent = 58, status = "Good"),
                VpnServerEntity(name = "Bangladesh - Dhaka Gaming", countryCode = "BD", type = "Free", category = "Gaming", ipAddress = "103.25.24.1", ping = 18, loadPercent = 88, status = "Good"),
                VpnServerEntity(name = "India - Mumbai Prime", countryCode = "IN", type = "Premium", category = "Gaming", ipAddress = "121.240.201.2", ping = 52, loadPercent = 45, status = "Excellent")
            )
            for (server in serversToSeed) {
                vpnDao.insertServer(server)
            }

            // 3. Seed Mock Users
            val usersToSeed = listOf(
                UserEntity(username = "rakib_bd", email = "rakib@gmail.com", isPremium = true, premiumExpiry = System.currentTimeMillis() + 86400000 * 30, coins = 250, referralCode = "ALIF100", currentPlan = "Monthly Premium"),
                UserEntity(username = "shakib_stream", email = "shakib@yahoo.com", isPremium = false, coins = 15, referralCode = "GAME99", currentPlan = "Free Basic"),
                UserEntity(username = "alif_tester", email = "tester@alifvpn.com", isPremium = false, coins = 450, referralCode = "ALIF555", currentPlan = "Free Basic")
            )
            for (user in usersToSeed) {
                vpnDao.insertUser(user)
            }

            // 4. Seed Mock Connections
            val sampleConnectionHistories = listOf(
                ConnectionHistoryEntity(userId = 1, serverName = "Singapore - Tech Park", countryCode = "SG", durationSeconds = 3600, dataUsageMb = 485.4, ping = 42, protocol = "WireGuard"),
                ConnectionHistoryEntity(userId = 1, serverName = "USA - Seattle Pro", countryCode = "US", durationSeconds = 1820, dataUsageMb = 210.0, ping = 65, protocol = "OpenVPN"),
                ConnectionHistoryEntity(userId = 2, serverName = "Bangladesh - Dhaka Gaming", countryCode = "BD", durationSeconds = 7200, dataUsageMb = 1420.5, ping = 18, protocol = "WireGuard")
            )
            for (history in sampleConnectionHistories) {
                vpnDao.insertHistory(history)
            }

            // 5. Seed System Notifications
            val notificationsToSeed = listOf(
                NotificationEntity(title = "Welcome to ALIF VPN! 🇧🇩", message = "Supercharge your online freedom with unlimited bandwidth, military-grade protection, and local servers.", type = "Info"),
                NotificationEntity(title = "🔥 50% USDT Discount active", message = "Premium plan prices are cut in half for TRC20 and BEP20 manual deposits. Verify within 5 minutes!", type = "Offer"),
                NotificationEntity(title = "⚡ Gaming Servers Optimized", message = "Singapore and Tokyo servers now route traffic with lowest possible latency for BGMI and Free Fire.", type = "Notification")
            )
            for (notif in notificationsToSeed) {
                vpnDao.insertNotification(notif)
            }
        }
    }
}
