package com.example.arisanku

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.google.android.gms.ads.MobileAds
import com.example.arisanku.ui.CreateGroupScreen
import com.example.arisanku.ui.GroupDetailScreen
import com.example.arisanku.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            // Wajib init AdMob dulu — lupa = CRASH!
            MobileAds.initialize(this) { Log.d("MAIN", "AdMob siap") }

            setContent {
                var screen by remember { mutableStateOf<Screen>(Screen.Home) }
                when (val s = screen) {
                    Screen.Home -> HomeScreen(
                        onGoToCreate = { screen = Screen.Create },
                        onOpenGroup = { id -> screen = Screen.Detail(id) }
                    )
                    Screen.Create -> CreateGroupScreen(
                        onBack = { screen = Screen.Home },
                        onCreated = { id -> screen = Screen.Detail(id) }
                    )
                    is Screen.Detail -> GroupDetailScreen(
                        groupId = s.id,
                        onBack = { screen = Screen.Home }
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("MAIN", "CRASH: ${e.message}", e)
            runOnUiThread { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Create : Screen()
    data class Detail(val id: Long) : Screen()
}
