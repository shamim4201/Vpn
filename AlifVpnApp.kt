package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Internal UI helper model data classes
data class NavigationTabItem(val route: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector, val label: String)
data class FilterPillData(val id: String, val label: String)

// Frosted Glass custom modifiers
fun Modifier.glassMeshBackground(darkTheme: Boolean = true, themeName: String = "OCEAN"): Modifier = this.drawBehind {
    if (darkTheme) {
        when (themeName.uppercase()) {
            "COSMIC" -> {
                // Royal Cosmic Sapphire/Obsidian deep base
                drawRect(Color(0xFF070114))
                // Sapphire Blue / Indigo nebula glow (Top-Left)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF3F51B5).copy(alpha = 0.22f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(-size.width * 0.15f, -size.height * 0.1f),
                        radius = size.width * 0.95f
                    )
                )
                // Deep Violet glow (Right-Middle)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8A2BE2).copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 1.15f, size.height * 0.5f),
                        radius = size.width * 1.05f
                    )
                )
                // Vivid Midnight Pink / Magenta nebula glow (Bottom-Left)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE040FB).copy(alpha = 0.16f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 1.15f),
                        radius = size.width * 1.15f
                    )
                )
            }
            "OCEAN" -> {
                // Deep Navy Base
                drawRect(Color(0xFF0A1128))
                // Dark Teal glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF00ADB5).copy(alpha = 0.24f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(-size.width * 0.15f, -size.height * 0.1f),
                        radius = size.width * 0.95f
                    )
                )
                // Cyan glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 1.15f, size.height * 0.5f),
                        radius = size.width * 1.05f
                    )
                )
                // Royal Indigo glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF6366F1).copy(alpha = 0.22f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 1.15f),
                        radius = size.width * 1.15f
                    )
                )
            }
            "AURORA" -> {
                // Deep Emerald Pine Base
                drawRect(Color(0xFF040E0F))
                // Signal Emerald Glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF10B981).copy(alpha = 0.25f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(-size.width * 0.15f, -size.height * 0.1f),
                        radius = size.width * 0.95f
                    )
                )
                // Electric Lime glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF84CC16).copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 1.15f, size.height * 0.5f),
                        radius = size.width * 1.05f
                    )
                )
                // Soft Mint Glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF34D399).copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 1.15f),
                        radius = size.width * 1.15f
                    )
                )
            }
            else -> { // "CHARCOAL" or Slate
                // Deep Charcoal Carbon Base
                drawRect(Color(0xFF0F1115))
                // Warm Amber glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD97706).copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(-size.width * 0.15f, -size.height * 0.1f),
                        radius = size.width * 0.95f
                    )
                )
                // Slate Gray glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF374151).copy(alpha = 0.25f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 1.15f, size.height * 0.5f),
                        radius = size.width * 1.05f
                    )
                )
                // Cool Steel Blue glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4B5563).copy(alpha = 0.22f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 1.15f),
                        radius = size.width * 1.15f
                    )
                )
            }
        }
    } else {
        // Frosted Light Tech Slate
        drawRect(Color(0xFFF1F5F9))
        
        // Light Sapphire glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF818CF8).copy(alpha = 0.09f), Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(-size.width * 0.1f, -size.height * 0.1f),
                radius = size.width * 0.8f
            )
        )
        
        // Light Violet/Cyan glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF22D3EE).copy(alpha = 0.08f), Color.Transparent),
                center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 0.5f),
                radius = size.width * 0.9f
            )
        )
    }
}

fun Modifier.glassBorderHighlight(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    borderWidth: androidx.compose.ui.unit.Dp = 1.dp
): Modifier = this.border(
    width = borderWidth,
    brush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.18f),
            Color.White.copy(alpha = 0.03f)
        )
    ),
    shape = shape
)

// Flag mapper
fun getCountryFlagEmoji(countryCode: String): String {
    return when (countryCode.uppercase()) {
        "US" -> "🇺🇸"
        "BD" -> "🇧🇩"
        "GB" -> "🇬🇧"
        "JP" -> "🇯🇵"
        "SG" -> "🇸🇬"
        "DE" -> "🇩🇪"
        "IN" -> "🇮🇳"
        "CA" -> "🇨🇦"
        else -> "🏳️"
    }
}

@Composable
fun AlifVpnApp(viewModel: VpnViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val authScreenState = viewModel.activeAuthScreen
    val errorState by viewModel.authError.collectAsState()

    var darkThemeOverride by remember { mutableStateOf(true) }

    MyApplicationTheme(darkTheme = darkThemeOverride) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .glassMeshBackground(darkThemeOverride, viewModel.backgroundTheme)
                .testTag("app_root"),
            color = Color.Transparent
        ) {
            // Check auth screen
            if (currentUser == null || authScreenState != "MAIN") {
                AuthenticationFlow(viewModel, authScreenState, errorState)
            } else {
                MainAppLayout(
                    viewModel = viewModel,
                    darkTheme = darkThemeOverride,
                    onThemeToggle = { darkThemeOverride = !darkThemeOverride }
                )
            }

            // Ad Overlays
            AdSimulationOverlays(viewModel)
        }
    }
}

@Composable
fun AuthenticationFlow(
    viewModel: VpnViewModel,
    screenState: String,
    errorMessage: String?
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var refCode by remember { mutableStateOf("") }
    var enteredVerifCode by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .glassMeshBackground(darkTheme = true, viewModel.backgroundTheme)
            .padding(24.dp)
            .verticalScroll(scrollState),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 450.dp)
        ) {
            // Language selector inside auth
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { viewModel.currentLanguage = if (viewModel.currentLanguage == "EN") "BN" else "EN" }) {
                    Icon(Icons.Filled.Language, contentDescription = "Lang", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = if (viewModel.currentLanguage == "EN") "বাংলা" else "English", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.size(16.dp))

            // Logo Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .drawBehind {
                        drawRoundRect(
                            color = CyberPrimary.copy(alpha = 0.2f),
                            cornerRadius = CornerRadius(22f)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.VerifiedUser,
                    contentDescription = "ALIF Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Text(
                text = "ALIF VPN",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )

            Text(
                text = viewModel.t("Ultimate Online Freedom & Secure Tunneling", "চূড়ান্ত অনলাইন স্বাধীনতা এবং সুরক্ষিত ভিপিএন"),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.size(32.dp))

            // Screen Card content
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x0CFFFFFF)
                ),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .glassBorderHighlight(RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (screenState) {
                        "WELCOME" -> {
                            Text(
                                text = viewModel.t("Get Started", "শুরু করা যাক"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = viewModel.t("Choose how you want to browse securely", "নিরাপদে ব্রাউজ করতে পছন্দের মাধ্যমটি বাছুন"),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.padding(bottom = 20.dp),
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    viewModel.clearAuthErrors()
                                    viewModel.activeAuthScreen = "LOGIN"
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("welcome_login_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Sign In Email Account", "ইমেইল অ্যাকাউন্ট দিয়ে লগইন"))
                            }

                            Spacer(modifier = Modifier.size(10.dp))

                            OutlinedButton(
                                onClick = {
                                    viewModel.clearAuthErrors()
                                    viewModel.activeAuthScreen = "SIGNUP"
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Create New Account", "নতুন অ্যাকাউন্ট খুলুন"))
                            }

                            Spacer(modifier = Modifier.size(16.dp))

                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                            Spacer(modifier = Modifier.size(16.dp))

                            // Social & Fast login
                            Button(
                                onClick = { viewModel.login("", "", isGoogle = true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEA4335),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.GppGood, "Google", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(viewModel.t("Continue with Google", "গুগল দিয়ে প্রবেশ করুন"))
                            }

                            Spacer(modifier = Modifier.size(8.dp))

                            Button(
                                onClick = { viewModel.loginAsGuest() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.LockOpen, "Guest", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(viewModel.t("Quick Guest Browsing", "গেস্ট হিসেবে প্রবেশ"))
                            }
                        }

                        "LOGIN" -> {
                            Text(
                                text = viewModel.t("Welcome Back", "স্বাগতম"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(16.dp))

                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text(viewModel.t("Username", "ব্যবহারকারীর নাম")) },
                                leadingIcon = { Icon(Icons.Filled.Person, "User") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(12.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(viewModel.t("Password", "পাসওয়ার্ড")) },
                                leadingIcon = { Icon(Icons.Filled.Lock, "Pass") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(8.dp))

                            TextButton(
                                onClick = { viewModel.activeAuthScreen = "FORGOT" },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(viewModel.t("Forgot Password?", "পাসওয়ার্ড ভুলে গেছেন?"), fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.size(12.dp))

                            errorMessage?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                            }

                            Button(
                                onClick = { viewModel.login(username, password) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_submit_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Login", "লগইন"))
                            }

                            Spacer(modifier = Modifier.size(12.dp))

                            TextButton(onClick = { viewModel.activeAuthScreen = "SIGNUP" }) {
                                Text(viewModel.t("New to ALIF? Register", "নতুন ব্যবহারকারী? রেজিস্ট্রেশন করুন"))
                            }
                        }

                        "SIGNUP" -> {
                            Text(
                                text = viewModel.t("Register Account", "নিবন্ধন করুন"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(16.dp))

                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text(viewModel.t("Username", "ব্যবহারকারীর নাম")) },
                                leadingIcon = { Icon(Icons.Filled.Person, "User") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(12.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(viewModel.t("Email Address", "ইমেইল অ্যাড্রেস")) },
                                leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(12.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(viewModel.t("Choose Secure Password", "পাসওয়ার্ড দিন")) },
                                leadingIcon = { Icon(Icons.Filled.Lock, "Pass") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(12.dp))

                            OutlinedTextField(
                                value = refCode,
                                onValueChange = { refCode = it },
                                label = { Text(viewModel.t("Referral Code (Optional)", "রেফারেল কোড (ঐচ্ছিক)")) },
                                leadingIcon = { Icon(Icons.Filled.Group, "Ref") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(16.dp))

                            errorMessage?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                            }

                            Button(
                                onClick = { viewModel.registerInitiate(username, email, password, refCode) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Request Verification", "ভেরিফিকেশন কোড পাঠান"))
                            }

                            Spacer(modifier = Modifier.size(12.dp))

                            TextButton(onClick = { viewModel.activeAuthScreen = "WELCOME" }) {
                                Text(viewModel.t("Back to Options", "পূর্ববর্তী স্ক্রিনে যান"))
                            }
                        }

                        "EMAIL_VERIFY" -> {
                            Text(
                                text = viewModel.t("Verify Email", "ইমেইল ভেরিফাই"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = viewModel.t(
                                    "We've simulated sending a 6-digit verification code to: ${viewModel.pendingEmail}\n\nUse mock code: ${viewModel.simulatedVerificationCode}",
                                    "আমরা আপনার ইমেইলে একটি ভেরিফিকেশন কোড পাঠিয়েছি: ${viewModel.pendingEmail}\n\nটেস্ট করতে এই কোডটি লিখুন: ${viewModel.simulatedVerificationCode}"
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(8.dp),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.size(12.dp))

                            OutlinedTextField(
                                value = enteredVerifCode,
                                onValueChange = { enteredVerifCode = it },
                                label = { Text(viewModel.t("6-Digit Code", "৬ সংখ্যার কোড")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Filled.Pin, "Code") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(16.dp))

                            errorMessage?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                            }

                            Button(
                                onClick = { viewModel.confirmEmailAndRegister(enteredVerifCode, refCode) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Verify & Complete Register", "ভেরিফাই ও সম্পন্ন করুন"))
                            }

                            Spacer(modifier = Modifier.size(12.dp))

                            TextButton(onClick = { viewModel.activeAuthScreen = "SIGNUP" }) {
                                Text(viewModel.t("Back to SignUp", "রেজিস্ট্রেশন পাতায় ফেরত যান"))
                            }
                        }

                        "FORGOT" -> {
                            Text(
                                text = viewModel.t("Restore Password", "পাসওয়ার্ড পুনরুদ্ধার"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(12.dp))

                            Text(
                                text = viewModel.t("Enter registered email to receive an instant mock validation link", "ভার্চুয়াল রিসেট লিংক পেতে আপনার নিবন্ধিত ইমেইলটি দিন"),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.size(16.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(viewModel.t("Email", "ইমেইল")) },
                                leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.size(16.dp))

                            Button(
                                onClick = {
                                    viewModel.clearAuthErrors()
                                    viewModel.activeAuthScreen = "WELCOME"
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(viewModel.t("Send Recovery Link", "রিসেট লিংক পাঠান"))
                            }

                            Spacer(modifier = Modifier.size(8.dp))

                            TextButton(onClick = { viewModel.activeAuthScreen = "LOGIN" }) {
                                Text(viewModel.t("Remember Password? Back to Login", "পাসওয়ার্ড মনে পড়েছে? লগইন করুন"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(
    viewModel: VpnViewModel,
    darkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val userNotifications by viewModel.systemNotifications.collectAsState()
    val globalSettings by viewModel.globalSettings.collectAsState()

    var currentBottomTab by remember { mutableStateOf("VPN") } // "VPN", "SERVERS", "REWARDS", "USDT_PREMIUM", "PROFILE", "SUPPORT", "ADMIN"

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = globalSettings.appLogoEmoji.ifBlank { "⚡" },
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = globalSettings.appName.ifBlank { "ALIF VPN" },
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium,
                            letterSpacing = 1.sp
                        )
                        if (user?.isPremium == true) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberAccentGreen)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                  Text(
                                      "PRO",
                                      fontSize = 10.sp,
                                      fontWeight = FontWeight.Bold,
                                      color = Color(0xFF020914)
                                  )
                            }
                        }
                    }
                },
                actions = {
                    // Language picker toggle
                    IconButton(onClick = { viewModel.currentLanguage = if (viewModel.currentLanguage == "EN") "BN" else "EN" }) {
                        Icon(
                            Icons.Filled.Language,
                            contentDescription = "Language",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Theme selector icon
                    IconButton(onClick = onThemeToggle) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Theme Toggle"
                        )
                    }

                    // Simulated secure admin toggle shortcut
                    IconButton(onClick = {
                        currentBottomTab = if (currentBottomTab == "ADMIN") "VPN" else "ADMIN"
                    }) {
                        Icon(
                            Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin Area",
                            tint = if (currentBottomTab == "ADMIN") CyberAccentGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }

                    // Notification bell widget with simulated alerts badges
                    var showNotifDialog by remember { mutableStateOf(false) }
                    IconButton(onClick = { showNotifDialog = true }) {
                        Box {
                            Icon(Icons.Filled.Notifications, "Notifications")
                            if (userNotifications.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }

                    if (showNotifDialog) {
                        NotificationsDialog(
                            viewModel = viewModel,
                            notifications = userNotifications,
                            onDismiss = { showNotifDialog = false }
                        )
                    }

                    // Simulated Google AdMob active video ads overlay
                    AdMobDialog(
                        show = viewModel.showAdMobDialog,
                        type = viewModel.adMobType,
                        countdown = viewModel.adMobCountdown
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .testTag("app_navigation_bar")
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                containerColor = Color(0xAE080B10), // Rich semi-transparent dark slate
                tonalElevation = 0.dp
            ) {
                val tabs = listOf(
                    NavigationTabItem("VPN", Icons.Filled.Shield, Icons.Outlined.Shield, viewModel.t("VPN", "ভিপিএন")),
                    NavigationTabItem("SERVERS", Icons.Filled.Language, Icons.Outlined.Language, viewModel.t("Servers", "সার্ভার")),
                    NavigationTabItem("REWARDS", Icons.Filled.Redeem, Icons.Outlined.Redeem, viewModel.t("Get Coins", "ফ্রি কয়েন")),
                    NavigationTabItem("USDT_PREMIUM", Icons.Filled.Paid, Icons.Outlined.Paid, viewModel.t("Premium", "প্রিমিয়াম")),
                    NavigationTabItem("PROFILE", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, viewModel.t("Profile", "প্রোফাইল")),
                    NavigationTabItem("SUPPORT", Icons.Filled.ContactSupport, Icons.Outlined.ContactSupport, viewModel.t("Support", "সাপোর্ট"))
                )

                tabs.forEach { tab ->
                    val isSelected = currentBottomTab == tab.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentBottomTab = tab.route },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentBottomTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "ScreenTransition"
            ) { targetTab ->
                when (targetTab) {
                    "VPN" -> DashboardScreen(viewModel)
                    "SERVERS" -> ServersScreen(viewModel)
                    "REWARDS" -> RewardsScreen(viewModel)
                    "USDT_PREMIUM" -> PremiumUsdtScreen(viewModel)
                    "PROFILE" -> ProfileScreen(viewModel)
                    "SUPPORT" -> SupportScreen(viewModel)
                    "ADMIN" -> {
                        var isAdminCorrect by remember { mutableStateOf(false) }
                        var enteredAdminPass by remember { mutableStateOf("") }
                        var hasAdminError by remember { mutableStateOf(false) }

                        if (isAdminCorrect) {
                            AdminPanelScreen(viewModel)
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0x1BFFFFFF)),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassBorderHighlight(RoundedCornerShape(24.dp)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Lock Icon",
                                            tint = CyberWarning,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.size(12.dp))
                                        Text(
                                            text = viewModel.t("Admin Access Locked", "এডমিন প্যানেল নিষ্ক্রিয়"),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = viewModel.t(
                                                "Only authorized admins are permitted. Please unlock with your password:",
                                                "শুধুমাত্র এডমিনদের প্রবেশাধিকার আছে। অনুগ্রহ করে আপনার পাসওয়ার্ড দিয়ে আনলক করুন:"
                                            ),
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.size(16.dp))

                                        OutlinedTextField(
                                            value = enteredAdminPass,
                                            onValueChange = { enteredAdminPass = it },
                                            singleLine = true,
                                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                            label = { Text(viewModel.t("Admin Password", "এডমিন পাসওয়ার্ড")) },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (hasAdminError) {
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text(
                                                text = viewModel.t("Incorrect Password!", "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"),
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.size(20.dp))

                                        Button(
                                            onClick = {
                                                if (enteredAdminPass == "admin123" || enteredAdminPass == "admin786") {
                                                    isAdminCorrect = true
                                                    hasAdminError = false
                                                } else {
                                                    hasAdminError = true
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberWarning),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = viewModel.t("Verify & Unlock", "ভেরিফাই ও আনলক করুন"),
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    viewModel: VpnViewModel,
    notifications: List<NotificationEntity>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        viewModel.t("App Alerts & Notices", "বার্তা এবং নোটিস"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, "Close")
                    }
                }

                Spacer(modifier = Modifier.size(12.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
                    if (notifications.isEmpty()) {
                        item {
                            Text(
                                viewModel.t("No notifications available.", "কোন নোটিফিকেশন নেই।"),
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        items(notifications) { notif ->
                            NotificationItemRow(notif = notif)
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItemRow(notif: NotificationEntity) {
    Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val badgeColor = when (notif.type) {
                "Offer" -> CyberPrimary
                "Alert" -> CyberWarning
                else -> MaterialTheme.colorScheme.primary
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.size(4.dp))
        Text(notif.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
    }
}


// --- 1. DASHBOARD COMPOSABLE (VPN Screen) ---
@Composable
fun DashboardScreen(viewModel: VpnViewModel) {
    val selectedServer by viewModel.selectedServer.collectAsState()
    val connState by viewModel.connectionState.collectAsState()
    val timeSecs by viewModel.connectedTimeSeconds.collectAsState()
    val dataUsed by viewModel.dataUsedMb.collectAsState()
    val currentPing by viewModel.currentPing.collectAsState()
    val currentSpeed by viewModel.currentSpeedMbps.collectAsState()

    val user by viewModel.currentUser.collectAsState()

    // Circular Glow animations based on state
    val infiniteTransition = rememberInfiniteTransition(label = "RadarPulse")
    val pulseSize by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SizeRatio"
    )

    // Convert seconds to readable Duration String hours:mins:secs
    val formattedDuration = remember(timeSecs) {
        val h = timeSecs / 3600
        val m = (timeSecs % 3600) / 60
        val s = timeSecs % 60
        String.format("%02d:%02d:%02d", h, m, s)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Active Plan Badge
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0x0CFFFFFF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .glassBorderHighlight(RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.WorkspacePremium, 
                    "Badge", 
                    tint = if (user?.isPremium == true) CyberPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Column {
                    Text(
                        text = viewModel.t("Current Subscribed Plan", "বর্তমান সাবস্ক্রিপশন প্ল্যান"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = user?.currentPlan ?: "Free Basic Edition",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (user?.isPremium == true) CyberAccentGreen else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(32.dp))

        // Large Cyber Circular Connect Button inside a Radar Pulse Box
        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated radar ripple rings background
            if (connState == VpnState.CONNECTED || connState == VpnState.CONNECTING) {
                Box(
                    modifier = Modifier
                        .size((200 * pulseSize).dp)
                        .clip(CircleShape)
                        .background(
                            if (connState == VpnState.CONNECTED) CyberAccentGreen.copy(alpha = 0.12f)
                            else Color.Yellow.copy(alpha = 0.12f)
                        )
                )
            }

            // Power Control button
            Button(
                onClick = { viewModel.toggleVpnConnection() },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0F172A)
                ),
                contentPadding = PaddingValues(0.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .size(175.dp)
                    .testTag("vpn_toggle_button")
                    .border(
                        width = 4.dp,
                        brush = Brush.sweepGradient(
                            when (connState) {
                                VpnState.CONNECTED -> listOf(CyberAccentGreen, CyberPrimary, CyberAccentGreen)
                                VpnState.CONNECTING -> listOf(Color.Yellow, CyberSecondary, Color.Yellow)
                                VpnState.DISCONNECTING -> listOf(CyberWarning, Color.DarkGray, CyberWarning)
                                VpnState.DISCONNECTED -> listOf(
                                    Color.White.copy(alpha = 0.15f),
                                    CyberPrimary.copy(alpha = 0.2f),
                                    Color.White.copy(alpha = 0.15f)
                                )
                            }
                        ),
                        shape = CircleShape
                    )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = "Toggle VPN",
                        tint = when (connState) {
                            VpnState.CONNECTED -> CyberAccentGreen
                            VpnState.CONNECTING -> Color.Yellow
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = when (connState) {
                            VpnState.CONNECTED -> viewModel.t("DISCONNECT", "সংযোগ বিচ্ছিন্ন")
                            VpnState.CONNECTING -> viewModel.t("CONNECTING", "সংযোগ হচ্ছে")
                            VpnState.DISCONNECTING -> viewModel.t("SHUTTING...", "বন্ধ হচ্ছে")
                            VpnState.DISCONNECTED -> viewModel.t("TAP TO CONNECT", "ট্যাপ করুন")
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(12.dp))

        // Connection status description
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when (connState) {
                        VpnState.CONNECTED -> CyberAccentGreen.copy(alpha = 0.15f)
                        VpnState.CONNECTING -> Color.Yellow.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = when (connState) {
                    VpnState.CONNECTED -> viewModel.t("CONNECTED SECURELY", "সুরক্ষিতভাবে সংযুক্ত")
                    VpnState.CONNECTING -> viewModel.t("CONFIGURING TUNNEL...", "টানেল তৈরি হচ্ছে...")
                    VpnState.DISCONNECTING -> viewModel.t("RELEASING SECURE IP...", "আইপি খালাস হচ্ছে...")
                    VpnState.DISCONNECTED -> viewModel.t("DISCONNECTED (UNPROTECTED)", "সুরক্ষিত নন")
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = when (connState) {
                    VpnState.CONNECTED -> CyberAccentGreen
                    VpnState.CONNECTING -> Color.Yellow
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        Spacer(modifier = Modifier.size(32.dp))

        // Metrics Row (Ping, Bandwidth, Speed test stats)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DashboardMetricCard(
                label = viewModel.t("DURATION", "সময়কাল"),
                value = if (connState == VpnState.CONNECTED) formattedDuration else "00:00:00",
                icon = Icons.Filled.Timer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(12.dp))
            DashboardMetricCard(
                label = viewModel.t("PING LATENCY", "পিং লেটেন্সি"),
                value = if (connState == VpnState.CONNECTED) "$currentPing ms" else "--- ms",
                icon = Icons.Filled.Speed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DashboardMetricCard(
                label = viewModel.t("DATA USAGE", "ব্যবহৃত ডাটা"),
                value = if (connState == VpnState.CONNECTED) String.format("%.2f MB", dataUsed) else "0.00 MB",
                icon = Icons.Filled.Transform,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(12.dp))
            DashboardMetricCard(
                label = viewModel.t("BANDWIDTH SPEED", "ইন্টারনেট গতি"),
                value = if (connState == VpnState.CONNECTED) String.format("%.1f Mbps", currentSpeed) else "0.0 Mbps",
                icon = Icons.Filled.NetworkCheck,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Selected Server Indicator link
        Card(
            onClick = { /* Interactive Server Detail view link */ },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x12FFFFFF)),
            modifier = Modifier
                .fillMaxWidth()
                .glassBorderHighlight(RoundedCornerShape(24.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = selectedServer?.countryCode?.let { getCountryFlagEmoji(it) } ?: "🌐",
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Column {
                        Text(
                            text = viewModel.t("Active VPN Gate", "সক্রিয় ভিপিএন গেইট"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = selectedServer?.name ?: viewModel.t("Smart Auto Selection", "স্মার্ট অটো নির্বাচন"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedServer?.type ?: "Free",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedServer?.type == "Premium") CyberAccentGreen else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Load: ${selectedServer?.loadPercent ?: 0}%",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
                Icon(Icons.Filled.ArrowForwardIos, "More", modifier = Modifier.size(14.dp))
            }
        }

        Spacer(modifier = Modifier.size(20.dp))

        // Client Protocol Selectors (WireGuard, OpenVPN, IKEv2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                viewModel.t("Secure Protocol", "টানেলিং প্রোটোকল"),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row {
                val protocols = listOf("WireGuard", "OpenVPN", "IKEv2")
                protocols.forEach { proto ->
                    val isSelected = viewModel.activeProtocol == proto
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { viewModel.activeProtocol = proto }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            proto,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // App Background Theme Selector
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x0CFFFFFF)),
            modifier = Modifier
                .fillMaxWidth()
                .glassBorderHighlight(RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = viewModel.t("Customize Background Theme", "আপনার পছন্দের ব্যাকগ্রাউন্ড থিম"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val themes = listOf(
                        Triple("COSMIC", "Cosmic", Color(0xFF8A2BE2)),
                        Triple("OCEAN", "Ocean", Color(0xFF00ADB5)),
                        Triple("AURORA", "Aurora", Color(0xFF10B981)),
                        Triple("CHARCOAL", "Charcoal", Color(0xFF374151))
                    )

                    themes.forEach { (themeKey, name, colorSeed) ->
                        val isSelected = viewModel.backgroundTheme.uppercase() == themeKey
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.backgroundTheme = themeKey }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colorSeed)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))
        AdmobHelper.BannerAd(viewModel = viewModel, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun DashboardMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x0CFFFFFF)),
        modifier = modifier.glassBorderHighlight(RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}


// --- 2. SERVERS SCREEN COMPOSABLE ---
@Composable
fun ServersScreen(viewModel: VpnViewModel) {
    val serversList by viewModel.allServers.collectAsState()
    val isPremiumUser = viewModel.currentUser.collectAsState().value?.isPremium ?: false

    var selectedTabFilter by remember { mutableStateOf("ALL") } // "ALL", "FREE", "PREMIUM", "GAMING", "STREAMING"
    var searchQuery by remember { mutableStateOf("") }

    val filteredServers = remember(serversList, selectedTabFilter, searchQuery) {
        serversList.filter { server ->
            val matchTab = when (selectedTabFilter) {
                "FREE" -> server.type.equals("Free", true)
                "PREMIUM" -> server.type.equals("Premium", true)
                "GAMING" -> server.category.equals("Gaming", true)
                "STREAMING" -> server.category.equals("Streaming", true)
                else -> true
            }
            val matchSearch = server.name.contains(searchQuery, true)
            matchTab && matchSearch && server.isEnabled
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = viewModel.t("Choose Secure Node", "ভিপিএন নোড নির্বাচন করুন"),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = viewModel.t("Secure connection endpoints worldwide", "বিশ্বজুড়ে দ্রুতগতির সুরক্ষিত সংযোগ ব্যবস্থা"),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.size(16.dp))

        // Search text field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(viewModel.t("Search country, city, location...", "দেশ অথবা লোকেশন খুজুন...")) },
            leadingIcon = { Icon(Icons.Filled.Search, "Search") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.size(12.dp))

        // Pill categories filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                FilterPillData("ALL", viewModel.t("All Servers", "সব নোড")),
                FilterPillData("FREE", viewModel.t("Free", "ফ্রি")),
                FilterPillData("PREMIUM", viewModel.t("Premium", "প্রিমিয়াম")),
                FilterPillData("GAMING", viewModel.t("Low Ping Gaming", "গেইমিং")),
                FilterPillData("STREAMING", viewModel.t("Netflix & Streaming", "স্ট্রিমিং"))
            )

            filters.forEach { filterItem ->
                val isActive = selectedTabFilter == filterItem.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedTabFilter = filterItem.id }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        filterItem.label,
                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(16.dp))

        // Server list renderer
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (filteredServers.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.Language,
                            "Search empty",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            viewModel.t("No active servers found.", "কোন সক্রিয় সার্ভার পাওয়া যায়নি।"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                items(filteredServers) { server ->
                    ServerListItemRow(
                        server = server,
                        isPremiumUser = isPremiumUser,
                        onConnect = { viewModel.selectServer(server) },
                        viewModel = viewModel
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(8.dp))
        AdmobHelper.BannerAd(viewModel = viewModel, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun ServerListItemRow(
    server: VpnServerEntity,
    isPremiumUser: Boolean,
    onConnect: () -> Unit,
    viewModel: VpnViewModel
) {
    val isLocked = server.type == "Premium" && !isPremiumUser

    Card(
        onClick = { if (!isLocked) onConnect() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked) Color(0x06FFFFFF) else Color(0x0CFFFFFF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .glassBorderHighlight(RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Flag representation
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = getCountryFlagEmoji(server.countryCode), fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.size(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = server.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        // Server Category tags (Streaming / Gaming)
                        if (server.category != "General") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (server.category == "Gaming") Color(0xFF1E1E2F)
                                        else Color(0xFF2D1E1F)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    server.category,
                                    fontSize = 8.sp,
                                    color = if (server.category == "Gaming") CyberPrimary else CyberWarning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (server.type == "Premium") "Premium VIP" else "Free Server",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (server.type == "Premium") CyberAccentGreen else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Ping: ${server.ping}ms",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            // Connection actions or lock badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Load status bar representation
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 12.dp)) {
                    Text("${server.loadPercent}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.size(2.dp))
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(server.loadPercent.toFloat() / 100f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (server.loadPercent < 50) CyberAccentGreen
                                    else if (server.loadPercent < 80) Color.Yellow
                                    else Color.Red
                                )
                        )
                    }
                }

                if (isLocked) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Premium Locked",
                        tint = CyberWarning,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    IconButton(
                        onClick = onConnect,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, "Connect", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}


// --- 3. REWARDS SCREEN COMPOSABLE (Get Coins) ---
@Composable
fun RewardsScreen(viewModel: VpnViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val globalSettings by viewModel.globalSettings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = viewModel.t("Unlock Free Premium", "বিনামূল্যে কয়েন অর্জন"),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            text = viewModel.t("Complete daily quests and earn coins to redeem VIP premium plans!", "দৈনিক লক্ষ্য পূরণ করুন এবং কয়েন জমিয়ে প্রিমিয়াম প্যাকেজ আনলক করুন!"),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.size(24.dp))

        // Coin Wallet display card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.Paid,
                    "Coins Bank",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = viewModel.t("YOUR COIN BALANCE", "আপনার কয়েন ব্যালেন্স"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${user?.coins ?: 0} 🪙",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Daily claim reward card action
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CalendarMonth, "Check in", tint = CyberPrimary)
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Column {
                        Text(viewModel.t("Daily Reward Quest", "দৈনিক উপহার বোনাস"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(viewModel.t("Claim daily check-in coins easily", "প্রতিদিন চেকইন বোনাস সংগ্রহ করুন"), fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = { viewModel.claimDailyReward() },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("+${globalSettings.coinsDailyReward} 🪙")
                }
            }
        }

        Spacer(modifier = Modifier.size(12.dp))

        // Watch Ads Card Action
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.VideoLabel, "Sporsor Ad", tint = CyberAccentGreen)
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Column {
                        Text(viewModel.t("Watch Ad Video", "স্পনসরকৃত বিজ্ঞাপন দেখুন"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(viewModel.t("Watch full interstitial video ad", "স্পন্সর ভিডিও দেখতে এখানে চাপুন"), fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = { viewModel.triggerWatchAd("COINS") },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberAccentGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("+${globalSettings.coinsAdReward} 🪙")
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Coin Redemption for Premium Plans Section
        Text(
            text = viewModel.t("Redeem Coins for Premium Plans", "কয়েন দিয়ে প্রিমিয়ামে রূপান্তর"),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.size(12.dp))

        // Coin Redemptions Grid List
        Row(modifier = Modifier.fillMaxWidth()) {
            CoinRedeemOptionCard(
                days = 3,
                coins = 300,
                modifier = Modifier.weight(1f),
                onRedeem = { viewModel.redeemPremium(300, 3) },
                viewModel = viewModel
            )
            Spacer(modifier = Modifier.size(12.dp))
            CoinRedeemOptionCard(
                days = 7,
                coins = 600,
                modifier = Modifier.weight(1f),
                onRedeem = { viewModel.redeemPremium(600, 7) },
                viewModel = viewModel
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            CoinRedeemOptionCard(
                days = 30,
                coins = 2000,
                modifier = Modifier.weight(1f),
                onRedeem = { viewModel.redeemPremium(2000, 30) },
                viewModel = viewModel
            )
            Spacer(modifier = Modifier.size(12.dp))
            CoinRedeemOptionCard(
                days = 90,
                coins = 5000,
                modifier = Modifier.weight(1f),
                onRedeem = { viewModel.redeemPremium(5000, 90) },
                viewModel = viewModel
            )
        }

        Spacer(modifier = Modifier.size(24.dp))
        AdmobHelper.BannerAd(viewModel = viewModel, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun CoinRedeemOptionCard(
    days: Int,
    coins: Int,
    modifier: Modifier = Modifier,
    onRedeem: () -> Unit,
    viewModel: VpnViewModel
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x0CFFFFFF)),
        modifier = modifier.glassBorderHighlight(RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(8.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, "Redeem", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = viewModel.t("$days Days Premium", "$days দিন প্রিমিয়াম"),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = "$coins 🪙",
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Button(
                onClick = onRedeem,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Text(viewModel.t("Redeem", "রিডিম করুন"), fontSize = 11.sp)
            }
        }
    }
}


// --- 4. USDT PREMIUM SUBSCRIPTION COMPOSABLE ---
@Composable
fun PremiumUsdtScreen(viewModel: VpnViewModel) {
    val trxList by viewModel.userTransactions.collectAsState()
    val errMessage by viewModel.authError.collectAsState()
    val dbSettings by viewModel.globalSettings.collectAsState()

    var selectedPlanName by remember { mutableStateOf<String?>(null) }
    var selectedPlanPrice by remember { mutableStateOf(0.0) }
    var transactionHashInput by remember { mutableStateOf("") }
    var selectedNetwork by remember { mutableStateOf("TRC20") } // "TRC20", "BEP20"

    val clipboard = LocalClipboardManager.current

    val plans = listOf(
        SubscriptionPlanData("Weekly Base", 2.0, "7 Days", viewModel.t("No Ads, High-Speed Servers", "বিজ্ঞাপনহীন, উচ্চ গতি")),
        SubscriptionPlanData("Monthly VIP", 5.0, "30 Days", viewModel.t("Premium VIP, High-Speed Servers", "সেরা ডেডিকেটেড সার্ফিং")),
        SubscriptionPlanData("3 Months Pro", 12.0, "90 Days", viewModel.t("Full Streaming Fast Pass", "স্ট্রিমিং নিশ্চিত পাশ")),
        SubscriptionPlanData("6 Months Elite", 20.0, "180 Days", viewModel.t("Priority Support, No Lag Gaming", "গেমিংয়ে এবং সাপোর্টে অগ্রাধিকার")),
        SubscriptionPlanData("Yearly Ultimate", 30.0, "365 Days", viewModel.t("Super Savings, Absolute Secure", "বছরের সেরা ছাড় ও চরম নিরাপত্তা")),
        SubscriptionPlanData("Lifetime Unlimited", 99.0, "Forever", viewModel.t("Secure Shield Forever", "আজীবন মেয়াদের নিরাপত্তা"))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = viewModel.t("USDT Premium Gateway", "ইউএসডিটি প্রিমিয়াম গেটওয়ে"),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = viewModel.t("Deposit USDT directly to activate manual VIP accounts instantly", "ম্যানুয়াল প্রিমিয়াম অ্যাকাউন্ট সচল করতে USDT ট্রান্সফার করুন"),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.size(20.dp))

        // Subscription tiers horizontal scroller list
        Text(viewModel.t("Step 1: Choose VIP Package Plan", "ধাপ ১: প্যাকেজ এবং মেয়াদ পছন্দ করুন"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.size(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            plans.forEach { plan ->
                val isSelected = selectedPlanName == plan.name
                Card(
                    onClick = {
                        selectedPlanName = plan.name
                        selectedPlanPrice = plan.priceUsdt
                    },
                    modifier = Modifier.width(160.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(plan.duration, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(plan.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("${plan.priceUsdt} USDT", fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(plan.benefits, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), minLines = 2)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        if (selectedPlanName != null) {
            // Selected Plan overview panel
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Column {
                    Text(viewModel.t("Selected Package Plan Details", "পছন্দকৃত প্যাকেজ বিবরণী"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.size(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedPlanName ?: "", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontSize = 12.sp)
                        Text("${selectedPlanPrice} USDT", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.size(16.dp))

                    Text(viewModel.t("Step 2: Choose Network & Copy Address", "ধাপ ২: নেটওয়ার্ক ও ওয়ালেট কপি করুন"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.size(10.dp))

                    // Column of crypto address network options
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { selectedNetwork = "TRC20" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedNetwork == "TRC20") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selectedNetwork == "TRC20") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("TRC20")
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Button(
                            onClick = { selectedNetwork = "BEP20" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedNetwork == "BEP20") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selectedNetwork == "BEP20") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("BEP20")
                        }
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    // Copy wallet address section
                    val addressToCopy = if (selectedNetwork == "TRC20") dbSettings.usdtWalletTrc20 else dbSettings.usdtWalletBep20
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp, 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(viewModel.t("Copied Target Deposit Address", "ডিপোজিট এড্রেস"), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            Text(addressToCopy, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontFamily = FontFamily.Monospace)
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(addressToCopy))
                        }) {
                            Icon(Icons.Filled.ContentCopy, "Copy Address", modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.size(16.dp))

                    Text(viewModel.t("Step 3: Verification transaction logs", "ধাপ ৩: লেনদেনের তথ্য নিশ্চিত করুন"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.size(8.dp))

                    OutlinedTextField(
                        value = transactionHashInput,
                        onValueChange = { transactionHashInput = it },
                        placeholder = { Text(viewModel.t("Paste Blockchain Transaction ID / Hash", "লেনদেন আইডি / ট্রানজেকশন হ্যাশ দিন")) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Receipt, "Hash") },
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.size(10.dp))

                    // Screenshot uploader mockup
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudUpload, "Upload Screenshot", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.size(8.dp))
                            Column {
                                Text(viewModel.t("Upload Deposit Receipt Image", "ডিপোজিট রিসিট স্ক্রিনশট"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(viewModel.t("Auto-attaching standard simulation file", "স্ট্যান্ডার্ড স্ক্রিনশট অটো ড্রাফট করা হয়েছে"), fontSize = 9.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberAccentGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("ATTACHED", fontSize = 9.sp, color = CyberAccentGreen)
                        }
                    }

                    Spacer(modifier = Modifier.size(16.dp))

                    errMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
                    }

                    Button(
                        onClick = {
                            viewModel.submitUsdtPayment(
                                planName = selectedPlanName ?: "",
                                priceUsdt = selectedPlanPrice,
                                network = selectedNetwork,
                                txHash = transactionHashInput
                            )
                            transactionHashInput = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("usdt_submit_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(viewModel.t("Submit Deposit Information", "আমানতের তথ্য প্রেরণ করুন"))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // History logs
        Text(viewModel.t("Your USDT Transactions History", "আপনার ইউএসডিটি লেনদেন ইতিহাস"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.size(10.dp))

        if (trxList.isEmpty()) {
            Text(
                text = viewModel.t("No transaction history recorded yet.", "কোন ইউএসডিটি লেনদেনের বিবরণী নেই।"),
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
                items(trxList) { trx ->
                    TrxHistoryRowItem(trx = trx, viewModel = viewModel)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                }
            }
        }
    }
}

data class SubscriptionPlanData(val name: String, val priceUsdt: Double, val duration: String, val benefits: String)

@Composable
fun TrxHistoryRowItem(trx: TransactionEntity, viewModel: VpnViewModel) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = trx.planName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "${trx.priceUsdt} USDT (${trx.network})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Hash: ${trx.txHash.take(12)}...${trx.txHash.takeLast(4)}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when (trx.status) {
                            "Approved" -> CyberAccentGreen.copy(alpha = 0.15f)
                            "Rejected" -> CyberWarning.copy(alpha = 0.15f)
                            else -> Color.Yellow.copy(alpha = 0.15f)
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = trx.status,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (trx.status) {
                        "Approved" -> CyberAccentGreen
                        "Rejected" -> CyberWarning
                        else -> Color.Yellow
                    }
                )
            }
        }
    }
}


// --- 5. USER PROFILE SCREEN COMPOSABLE ---
@Composable
fun ProfileScreen(viewModel: VpnViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val history by viewModel.connectionHistory.collectAsState()
    val dbSettings by viewModel.globalSettings.collectAsState()

    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = viewModel.t("User Dashboard Profile", "ব্যবহারকারীর প্রোফাইল"),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.size(16.dp))

        // Account Quick Info Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = user?.username?.take(1)?.uppercase() ?: "U", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    Column {
                        Text(text = user?.username ?: "Guest Account", fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text(text = user?.email ?: "guest-email@domain.com", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }

                Spacer(modifier = Modifier.size(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(viewModel.t("Registered Type", "নিবন্ধন ধরন"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(if (user?.email?.contains("guest") == true) "Guest Session" else "Email Holder", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(viewModel.t("Subscription Plan", "মেয়াদ শেষের তারিখ"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        val expiryTag = if (user?.isPremium == true && user!!.premiumExpiry > System.currentTimeMillis()) {
                            java.text.SimpleDateFormat("dd MMM yyyy").format(java.util.Date(user!!.premiumExpiry))
                        } else {
                            "Non-Premium Basic"
                        }
                        Text(expiryTag, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (user?.isPremium == true) CyberAccentGreen else MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Referrals Platform card details
        Text(viewModel.t("Referrals Reward Platform", "রেফারেল কমিশন প্ল্যাটফর্ম"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.size(10.dp))

        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(viewModel.t("Invite your contacts. If they subscribe, instantly earn referral bonuses!", "আপনার বন্ধুদের ভিপিএন লিংক পাঠান, বন্ধুরা জয়েন করলেই বিনামূল্যে কয়েন বোনাস পাবেন!"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.size(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp, 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(viewModel.t("YOUR REFERRAL CODE", "আপনার রেফারেল কোড"), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                        Text(user?.referralCode ?: "ALIFMOCK", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(user?.referralCode ?: "ALIFMOCK"))
                    }) {
                        Icon(Icons.Filled.CopyAll, "Copy Referral")
                    }
                }

                Spacer(modifier = Modifier.size(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(viewModel.t("Referral Reward Bonus Config:", "রেফারেল প্রতি কয়েন বোনাস:"), fontSize = 12.sp)
                    Text("+${dbSettings.coinsReferralReward} 🪙", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Connection Histories logs list
        Text(viewModel.t("Your Connection Logs History", "সংযোগ ইতিহাস লগ"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.size(10.dp))

        if (history.isEmpty()) {
            Text(
                viewModel.t("No connections detected yet. Run VPN to collect details.", "এখন পর্যন্ত কোন ভিপিএন কানেকশন লগ তৈরি হয়নি। ভিপিএন চালান।"),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(history) { log ->
                    ConnectionHistoryRowItem(log = log, viewModel = viewModel)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Logout action button
        Button(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Filled.Logout, "Logout", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(viewModel.t("Logout Securely", "লগআউট করুন"))
        }
    }
}

@Composable
fun ConnectionHistoryRowItem(log: ConnectionHistoryEntity, viewModel: VpnViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = getCountryFlagEmoji(log.countryCode), fontSize = 20.sp)
            Spacer(modifier = Modifier.size(12.dp))
            Column {
                Text(log.serverName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                // Protocol display
                Text(log.protocol, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = java.text.SimpleDateFormat("HH:mm - dd MMM").format(java.util.Date(log.connectedAt)),
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            // Simulated usage duration if 0 represents dynamic disconnected
            val durStr = if (log.durationSeconds == 0) "Session Active" else "${log.durationSeconds} Secs"
            Text(durStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}


// --- 6. SUPPORT SYSTEM COMPOSABLE ---
@Composable
fun SupportScreen(viewModel: VpnViewModel) {
    var faqExpandedIndex by remember { mutableStateOf(-1) }
    var chatMessageInput by remember { mutableStateOf("") }
    val mockChatHistory = remember { mutableStateListOf<MockChatMessage>() }

    val scope = rememberCoroutineScope()

    val faqs = listOf(
        FaqItem(
            viewModel.t("Is ALIF VPN completely secure?", "আলিফ ভিপিএন কি শতভাগ নিরাপদ?"),
            viewModel.t("Yes! We employ open-source WireGuard and security audited protocols under zero-logs architecture.", "হ্যাঁ! আমরা ওয়্যারগার্ড টানেলিং প্রোটোকল ব্যবহার করি। জিরো-লগ ব্যবস্থার কারণে কোনো ট্র্যাকিং হিস্ট্রি জমা করা হয় না।")
        ),
        FaqItem(
            viewModel.t("How can I purchase USDT premium packages?", "আমি কীভাবে প্রিমিয়ামে আপগ্রেড করব?"),
            viewModel.t("Go to Premium tab, copy wallet address, transfer USDT and provide transaction hash. Approved immediately.", "প্রিমিয়াম ট্যাবে গিয়ে ওয়ালেট এড্রেস এ ডিপোজিট করে ট্রানজেকশন হ্যাশ দিন। সাথে সাথে অ্যাপ্রুভ হয়ে যাবে।")
        ),
        FaqItem(
            viewModel.t("How referral coin balance rewards operate?", "রেফারাল বোনাস কিভাবে কাজ করে?"),
            viewModel.t("Copy your unique referral code from Profile, share with friends, and get bonus coins!", "প্রোফাইল থেকে আপনার রেফারেল কোডটি বন্ধুদের সাথে শেয়ার করুন। তারা যুক্ত হলে কয়েন পাবেন!")
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = viewModel.t("Live Support Center", "গ্রাহক সহায়তা কেন্দ্র"),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = viewModel.t("Contact us 24/7 or read FAQs below", "সাহায্যের জন্য চ্যাট করুন বা প্রশ্নাবলী পড়ুন"),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.size(16.dp))

        // Social links
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                onClick = { /* Simulated link click */ },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0088CC)),
                modifier = Modifier.weight(1f)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Send, "Telegram", tint = Color.White)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Telegram Channel", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.size(8.dp))
            Card(
                onClick = { /* Website URL client */ },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.weight(1f)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Laptop, "Website", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Official Website", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Live Helpdesk Chat Simulation
        Text(viewModel.t("Interactive Helpdesk Chat", "ইন্টারেক্টিভ হেল্পডেস্ক চ্যাট"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.size(10.dp))

        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (mockChatHistory.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    Text(viewModel.t("Admin Support Online. Write a message below!", "এজেন্ট টাইপ করছেন... সাহায্য পেতে মেসেজ পাঠান!"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                }
                            }
                        } else {
                            items(mockChatHistory) { msg ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 8.dp,
                                                    topEnd = 8.dp,
                                                    bottomStart = if (msg.isUser) 8.dp else 0.dp,
                                                    bottomEnd = if (msg.isUser) 0.dp else 8.dp
                                                )
                                            )
                                            .background(
                                                if (msg.isUser) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surface
                                            )
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = msg.content,
                                            fontSize = 11.sp,
                                            color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.size(8.dp))

                Row {
                    OutlinedTextField(
                        value = chatMessageInput,
                        onValueChange = { chatMessageInput = it },
                        placeholder = { Text(viewModel.t("Type massage...", "মেসেজ লিখুন...")) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Button(
                        onClick = {
                            if (chatMessageInput.trim().isNotEmpty()) {
                                val userTxt = chatMessageInput
                                mockChatHistory.add(MockChatMessage(userTxt, true))
                                chatMessageInput = ""
                                // Simulated Agent instant replies query
                                scope.launch {
                                    delay(1000)
                                    val agentReply = when {
                                        userTxt.contains("premium", true) || userTxt.contains("pay", true) || userTxt.contains("কিনবো", true) -> {
                                            viewModel.t(
                                                "Hi there! To activate premium, go to Premium tab, complete crypto deposit, and provide transaction link. Admin executes database update immediately.", 
                                                "হ্যালো! প্রিমিয়াম অ্যাক্টিভ করতে 'Premium' ট্যাব এ ওয়ালেট কপি করে ডিপোজিট করুন ও হ্যাশ সাবমিট করুন। আমরা সাথে সাথে ভেরিফাই করে দিবো।"
                                            )
                                        }
                                        userTxt.contains("banned", true) || userTxt.contains("ব্যান", true) -> {
                                            viewModel.t("Please appeal to support@alifvpn.com for recovery of accounts.", "অ্যাকাউন্ট রিকভার করতে support@alifvpn.com এ লিখুন।")
                                        }
                                        else -> {
                                            viewModel.t("Our Live helpdesk reviewed your query. How can we serve you more?", "গ্রাহক সহায়তা নোটিশ পেয়েছে। আপনাকে কিভাবে সেবা করতে পারি?")
                                        }
                                    }
                                    mockChatHistory.add(MockChatMessage(agentReply, false))
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.Send, "Send")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        // FAQ Section accordion
        Text(viewModel.t("Frequently Answered Questions", "সাধারণ কিছু প্রশ্নাবলী"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.size(10.dp))

        faqs.forEachIndexed { idx, faq ->
            val isExpanded = faqExpandedIndex == idx
            Card(
                onClick = { faqExpandedIndex = if (isExpanded) -1 else idx },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(faq.question, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand FAQ"
                        )
                    }
                    if (isExpanded) {
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(faq.answer, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

data class FaqItem(val question: String, val answer: String)
data class MockChatMessage(val content: String, val isUser: Boolean)


// --- 7. DATABASE INTEGRATED INTERACTS ADMIN PANEL ---
@Composable
fun AdminPanelScreen(viewModel: VpnViewModel) {
    val usersList by viewModel.adminAllUsers.collectAsState()
    val transactionsList by viewModel.adminAllTransactions.collectAsState()
    val serversList by viewModel.allServers.collectAsState()
    val dbSettings by viewModel.globalSettings.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    // Forms for setting VPN server adder/editor
    var sName by remember { mutableStateOf("") }
    var sIp by remember { mutableStateOf("") }
    var sCountry by remember { mutableStateOf("US") }
    var sCategory by remember { mutableStateOf("General") } // "General", "Gaming", "Streaming"
    var sType by remember { mutableStateOf("Free") } // "Free", "Premium"
    var sPing by remember { mutableStateOf("45") }
    var sConfigName by remember { mutableStateOf("") }
    var sConfigContent by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CyberWarning.copy(alpha = 0.15f))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AdminPanelSettings, "Admin Panel", tint = CyberWarning)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "COMMAND CENTRAL ADMIN CONSOLE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = CyberWarning
                )
            }
            Text(
                text = "Observe user records, approve crypto payments and deploy VPN server nodes live.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }

        Spacer(modifier = Modifier.size(16.dp))

        // Navigation tab bar within admin controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val adminTabs = listOf(
                AdminTabItem("STATS", Icons.Filled.Dashboard, viewModel.t("Statistics", "পরিসংখ্যান")),
                AdminTabItem("PAYMENTS", Icons.Filled.Paid, viewModel.t("USDT Audits", "পেমেন্ট রেকর্ড")),
                AdminTabItem("USERS", Icons.Filled.People, viewModel.t("Users list", "ব্যবহারকারী")),
                AdminTabItem("SERVERS", Icons.Filled.Dns, viewModel.t("VPN Nodes", "সার্ভার")),
                AdminTabItem("SETTINGS", Icons.Filled.Settings, viewModel.t("Configs", "সেটিংস"))
            )

            adminTabs.forEach { tab ->
                val isActive = viewModel.currentAdminTab == tab.id
                Button(
                    onClick = { viewModel.currentAdminTab = tab.id },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(tab.icon, tab.label, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(tab.label, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.size(16.dp))

        // Render target Tab
        when (viewModel.currentAdminTab) {
            "STATS" -> {
                // Statistics Summary grid
                Text("App Revenue & Connections Statistics", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.size(12.dp))

                // Calculated stats from Live DB state flows!
                val totalUsersCount = usersList.size
                val premiumUsersCount = usersList.filter { it.isPremium }.size
                val approvedPaymentsUsdt = transactionsList.filter { it.status == "Approved" }.sumOf { it.priceUsdt }
                val pendingPaymentsCount = transactionsList.filter { it.status == "Pending" }.size

                Row(modifier = Modifier.fillMaxWidth()) {
                    AdminStatCard(label = "Total Live Users", value = "$totalUsersCount Profiles", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.size(10.dp))
                    AdminStatCard(label = "Premium VIP Users", value = "$premiumUsersCount VIP", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.size(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    AdminStatCard(label = "USDT Received", value = "$approvedPaymentsUsdt USDT", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.size(10.dp))
                    AdminStatCard(label = "Pending USDT Audits", value = "$pendingPaymentsCount Audits", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.size(20.dp))

                Card {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Active Systems Check", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.size(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Database Sync State:", fontSize = 11.sp)
                            Text("Active SQLite/Room Local", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CyberAccentGreen)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mock VPN Tunneling Status:", fontSize = 11.sp)
                            Text("Healthy (Online)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CyberAccentGreen)
                        }
                    }
                }
            }

            "PAYMENTS" -> {
                Text("Verification Audit queue", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Approve or Reject USDT custom hashing manually below.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.size(12.dp))

                if (transactionsList.isEmpty()) {
                    Text("No transactions submitted for audit yet.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        transactionsList.forEach { trx ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (trx.status == "Pending") MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Username: ${trx.username}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Plan Duration requested: ${trx.planName}", fontSize = 12.sp)
                                            Text("Amount: ${trx.priceUsdt} USDT (${trx.network})", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (trx.status == "Approved") CyberAccentGreen.copy(alpha = 0.15f)
                                                    else if (trx.status == "Rejected") CyberWarning.copy(alpha = 0.15f)
                                                    else Color.Yellow.copy(alpha = 0.15f)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                trx.status,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (trx.status == "Approved") CyberAccentGreen else if (trx.status == "Rejected") CyberWarning else Color.Yellow
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.size(8.dp))

                                    Text("Tx Hash: ${trx.txHash}", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    Text("Mock Deposit Image screenshot: ${trx.screenshotPath}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))

                                    if (trx.status == "Pending") {
                                        Spacer(modifier = Modifier.size(12.dp))
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { viewModel.adminApprovePayment(trx) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberAccentGreen, contentColor = Color.Black),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Approve Account VIP")
                                            }
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Button(
                                                onClick = { viewModel.adminRejectPayment(trx) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Reject")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "USERS" -> {
                Text("Search & Modify simulated profiles", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by username or email...") },
                    leadingIcon = { Icon(Icons.Filled.Search, "Search") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.size(12.dp))

                val filteredUsers = usersList.filter {
                    it.username.contains(searchQuery, true) || it.email.contains(searchQuery, true)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredUsers.forEach { userRow ->
                        Card {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(userRow.username, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(userRow.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }

                                    Row {
                                        if (userRow.isPremium) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(CyberAccentGreen.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("PRO VIP", fontSize = 9.sp, color = CyberAccentGreen, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (userRow.isBanned) {
                                            Spacer(modifier = Modifier.size(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("BANNED", fontSize = 9.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.size(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Wallet Balance: ${userRow.coins} 🪙", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                                    Row {
                                        TextButton(onClick = { viewModel.adminAdjustUserCoins(userRow, 100) }) {
                                            Text("+100 🪙", fontSize = 11.sp)
                                        }
                                        TextButton(onClick = { viewModel.adminGiveFreePremium(userRow, 30) }) {
                                            Text("+30 Days VIP", fontSize = 11.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.size(8.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    if (userRow.isBanned) {
                                        Button(
                                            onClick = { viewModel.adminUnbanUser(userRow) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("Unban", fontSize = 11.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.adminBanUser(userRow) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("Ban Accounts", fontSize = 11.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.size(8.dp))

                                    OutlinedButton(
                                        onClick = { viewModel.adminDeleteUser(userRow.id) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Delete Profile", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "SERVERS" -> {
                Text("Manage Active Server Nodes", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.size(10.dp))

                // Server insertion expander card form
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f))) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add New VPN Server Route", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.size(8.dp))

                        OutlinedTextField(
                            value = sName,
                            onValueChange = { sName = it },
                            label = { Text("Server Location / Host Label") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        OutlinedTextField(
                            value = sIp,
                            onValueChange = { sIp = it },
                            label = { Text("Mock Server IPAddress") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.size(8.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = sCountry,
                                onValueChange = { sCountry = it },
                                label = { Text("Country ISO Code (e.g., US, BD)") },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            OutlinedTextField(
                                value = sPing,
                                onValueChange = { sPing = it },
                                label = { Text("Mock Ping (ms)") },
                                modifier = Modifier.weight(1.0f)
                            )
                        }

                        Spacer(modifier = Modifier.size(10.dp))

                        // Category pickers
                        Text("Classification Node Category:", fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("General", "Gaming", "Streaming").forEach { cat ->
                                val isCat = sCategory == cat
                                FilterChip(
                                    selected = isCat,
                                    onClick = { sCategory = cat },
                                    label = { Text(cat, fontSize = 10.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(6.dp))

                        Text("Tier Access Type:", fontSize = 11.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Free", "Premium").forEach { type ->
                                val isType = sType == type
                                FilterChip(
                                    selected = isType,
                                    onClick = { sType = type },
                                    label = { Text(type, fontSize = 10.sp) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("VPN Server Configuration File (.ovpn / .conf):", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.size(4.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = sConfigName,
                                onValueChange = { sConfigName = it },
                                label = { Text("Config File Name (e.g. US_NewYork.ovpn)") },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Button(
                                onClick = {
                                    sConfigName = "${sName.replace(" ", "_").ifBlank { "server" }}.ovpn"
                                    sConfigContent = """
                                        client
                                        dev tun
                                        proto udp
                                        remote ${sIp.ifBlank { "192.162.25.1" }} 1194
                                        resolv-retry infinite
                                        nobind
                                        persist-key
                                        persist-tun
                                        cipher AES-256-GCM
                                        auth SHA512
                                        verbosity 3
                                        <ca>
                                        -----BEGIN CERTIFICATE-----
                                        MIIFdzCCBF+gAwIBAgIJAOc843t8S6vTMA0GCSqGSIb3DQEBCwUAMHcxCzAJBgNV
                                        ...
                                        -----END CERTIFICATE-----
                                        </ca>
                                    """.trimIndent()
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text("Upload File", fontSize = 11.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.size(8.dp))
                        OutlinedTextField(
                            value = sConfigContent,
                            onValueChange = { sConfigContent = it },
                            label = { Text("Configuration File Content (.ovpn / .conf)") },
                            modifier = Modifier.fillMaxWidth().height(115.dp),
                            maxLines = 6
                        )

                        Spacer(modifier = Modifier.size(12.dp))

                        Button(
                            onClick = {
                                if (sName.isNotEmpty() && sIp.isNotEmpty()) {
                                    viewModel.adminAddServer(
                                        name = sName,
                                        countryCode = sCountry,
                                        type = sType,
                                        category = sCategory,
                                        ip = sIp,
                                        ping = sPing.toIntOrNull() ?: 55,
                                        configName = sConfigName.ifBlank { null },
                                        configData = sConfigContent.ifBlank { null }
                                    )
                                    sName = ""
                                    sIp = ""
                                    sConfigName = ""
                                    sConfigContent = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Deploy VPN Node To Database")
                        }
                    }
                }

                Spacer(modifier = Modifier.size(16.dp))

                // List of servers to delete/toggle
                Text("Database Server Routes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.size(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    serversList.forEach { server ->
                        Card {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = getCountryFlagEmoji(server.countryCode), fontSize = 20.sp)
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Column {
                                        Text(server.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${server.type} - IP: ${server.ipAddress}", fontSize = 10.sp)
                                            if (!server.configFileName.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.size(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(CyberAccentGreen.copy(alpha = 0.15f))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = "📄 ${server.configFileName}",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CyberAccentGreen
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row {
                                    IconButton(onClick = { viewModel.adminToggleServerState(server) }) {
                                        Icon(
                                            imageVector = if (server.isEnabled) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                            contentDescription = "Toggle state",
                                            tint = if (server.isEnabled) CyberAccentGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.adminDeleteServer(server.id) }) {
                                        Icon(Icons.Filled.Delete, "Delete server", tint = CyberWarning)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "SETTINGS" -> {
                Text("Modify Global App Settings & Broadcasts", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.size(10.dp))

                var localTg by remember { mutableStateOf(dbSettings.telegramLink) }
                var localWalletTrc by remember { mutableStateOf(dbSettings.usdtWalletTrc20) }
                var localWalletBep by remember { mutableStateOf(dbSettings.usdtWalletBep20) }
                var localAppName by remember { mutableStateOf(dbSettings.appName) }
                var localAppLogoEmoji by remember { mutableStateOf(dbSettings.appLogoEmoji) }

                OutlinedTextField(
                    value = localAppName,
                    onValueChange = { localAppName = it },
                    label = { Text("App Name Under Custom Branding") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = localAppLogoEmoji,
                    onValueChange = { localAppLogoEmoji = it },
                    label = { Text("App Logo Emoji") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = localTg,
                    onValueChange = { localTg = it },
                    label = { Text("Telegram Link URL") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = localWalletTrc,
                    onValueChange = { localWalletTrc = it },
                    label = { Text("Manual USDT Deposit TRC20 Wallet") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = localWalletBep,
                    onValueChange = { localWalletBep = it },
                    label = { Text("Manual USDT Deposit BEP20 Wallet") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(12.dp))

                Button(
                    onClick = {
                        viewModel.adminUpdateSettings(
                            dbSettings.copy(
                                appName = localAppName,
                                appLogoEmoji = localAppLogoEmoji,
                                telegramLink = localTg,
                                usdtWalletTrc20 = localWalletTrc,
                                usdtWalletBep20 = localWalletBep
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save configuration Changes")
                }

                Spacer(modifier = Modifier.size(24.dp))

                // Send Promotional/Alert Notification
                var annTitle by remember { mutableStateOf("") }
                var annMsg by remember { mutableStateOf("") }

                Text("Broadcast Global Notification", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = annTitle,
                    onValueChange = { annTitle = it },
                    label = { Text("Notification Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(8.dp))

                OutlinedTextField(
                    value = annMsg,
                    onValueChange = { annMsg = it },
                    label = { Text("Notice System Message") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.size(12.dp))

                Button(
                    onClick = {
                        if (annTitle.trim().isNotEmpty() && annMsg.trim().isNotEmpty()) {
                            viewModel.adminSendAnnouncement(annTitle, annMsg, "Offer")
                            annTitle = ""
                            annMsg = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Broadcast Alert Notification")
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x0CFFFFFF)),
        modifier = modifier.glassBorderHighlight(RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.size(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}

data class AdminTabItem(val id: String, val icon: ImageVector, val label: String)


// --- 8. GLOBAL AD ADMOB OVERLAY SIMULATOR ---
@Composable
fun AdSimulationOverlays(viewModel: VpnViewModel) {
    val showRewarded by remember { derivedStateOf { viewModel.showRewardedAdOverlay } }
    val progressCount by remember { derivedStateOf { viewModel.adProgressCountdown } }

    if (showRewarded) {
        Dialog(onDismissRequest = { /* Force watch countdown */ }) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1527)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .border(1.5.dp, CyberPrimary, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberAccentGreen)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("GOOG ADMOB", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }

                        if (progressCount <= 0) {
                            IconButton(onClick = { viewModel.closeAdOverlay() }) {
                                Icon(Icons.Filled.Close, "Dismiss Video", tint = Color.White)
                            }
                        } else {
                            Text("Ad closing in $progressCount...", color = Color.White, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.size(24.dp))

                    Icon(
                        Icons.Filled.Slideshow,
                        "Video Player Ad",
                        tint = CyberPrimary,
                        modifier = Modifier.size(72.dp)
                    )

                    Spacer(modifier = Modifier.size(16.dp))

                    Text(
                        "AdMob Rewarded Video Playback",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        "Enjoy premium internet with unlimited high-speed nodes. Supporting our sponsors keeps ALIF VPN accessible for everyone!",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Spacer(modifier = Modifier.size(16.dp))

                    if (progressCount > 0) {
                        CircularProgressIndicator(
                            progress = { progressCount.toFloat() / 5.0f },
                            color = CyberPrimary,
                            strokeWidth = 4.dp
                        )
                    } else {
                        Button(
                            onClick = { viewModel.closeAdOverlay() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberAccentGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("CLAIM FREE COINS ✅")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdMobDialog(
    show: Boolean,
    type: String, // "CONNECT" or "DISCONNECT"
    countdown: Int
) {
    if (show) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {} // Force view of video ad, cannot dismiss
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131124)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .glassBorderHighlight(RoundedCornerShape(24.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFC107).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFC107))
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Google AdMob Reward Video",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFC107)
                        )
                    }

                    Spacer(modifier = Modifier.size(20.dp))

                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x0CFFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Playing video ad",
                                tint = CyberPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                "Video Ad Playing",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(20.dp))

                    val messageText = if (type == "CONNECT") {
                        "ভিপিএন সুরক্ষিতভাবে কানেক্ট করার জন্য এডটি শেষ হওয়া পর্যন্ত অপেক্ষা করুন..."
                    } else {
                        "ভিপিএন সুরক্ষিতভাবে ডিসকানেক্ট করার জন্য এডটি শেষ হওয়া পর্যন্ত অপেক্ষা করুন..."
                    }

                    Text(
                        text = messageText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.size(16.dp))

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(CyberPrimary.copy(alpha = 0.12f))
                            .border(1.5.dp, CyberPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = countdown.toString(),
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = CyberPrimary
                        )
                    }

                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        "Seconds Remaining",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}
