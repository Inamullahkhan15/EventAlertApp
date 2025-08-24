package com.example.collegealertapp

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.RequestConfiguration

object AdMobHelper {
    private const val TAG = "AdMobHelper"
    
    // Test Ad Unit IDs (Replace with your real IDs for production)
    private const val BANNER_AD_UNIT_ID = "ca-app-pub-7737386188087700/9264658993"
    private const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-7737386188087700/2490564758"
    private const val REWARDED_AD_UNIT_ID = "ca-app-pub-7737386188087700/1660698811"
    
    // Check if app is running in debug mode
    private fun isDebugMode(context: Context): Boolean {
        return (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    
    fun initialize(context: Context) {
        try {
            // Check if app is in debug mode
            if (isDebugMode(context)) {
                Log.w(TAG, "App is running in debug mode - AdMob may not work properly")
            }
            
            // Check if Google Play Services is available before initializing AdMob
            val googleApiAvailability = com.google.android.gms.common.GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
            
            if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
                Log.w(TAG, "Google Play Services not available, skipping AdMob initialization")
                return
            }
            
            MobileAds.initialize(context) { initializationStatus ->
                Log.d(TAG, "AdMob initialized: ${initializationStatus.adapterStatusMap}")
            }
            
            // Set test device for development
            val testDeviceIds = listOf(
                "33BE2250B43518CCDA7DE426D04EE231", // Test device ID
                "EMULATOR" // For emulator testing
            )
            val configuration = RequestConfiguration.Builder()
                .setTestDeviceIds(testDeviceIds)
                .build()
            MobileAds.setRequestConfiguration(configuration)
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AdMob: ${e.message}")
        }
    }
    
    fun loadInterstitialAd(context: Context, onAdLoaded: (() -> Unit)? = null) {
        val adRequest = AdRequest.Builder().build()
        
        InterstitialAd.load(
            context,
            INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded")
                    interstitialAd = ad
                    onAdLoaded?.invoke()
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad dismissed")
                            interstitialAd = null
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                            interstitialAd = null
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad showed")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "Interstitial ad failed to load: ${loadAdError.message}")
                    interstitialAd = null
                }
            }
        )
    }
    
    fun showInterstitialAd(activity: Activity, onAdClosed: (() -> Unit)? = null) {
        interstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad dismissed")
                    interstitialAd = null
                    onAdClosed?.invoke()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                    interstitialAd = null
                    onAdClosed?.invoke()
                }
                
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad showed")
                }
            }
            ad.show(activity)
        } ?: run {
            Log.d(TAG, "Interstitial ad not ready")
            onAdClosed?.invoke()
        }
    }
    
    fun loadRewardedAd(context: Context, onAdLoaded: (() -> Unit)? = null) {
        val adRequest = AdRequest.Builder().build()
        
        RewardedAd.load(
            context,
            REWARDED_AD_UNIT_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Rewarded ad loaded")
                    rewardedAd = ad
                    onAdLoaded?.invoke()
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
                    rewardedAd = null
                }
            }
        )
    }
    
    fun showRewardedAd(activity: Activity, onRewarded: (() -> Unit)? = null, onAdClosed: (() -> Unit)? = null) {
        rewardedAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad dismissed")
                    rewardedAd = null
                    onAdClosed?.invoke()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "Rewarded ad failed to show: ${adError.message}")
                    rewardedAd = null
                    onAdClosed?.invoke()
                }
                
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad showed")
                }
            }
            
            ad.show(activity) { 
                Log.d(TAG, "User earned reward")
                onRewarded?.invoke()
            }
        } ?: run {
            Log.d(TAG, "Rewarded ad not ready")
            onAdClosed?.invoke()
        }
    }
    
    fun getBannerAdUnitId(): String = BANNER_AD_UNIT_ID
    
    fun isInterstitialAdReady(): Boolean = interstitialAd != null
    
    fun isRewardedAdReady(): Boolean = rewardedAd != null
}
