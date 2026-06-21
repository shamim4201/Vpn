package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.data.VpnDatabase
import com.example.data.VpnRepository
import com.example.ui.AlifVpnApp
import com.example.ui.VpnViewModel
import com.example.ui.VpnViewModelFactory
import com.example.ui.AdmobHelper

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: VpnViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Jetpack Room Persistence & Core MVVM components
        val database = VpnDatabase.getDatabase(applicationContext)
        val repository = VpnRepository(database.vpnDao())
        val factory = VpnViewModelFactory(application, repository)
        viewModel = ViewModelProvider(this, factory)[VpnViewModel::class.java]

        // Load compose UI immediately to ensure the screen renders and is visible to the user
        setContent {
            AlifVpnApp(viewModel = viewModel)
        }

        // Initialize Google Mobile Ads SDK completely asynchronously to prevent blocking the UI
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                AdmobHelper.initialize(this@MainActivity) {
                    AdmobHelper.preloadAppOpenAd(applicationContext)
                    AdmobHelper.preloadInterstitialAd(applicationContext)
                    AdmobHelper.preloadRewardedAd(applicationContext)
                }
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "AdMob initialization failed: ${e.message}")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.currentActivity = this
        }
    }

    override fun onPause() {
        super.onPause()
        if (::viewModel.isInitialized && viewModel.currentActivity == this) {
            viewModel.currentActivity = null
        }
    }
}
