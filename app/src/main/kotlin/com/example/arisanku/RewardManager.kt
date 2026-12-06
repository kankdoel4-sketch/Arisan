package com.example.arisanku

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object RewardManager {
    // Ganti dengan ID AdMob kamu sendiri nanti ya
    private const val AD_UNIT_ID = "ca-app-pub-7323040896053175/6009115273"
    private var rewardedAd: RewardedAd? = null
    private var onUserEarnedReward: (() -> Unit)? = null
    private var onAdDismissed: (() -> Unit)? = null

    fun loadAd(activity: Activity) {
        val adRequest = com.google.android.gms.ads.AdRequest.Builder().build()
        RewardedAd.load(activity, AD_UNIT_ID, adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    Log.d("REWARD", "Iklan berhasil dimuat")
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    Log.e("REWARD", "Gagal muat iklan: ${error.message}")
                }
            })
    }

    fun showAd(
        activity: Activity,
        onReward: () -> Unit,
        onDismiss: () -> Unit = {}
    ) {
        onUserEarnedReward = onReward
        onAdDismissed = onDismiss

        if (rewardedAd == null) {
            Log.d("REWARD", "Iklan belum siap, coba lagi nanti")
            loadAd(activity)
            onDismiss()
            return
        }

        rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                rewardedAd = null
            }
            override fun onAdDismissedFullScreenContent() {
                loadAd(activity)
                onAdDismissed()
            }
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadAd(activity)
                onDismissed()
            }
        }

        rewardedAd?.show(activity) {
            Log.d("REWARD", "User dapat reward!")
            onUserEarnedReward?.invoke()
        }
    }
}
