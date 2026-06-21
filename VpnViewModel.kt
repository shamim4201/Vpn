package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class VpnViewModel(
    application: Application,
    private val repository: VpnRepository
) : AndroidViewModel(application) {

    // --- Localization State ---
    var currentLanguage by mutableStateOf("EN") // "EN" or "BN"

    fun t(en: String, bn: String): String {
        return if (currentLanguage == "BN") bn else en
    }

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    var activeAuthScreen by mutableStateOf("WELCOME") // "WELCOME", "LOGIN", "SIGNUP", "FORGOT", "EMAIL_VERIFY", "MAIN"

    // Mock verification code
    var simulatedVerificationCode = "123456"
    var pendingEmail = ""
    var pendingUsername = ""
    var pendingPassword = ""

    // --- VPN State ---
    val allServers = repository.allServers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedServer = MutableStateFlow<VpnServerEntity?>(null)
    val selectedServer = _selectedServer.asStateFlow()

    private val _connectionState = MutableStateFlow(VpnState.DISCONNECTED)
    val connectionState = _connectionState.asStateFlow()

    private val _connectedTimeSeconds = MutableStateFlow(0L)
    val connectedTimeSeconds = _connectedTimeSeconds.asStateFlow()

    private val _dataUsedMb = MutableStateFlow(0.0)
    val dataUsedMb = _dataUsedMb.asStateFlow()

    private val _currentPing = MutableStateFlow(0)
    val currentPing = _currentPing.asStateFlow()

    private val _currentSpeedMbps = MutableStateFlow(0.0)
    val currentSpeedMbps = _currentSpeedMbps.asStateFlow()

    var activeProtocol by mutableStateOf("WireGuard") // "WireGuard", "OpenVPN", "IKEv2"

    private var connectionJob: Job? = null
    private var statsJob: Job? = null

    // --- History & Transactions Flow ---
    val userTransactions = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getTransactionsByUserId(user.id)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectionHistory = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getHistoryByUserId(user.id)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val systemNotifications = repository.allNotifications.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // --- App Configuration Flow ---
    val globalSettings = repository.appSettingsFlow.map { settings ->
        settings ?: AppSettingsEntity()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    // --- Admin Panel States ---
    val adminAllUsers = repository.allUsers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val adminAllTransactions = repository.allTransactions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val adminAllHistoryList = repository.allHistory.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Active Admin Control tabs
    var currentAdminTab by mutableStateOf("STATS") // "STATS", "USERS", "SERVERS", "PAYMENTS", "COINS", "SETTINGS"

    // Search query for user administration
    var userSearchQuery by mutableStateOf("")

    // Background Themes: "COSMIC" (original), "OCEAN" (cyan/teal), "AURORA" (green/cyan), "CHARCOAL" (black/gray/slate)
    var backgroundTheme by mutableStateOf("OCEAN")

    // Simulated Ad States
    var showInterstitialAdOverlay by mutableStateOf(false)
    var showRewardedAdOverlay by mutableStateOf(false)
    var adProgressCountdown by mutableStateOf(5)
    private var adTimerJob: Job? = null

    // Google AdMob active parameters
    var currentActivity: android.app.Activity? = null
    var showAdMobDialog by mutableStateOf(false)
    var adMobType by mutableStateOf("CONNECT") // "CONNECT" or "DISCONNECT"
    var adMobCountdown by mutableStateOf(5)

    fun runAdMobFlow(type: String, onAdFinished: () -> Unit) {
        val user = _currentUser.value
        if (user != null && user.isPremium) {
            onAdFinished()
            return
        }

        val activity = currentActivity
        if (activity != null) {
            AdmobHelper.showInterstitialAd(activity, this) {
                onAdFinished()
            }
        } else {
            adMobType = type
            adMobCountdown = 5
            showAdMobDialog = true

            viewModelScope.launch {
                while (adMobCountdown > 0) {
                    delay(1000)
                    adMobCountdown--
                }
                showAdMobDialog = false
                onAdFinished()
            }
        }
    }

    // Real-time premium subscription countdown state string (e.g. "29 Days, 04:32:05")
    private val _premiumCountdown = MutableStateFlow("")
    val premiumCountdown = _premiumCountdown.asStateFlow()

    init {
        viewModelScope.launch {
            // Guarantee database is seeded with beautiful samples
            repository.seedDatabaseIfEmpty()

            // Pre-select a default server if available
            val servers = repository.allServers.first()
            if (servers.isNotEmpty()) {
                _selectedServer.value = servers.firstOrNull { it.isEnabled } ?: servers.first()
            }

            // Auto-login a user so they instantly see the homepage on first launch
            val defaultUser = repository.getUserByUsername("rakib_bd")
            if (defaultUser != null) {
                _currentUser.value = defaultUser
                activeAuthScreen = "MAIN"
            } else {
                val tempUser = UserEntity(
                    username = "rakib_bd",
                    email = "rakib@gmail.com",
                    isPremium = true,
                    premiumExpiry = System.currentTimeMillis() + 86400000 * 30,
                    coins = 250,
                    referralCode = "ALIF100",
                    currentPlan = "Monthly Premium"
                )
                val newId = repository.insertUser(tempUser)
                _currentUser.value = tempUser.copy(id = newId.toInt())
                activeAuthScreen = "MAIN"
            }

            // Real-time subscription countdown and automatic conversion loop
            while (isActive) {
                val user = _currentUser.value
                if (user != null && user.isPremium) {
                    val remaining = user.premiumExpiry - System.currentTimeMillis()
                    if (remaining > 0) {
                        val days = remaining / (86400000L)
                        val hours = (remaining % 86400000L) / 3600000L
                        val minutes = (remaining % 3600000L) / 60000L
                        val seconds = (remaining % 60000L) / 1000L
                        _premiumCountdown.value = if (days > 0) {
                            String.format("%d Days, %02d:%02d:%02d", days, hours, minutes, seconds)
                        } else {
                            String.format("%02d:%02d:%02d", hours, minutes, seconds)
                        }
                    } else {
                        // EXPIRED: Revert to Free plan automatically
                        _premiumCountdown.value = "Expired"
                        val expiredUser = user.copy(
                            isPremium = false,
                            currentPlan = "Free Basic",
                            premiumExpiry = 0L
                        )
                        repository.updateUser(expiredUser)
                        _currentUser.value = expiredUser
                    }
                } else {
                    _premiumCountdown.value = ""
                }
                delay(1000)
            }
        }
    }

    // --- Authentication Actions ---
    fun login(username: String, password: String, isGoogle: Boolean = false) {
        viewModelScope.launch {
            _authError.value = null
            if (isGoogle) {
                // Simulate fast Google Login
                var user = repository.getUserByUsername("google_user")
                if (user == null) {
                    user = UserEntity(
                        username = "google_user",
                        email = "google@gmail.com",
                        referralCode = "GLG" + (100..999).random(),
                        coins = 100,
                        currentPlan = "Free Basic"
                    )
                    val id = repository.insertUser(user)
                    user = user.copy(id = id.toInt())
                }
                if (user.isBanned) {
                    _authError.value = "Your account is banned."
                    return@launch
                }
                _currentUser.value = user
                activeAuthScreen = "MAIN"
                return@launch
            }

            if (username.isEmpty() || password.isEmpty()) {
                _authError.value = t("Required field is empty", "প্রয়োজনীয় ঘর খালি আছে")
                return@launch
            }

            val user = repository.getUserByUsername(username)
            if (user == null) {
                _authError.value = t("User not found", "ব্যবহারকারী পাওয়া যায়নি")
                return@launch
            }
            if (user.isBanned) {
                _authError.value = t("Your account is banned", "আপনার অ্যাকাউন্টটি নিষিদ্ধ করা হয়েছে")
                return@launch
            }
            // Simulated simple password check
            _currentUser.value = user
            activeAuthScreen = "MAIN"
        }
    }

    fun loginAsGuest() {
        viewModelScope.launch {
            val guestName = "guest_" + (1000..9999).random()
            val guestUser = UserEntity(
                username = guestName,
                email = "$guestName@guest.com",
                referralCode = "G" + (1000..9999).random(),
                coins = 30
            )
            val id = repository.insertUser(guestUser)
            _currentUser.value = guestUser.copy(id = id.toInt())
            activeAuthScreen = "MAIN"
        }
    }

    fun registerInitiate(username: String, email: String, pass: String, refCode: String) {
        if (username.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            _authError.value = t("Required fields empty", "প্রয়োজনীয় ঘরগুলি খালি")
            return
        }
        pendingUsername = username
        pendingEmail = email
        pendingPassword = pass
        _authError.value = null

        // Trigger safe email verification code simulation
        simulatedVerificationCode = ((100000..999999).random()).toString()
        activeAuthScreen = "EMAIL_VERIFY"
    }

    fun confirmEmailAndRegister(enteredCode: String, referredByCode: String) {
        if (enteredCode != simulatedVerificationCode) {
            _authError.value = t("Invalid verification code! Try again.", "ভুল ভেরিফিকেশন কোড! আবার চেষ্টা করুন।")
            return
        }

        viewModelScope.launch {
            // Check if user already exists
            val existing = repository.getUserByUsername(pendingUsername)
            if (existing != null) {
                _authError.value = t("Username already taken", "ব্যবহারকারীর নাম ইতিমধ্যেই নেওয়া হয়েছে")
                activeAuthScreen = "SIGNUP"
                return@launch
            }

            // Create user
            val newUser = UserEntity(
                username = pendingUsername,
                email = pendingEmail,
                coins = 50 + (if (referredByCode.isNotEmpty()) 30 else 0), // referral signup bonus
                referralCode = pendingUsername.take(4).uppercase() + (10..99).random(),
                referredBy = referredByCode,
                currentPlan = "Free Basic"
            )
            val id = repository.insertUser(newUser)
            _currentUser.value = newUser.copy(id = id.toInt())
            activeAuthScreen = "MAIN"

            // Log referral bonus for sponsor if exists
            if (referredByCode.isNotEmpty()) {
                val sponsors = repository.allUsers.first().filter { it.referralCode == referredByCode }
                sponsors.firstOrNull()?.let { sponsor ->
                    val rewardCoins = repository.getSettings()?.coinsReferralReward ?: 50
                    repository.updateUser(sponsor.copy(coins = sponsor.coins + rewardCoins))
                }
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        activeAuthScreen = "WELCOME"
        disconnectVpn()
    }


    // --- VPN Connect/Disconnect Loops ---
    fun selectServer(server: VpnServerEntity) {
        if (_connectionState.value == VpnState.CONNECTED) {
            // Quick reconnect on server switch
            viewModelScope.launch {
                disconnectVpn()
                _selectedServer.value = server
                connectVpn()
            }
        } else {
            _selectedServer.value = server
            connectVpn()
        }
    }

    fun toggleVpnConnection() {
        val current = _connectionState.value
        if (current == VpnState.DISCONNECTED) {
            connectVpn()
        } else if (current == VpnState.CONNECTED) {
            disconnectVpn()
        }
    }

    private fun connectVpn() {
        val server = _selectedServer.value ?: return

        // Premium validation
        val user = _currentUser.value
        if (server.type == "Premium" && (user == null || !user.isPremium)) {
            _authError.value = t("Select a Free Server or Upgrade to Premium!", "ফ্রি সার্ভার নির্বাচন করুন অথবা প্রিমিয়াম আপগ্রেড করুন!")
            return
        }

        runAdMobFlow("CONNECT") {
            executeConnectVpn(server)
        }
    }

    private fun executeConnectVpn(server: VpnServerEntity) {
        connectionJob?.cancel()
        statsJob?.cancel()

        connectionJob = viewModelScope.launch {
            _connectionState.value = VpnState.CONNECTING
            _currentPing.value = server.ping

            // Artificial fast latency connection handshake delay
            delay(1500)

            _connectionState.value = VpnState.CONNECTED
            startStatsTimer()

            // Save history
            val userId = _currentUser.value?.id ?: 0
            repository.insertHistory(
                ConnectionHistoryEntity(
                    userId = userId,
                    serverName = server.name,
                    countryCode = server.countryCode,
                    durationSeconds = 0, // updated on disconnect
                    dataUsageMb = 0.0,
                    ping = server.ping,
                    protocol = activeProtocol
                )
            )
        }
    }

    private fun disconnectVpn() {
        runAdMobFlow("DISCONNECT") {
            executeDisconnectVpn()
        }
    }

    private fun executeDisconnectVpn() {
        connectionJob?.cancel()
        statsJob?.cancel()

        val lastState = _connectionState.value
        _connectionState.value = VpnState.DISCONNECTING

        viewModelScope.launch {
            delay(1000)
            _connectionState.value = VpnState.DISCONNECTED

            _currentPing.value = 0
            _currentSpeedMbps.value = 0.0

            // If we disconnect from connected, we can save the session metrics
            if (lastState == VpnState.CONNECTED && (_currentUser.value?.id ?: 0) != 0) {
                // Keep connected timing and reset
                _connectedTimeSeconds.value = 0
                _dataUsedMb.value = 0.0
            }
        }
    }

    private fun startStatsTimer() {
        _connectedTimeSeconds.value = 0
        _dataUsedMb.value = 0.0
        _currentSpeedMbps.value = (30..150).random().toDouble()

        statsJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                _connectedTimeSeconds.value += 1
                // Dynamic data bandwidth increment
                val user = _currentUser.value
                val bonusFactor = if (user?.isPremium == true) 3.5 else 1.0
                _dataUsedMb.value += ((0.2 * bonusFactor) + kotlin.random.Random.nextDouble(0.0, 0.5))

                // Fluctuating speed indicator
                _currentSpeedMbps.value = (40..160).random().toDouble() * bonusFactor
            }
        }
    }


    // --- Daily Rewards & Coins system ---
    fun claimDailyReward() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val rewardAmt = repository.getSettings()?.coinsDailyReward ?: 10
            val updatedUser = user.copy(coins = user.coins + rewardAmt)
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            repository.insertNotification(
                NotificationEntity(
                    title = t("Daily Reward Earned! 🎁", "দৈনিক উপহার অর্জিত! 🎁"),
                    message = t("Successfully claimed +$rewardAmt Coins. Accumulate more and unlock free Premium!", "সফলভাবে +$rewardAmt কয়েন দাবি করা হয়েছে। আরও জমিয়ে বিনামূল্যে প্রিমিয়াম আনলক করুন!"),
                    type = "Info"
                )
            )
        }
    }

    fun triggerWatchAd(rewardType: String) { // "COINS" or "PREMIUM"
        val activity = currentActivity
        if (activity != null) {
            AdmobHelper.showRewardedAd(
                activity = activity,
                viewModel = this,
                onRewardEarned = { amount ->
                    viewModelScope.launch {
                        val user = _currentUser.value ?: return@launch
                        val coinReward = repository.getSettings()?.coinsAdReward ?: 20
                        val updatedUser = user.copy(coins = user.coins + coinReward)
                        repository.updateUser(updatedUser)
                        _currentUser.value = updatedUser

                        repository.insertNotification(
                            NotificationEntity(
                                title = t("Video Ad Completed! 🪙", "ভিডিও বিজ্ঞাপন সম্পন্ন! 🪙"),
                                message = t("You watched the sponsored Ad and earned +$coinReward Coins!", "আপনি স্পনসরকৃত বিজ্ঞাপনটি দেখে +$coinReward কয়েন অর্জন করেছেন!"),
                                type = "Offer"
                            )
                        )
                    }
                },
                onAdClosed = {
                    // Closed
                }
            )
        } else {
            showRewardedAdOverlay = true
            adProgressCountdown = 5
            adTimerJob?.cancel()
            adTimerJob = viewModelScope.launch {
                while (adProgressCountdown > 0) {
                    delay(1000)
                    adProgressCountdown -= 1
                }
                // Reward payout
                val user = _currentUser.value ?: return@launch
                val coinReward = repository.getSettings()?.coinsAdReward ?: 20
                val updatedUser = user.copy(coins = user.coins + coinReward)
                repository.updateUser(updatedUser)
                _currentUser.value = updatedUser

                repository.insertNotification(
                    NotificationEntity(
                        title = t("Video Ad Completed! 🪙", "ভিডিও বিজ্ঞাপন সম্পন্ন! 🪙"),
                        message = t("You watched the sponsored Ad and earned +$coinReward Coins!", "আপনি স্পনসরকৃত বিজ্ঞাপনটি দেখে +$coinReward কয়েন অর্জন করেছেন!"),
                        type = "Offer"
                    )
                )
            }
        }
    }

    fun closeAdOverlay() {
        adTimerJob?.cancel()
        showRewardedAdOverlay = false
        showInterstitialAdOverlay = false
    }

    fun redeemPremium(coinsCost: Int, durationDays: Int) {
        val user = _currentUser.value ?: return
        if (user.coins < coinsCost) {
            _authError.value = t("Insufficient Coins balance!", "অপর্যাপ্ত কয়েন ব্যালেন্স!")
            return
        }

        viewModelScope.launch {
            val currentExp = if (user.isPremium && user.premiumExpiry > System.currentTimeMillis()) {
                user.premiumExpiry
            } else {
                System.currentTimeMillis()
            }
            val addition = durationDays.toLong() * 24L * 60L * 60L * 1000L
            val newExpiry = currentExp + addition

            val updatedUser = user.copy(
                coins = user.coins - coinsCost,
                isPremium = true,
                premiumExpiry = newExpiry,
                currentPlan = "Coin-Redeemed Premium ($durationDays Days)"
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            repository.insertNotification(
                NotificationEntity(
                    title = t("Premium Subscribed! 🎉", "প্রিমিয়াম সাবস্ক্রাইব হয়েছে! 🎉"),
                    message = t("Unlocked $durationDays days of high-speed Premium servers with Coins redemption! Enjoy secure surfing.", "কয়েন রিডিমের মাধ্যমে $durationDays দিনের জন্য আনলকড উচ্চ গতির প্রিমিয়াম সার্ভার! নিরাপদ সার্ফিং উপভোগ করুন।"),
                    type = "Offer"
                )
            )
        }
    }


    // --- USDT Verification & Payments ---
    fun submitUsdtPayment(planName: String, priceUsdt: Double, network: String, txHash: String) {
        val user = _currentUser.value ?: return
        if (txHash.trim().isEmpty()) {
            _authError.value = t("Transaction hash cannot be empty!", "লেনদেন হ্যাশ খালি রাখা যাবে না!")
            return
        }

        viewModelScope.launch {
            // Insert standard pending payment
            val trx = TransactionEntity(
                userId = user.id,
                username = user.username,
                planName = planName,
                priceUsdt = priceUsdt,
                network = network,
                txHash = txHash,
                screenshotPath = "USDT_Deposit_Receipt_" + (10000..99999).random() + ".png" // simulation
            )
            repository.insertTransaction(trx)

            repository.insertNotification(
                NotificationEntity(
                    title = t("Deposit Hash Submitted 💸", "ডিপোজিট হ্যাশ জমা দেওয়া হয়েছে 💸"),
                    message = t("Requested plan: $planName ($priceUsdt USDT via $network). Waiting 2-5 min for Admin manual audit.", "$planName অনুরোধ করা হয়েছে ($priceUsdt USDT, নেটওয়ার্ক: $network)। অ্যাডমিন রিভিউএর জন্য ২-৫ মিনিট অপেক্ষা করুন।"),
                    type = "Info"
                )
            )

            _authError.value = t("Trx Submitted! Approve this inside Admin Panel instantly.", "ট্রানজেকশন সফলভাবে জমা হয়েছে! অ্যাডমিন প্যানেল থেকে তাৎক্ষণিক অ্যাপ্রুভ করুন।")
        }
    }


    // --- ADMIN PANEL CONTROL CONTROLLER METHODS ---

    fun adminApprovePayment(trx: TransactionEntity) {
        viewModelScope.launch {
            // Update transaction
            val approvedTrx = trx.copy(status = "Approved")
            repository.updateTransaction(approvedTrx)

            // Resolve target user subscription benefit
            val targetUser = repository.getUserById(trx.userId)
            if (targetUser != null) {
                val currentExp = if (targetUser.isPremium && targetUser.premiumExpiry > System.currentTimeMillis()) {
                    targetUser.premiumExpiry
                } else {
                    System.currentTimeMillis()
                }

                // Parse duration based on plan name
                val durationDays = when {
                    trx.planName.contains("Weekly", true) -> 7
                    trx.planName.contains("Monthly", true) -> 30
                    trx.planName.contains("3 Month", true) -> 90
                    trx.planName.contains("6 Month", true) -> 180
                    trx.planName.contains("Yearly", true) -> 365
                    trx.planName.contains("Lifetime", true) -> 9999
                    else -> 30
                }

                val addition = durationDays.toLong() * 24L * 60L * 60L * 1000L
                val newExpiry = currentExp + addition

                val updatedUser = targetUser.copy(
                    isPremium = true,
                    premiumExpiry = newExpiry,
                    currentPlan = "Premium " + trx.planName
                )
                repository.updateUser(updatedUser)

                // If currently logged in user is the target, refresh it
                if (_currentUser.value?.id == targetUser.id) {
                    _currentUser.value = updatedUser
                }

                // Post announcement notification
                repository.insertNotification(
                    NotificationEntity(
                        title = "Payment Approved! ✅",
                        message = "USDT Deposit of ${trx.priceUsdt} (${trx.network}) for user ${targetUser.username} was approved. Plan active!",
                        type = "Offer"
                      )
                )
            }
        }
    }

    fun adminRejectPayment(trx: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(trx.copy(status = "Rejected"))
            repository.insertNotification(
                NotificationEntity(
                    title = "Payment Rejected ❌",
                    message = "Transaction of ${trx.priceUsdt} USDT with hash ${trx.txHash.take(8)}... was rejected.",
                    type = "Alert"
                )
            )
        }
    }

    fun adminBanUser(user: UserEntity) {
        viewModelScope.launch {
            val updated = user.copy(isBanned = true)
            repository.updateUser(updated)
            if (_currentUser.value?.id == user.id) {
                // Logged-out banned users instantly
                logout()
            }
        }
    }

    fun adminUnbanUser(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUser(user.copy(isBanned = false))
        }
    }

    fun adminAdjustUserCoins(user: UserEntity, amount: Int) {
        viewModelScope.launch {
            val newCoins = (user.coins + amount).coerceAtLeast(0)
            val updated = user.copy(coins = newCoins)
            repository.updateUser(updated)
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = updated
            }
        }
    }

    fun adminGiveFreePremium(user: UserEntity, days: Int) {
        viewModelScope.launch {
            val currentExp = if (user.isPremium && user.premiumExpiry > System.currentTimeMillis()) {
                user.premiumExpiry
            } else {
                System.currentTimeMillis()
            }
            val newExpiry = currentExp + (days.toLong() * 24L * 60L * 60L * 1000L)
            val updated = user.copy(
                isPremium = true,
                premiumExpiry = newExpiry,
                currentPlan = "Admin Gift ($days Days)"
            )
            repository.updateUser(updated)
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = updated
            }
        }
    }

    fun adminDeleteUser(userId: Int) {
        viewModelScope.launch {
            repository.deleteUser(userId)
            if (_currentUser.value?.id == userId) {
                logout()
            }
        }
    }

    fun adminAddServer(
        name: String,
        countryCode: String,
        type: String,
        category: String,
        ip: String,
        ping: Int,
        configName: String? = null,
        configData: String? = null
    ) {
        viewModelScope.launch {
            val server = VpnServerEntity(
                name = name,
                countryCode = countryCode.uppercase(),
                type = type,
                category = category,
                ipAddress = ip,
                ping = ping,
                loadPercent = (15..85).random(),
                configFileName = configName,
                configContent = configData
            )
            repository.insertServer(server)
        }
    }

    fun adminDeleteServer(serverId: Int) {
        viewModelScope.launch {
            repository.deleteServer(serverId)
        }
    }

    fun adminToggleServerState(server: VpnServerEntity) {
        viewModelScope.launch {
            repository.updateServer(server.copy(isEnabled = !server.isEnabled))
        }
    }

    fun adminSendAnnouncement(title: String, message: String, type: String) {
        viewModelScope.launch {
            repository.insertNotification(
                NotificationEntity(
                    title = title,
                    message = message,
                    type = type
                )
            )
        }
    }

    fun adminUpdateSettings(settings: AppSettingsEntity) {
        viewModelScope.launch {
            repository.insertSettings(settings)
        }
    }

    fun clearAuthErrors() {
        _authError.value = null
    }
}

enum class VpnState {
    DISCONNECTED, CONNECTING, CONNECTED, DISCONNECTING
}

class VpnViewModelFactory(
    private val application: Application,
    private val repository: VpnRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VpnViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VpnViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
