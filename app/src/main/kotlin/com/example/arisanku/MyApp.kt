package com.example.arisanku

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            MobileAds.initialize(this) { status ->
                Log.d("MyApp", "AdMob siap: ${status.adapterStatuses.size} adapter")
            }
        } catch (e: Exception) {
            Log.e("MyApp", "Gagal init AdMob: ${e.message}")
        }
    }
}
