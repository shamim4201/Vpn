package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdmobHelper {
    private const val TAG = "AdmobHelper"

    // Ad Unit IDs
    const val BANNER_ID = "ca-app-pub-1131981412237081/8651187221"
    const val INTERSTITIAL_ID = "ca-app-pub-1131981412237081/4732460221"
    const val REWARDED_ID = "ca-app-pub-1131981412237081/5833452196"
    const val APP_OPEN_ID = "ca-app-pub-1131981412237081/5059763285"

    // preloaded advertisements
    private var preloadedInterstitialAd: InterstitialAd? = null
    private var preloadedRewardedAd: RewardedAd? = null
    private var preloadedAppOpenAd: AppOpenAd? = null

    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var isAppOpenLoading = false

    /**
     * Initializes the Google AdMob Mobile Ads SDK and hooks App Open lifecycle
     */
    fun initialize(context: Context, onComplete: () -> Unit = {}) {
        try {
            MobileAds.initialize(context) { status ->
                Log.d(TAG, "AdMob SDK Initialized. Status: $status")
                try {
                    onComplete()
                } catch (t: Throwable) {
                    Log.e(TAG, "OnComplete callback failed: ${t.message}")
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error initializing AdMob SDK: ${t.message}")
            try {
                onComplete() // Trigger callback anyway as a safe fallback
            } catch (x: Throwable) {
                // Ignore nested fallback exceptions
            }
        }
    }

    /**
     * Helper to check if ads should be blocked for premium users
     */
    fun shouldShowAds(viewModel: VpnViewModel): Boolean {
        val user = viewModel.currentUser.value
        return user == null || !user.isPremium
    }

    // ==========================================
    // 1. BANNER AD (COMPOSABLE INTEROP)
    // ==========================================
    @Composable
    fun BannerAd(viewModel: VpnViewModel, modifier: Modifier = Modifier) {
        if (!shouldShowAds(viewModel)) return

        var isError by remember { mutableStateOf(false) }

        if (isError) {
            // Elegant, beautiful fallback placeholder card on development emulators or when ads load fails
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        color = Color(0xFF161B22),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0xFF21262D),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = Color(0xFF2EA44F),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        androidx.compose.material3.Text(
                            text = "SPONSORED AD",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    androidx.compose.material3.Text(
                        text = "Real AdMob Banner will show here on mobile",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            AndroidView(
                modifier = modifier,
                factory = { context ->
                    try {
                        AdView(context).apply {
                            setAdSize(AdSize.BANNER)
                            adUnitId = BANNER_ID
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                            loadAd(AdRequest.Builder().build())
                        }
                    } catch (t: Throwable) {
                        Log.e(TAG, "AdView initialization crashed inside factory: ${t.message}")
                        isError = true
                        android.view.View(context) // Safe placeholder to prevent layout composition failure
                    }
                },
                update = { adView ->
                    // Banner standard updates if needed
                }
            )
        }
    }

    // ==========================================
    // 2. INTERSTITIAL ADS
    // ==========================================
    fun preloadInterstitialAd(context: Context) {
        try {
            if (preloadedInterstitialAd != null || isInterstitialLoading) return
            isInterstitialLoading = true

            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                INTERSTITIAL_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(interstitialAd: InterstitialAd) {
                        preloadedInterstitialAd = interstitialAd
                        isInterstitialLoading = false
                        Log.d(TAG, "Interstitial Ad loaded successfully")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        preloadedInterstitialAd = null
                        isInterstitialLoading = false
                        Log.e(TAG, "Interstitial Ad failed to load: ${loadAdError.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Error preloading Interstitial Ad: ${t.message}")
            isInterstitialLoading = false
        }
    }

    fun showInterstitialAd(activity: Activity, viewModel: VpnViewModel, onAdClosed: () -> Unit) {
        try {
            if (!shouldShowAds(viewModel)) {
                onAdClosed()
                return
            }

            val ad = preloadedInterstitialAd
            if (ad != null) {
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "Interstitial Ad dismissed")
                        preloadedInterstitialAd = null
                        preloadInterstitialAd(activity) // Preload next one
                        onAdClosed()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.e(TAG, "Interstitial Ad failed to show: ${adError.message}")
                        preloadedInterstitialAd = null
                        preloadInterstitialAd(activity)
                        onAdClosed()
                    }
                }
                ad.show(activity)
            } else {
                Log.d(TAG, "Interstitial Ad is not preloaded, showing fallback directly")
                preloadInterstitialAd(activity)
                onAdClosed()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error showing Interstitial Ad: ${t.message}")
            onAdClosed()
        }
    }

    // ==========================================
    // 3. REWARDED ADS
    // ==========================================
    fun preloadRewardedAd(context: Context) {
        try {
            if (preloadedRewardedAd != null || isRewardedLoading) return
            isRewardedLoading = true

            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                context,
                REWARDED_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(rewardedAd: RewardedAd) {
                        preloadedRewardedAd = rewardedAd
                        isRewardedLoading = false
                        Log.d(TAG, "Rewarded Ad loaded successfully")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        preloadedRewardedAd = null
                        isRewardedLoading = false
                        Log.e(TAG, "Rewarded Ad failed to load: ${loadAdError.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Error preloading Rewarded Ad: ${t.message}")
            isRewardedLoading = false
        }
    }

    fun showRewardedAd(
        activity: Activity,
        viewModel: VpnViewModel,
        onRewardEarned: (amount: Int) -> Unit,
        onAdClosed: () -> Unit
    ) {
        try {
            if (!shouldShowAds(viewModel)) {
                onAdClosed()
                return
            }

            val ad = preloadedRewardedAd
            if (ad != null) {
                var earnedReward = false
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "Rewarded Ad dismissed")
                        preloadedRewardedAd = null
                        preloadRewardedAd(activity) // Preload next one
                        if (!earnedReward) {
                            onAdClosed()
                        }
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.e(TAG, "Rewarded Ad failed to show: ${adError.message}")
                        preloadedRewardedAd = null
                        preloadRewardedAd(activity)
                        onAdClosed()
                    }
                }
                ad.show(activity) { rewardItem ->
                    earnedReward = true
                    Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                    onRewardEarned(rewardItem.amount)
                    onAdClosed()
                }
            } else {
                Log.d(TAG, "Rewarded ad is not ready, fallback to simulated flow")
                preloadRewardedAd(activity)
                // Trigger local simulation flow as a foolproof fallback
                viewModel.runAdMobFlow("CONNECT") {
                    onRewardEarned(20) // default 20 coins
                    onAdClosed()
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error showing Rewarded Ad: ${t.message}")
            // Trigger local simulation flow as a foolproof fallback
            viewModel.runAdMobFlow("CONNECT") {
                onRewardEarned(20) // default 20 coins
                onAdClosed()
            }
        }
    }

    // ==========================================
    // 4. APP OPEN ADS
    // ==========================================
    fun preloadAppOpenAd(context: Context) {
        try {
            if (preloadedAppOpenAd != null || isAppOpenLoading) return
            isAppOpenLoading = true

            val adRequest = AdRequest.Builder().build()
            AppOpenAd.load(
                context,
                APP_OPEN_ID,
                adRequest,
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(appOpenAd: AppOpenAd) {
                        preloadedAppOpenAd = appOpenAd
                        isAppOpenLoading = false
                        Log.d(TAG, "App Open Ad loaded successfully")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        preloadedAppOpenAd = null
                        isAppOpenLoading = false
                        Log.e(TAG, "App Open Ad failed to load: ${loadAdError.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Error preloading App Open Ad: ${t.message}")
            isAppOpenLoading = false
        }
    }

    fun showAppOpenAd(activity: Activity, viewModel: VpnViewModel, onAdClosed: () -> Unit = {}) {
        try {
            if (!shouldShowAds(viewModel)) {
                onAdClosed()
                return
            }

            val ad = preloadedAppOpenAd
            if (ad != null) {
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "App Open Ad dismissed")
                        preloadedAppOpenAd = null
                        preloadAppOpenAd(activity)
                        onAdClosed()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.e(TAG, "App Open Ad failed to show: ${adError.message}")
                        preloadedAppOpenAd = null
                        preloadAppOpenAd(activity)
                        onAdClosed()
                    }
                }
                ad.show(activity)
            } else {
                Log.d(TAG, "App Open Ad not loaded yet, parsing next preload")
                preloadAppOpenAd(activity)
                onAdClosed()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error showing App Open Ad: ${t.message}")
            onAdClosed()
        }
    }
}
