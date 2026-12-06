package com.example.arisanku

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            MobileAds.initialize(this) { Log.d("MyApp", "AdMob siap") }
        } catch (e: Exception) {
            Log.e("MyApp", "AdMob gagal: ${e.message}")
        }
    }
}
