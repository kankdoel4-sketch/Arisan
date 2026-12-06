package com.example.arisanku

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            // Sederhanakan init AdMob biar tidak error
            MobileAds.initialize(this)
            Log.d("MyApp", "AdMob berhasil diinisialisasi")
        } catch (e: Exception) {
            Log.e("MyApp", "Gagal init AdMob: ${e.message}")
        }
    }
}
