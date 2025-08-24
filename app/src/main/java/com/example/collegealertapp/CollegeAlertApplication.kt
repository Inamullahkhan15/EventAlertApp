package com.example.collegealertapp

import android.app.Application
import android.util.Log
import com.example.collegealertapp.AdMobHelper
import com.google.android.gms.common.GoogleApiAvailability

class CollegeAlertApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        try {
            // Check Google Play Services availability
            val googleApiAvailability = GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this)
            
            if (resultCode == com.google.android.gms.common.ConnectionResult.SUCCESS) {
                Log.d("CollegeAlertApp", "Google Play Services is available")
                
                // Initialize AdMob only if Google Play Services is available
                AdMobHelper.initialize(this)
                
                // Load initial ads with delay to ensure proper initialization
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    try {
                        AdMobHelper.loadInterstitialAd(this)
                        AdMobHelper.loadRewardedAd(this)
                    } catch (e: Exception) {
                        Log.e("CollegeAlertApp", "Failed to load initial ads: ${e.message}")
                    }
                }, 2000) // 2 second delay
                
            } else {
                Log.e("CollegeAlertApp", "Google Play Services is not available: $resultCode")
                // Don't initialize AdMob if Google Play Services is not available
            }
        } catch (e: Exception) {
            Log.e("CollegeAlertApp", "Error during initialization: ${e.message}")
            // Continue app initialization even if AdMob fails
        }
    }
}
