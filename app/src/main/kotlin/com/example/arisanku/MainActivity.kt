package com.example.arisanku

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.MobileAds
import com.example.arisanku.ui.CreateGroupScreen
import com.example.arisanku.ui.GroupDetailScreen
import com.example.arisanku.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            MobileAds.initialize(this) { Log.d("MAIN", "AdMob siap") }

            setContent {
                AppContent()
            }
        } catch (e: Exception) {
            Log.e("MAIN", "CRASH: ${e.message}", e)
            runOnUiThread { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
        }
    }
}

@Composable
fun AppContent() {
    var screen: Screen by remember { mutableStateOf<Screen>(Screen.Home) }
    
    when (val currentScreen: Screen = screen) {
        is Screen.Home -> {
            HomeScreen(
                onGoToCreate = { screen = Screen.Create },
                onOpenGroup = { id: Long -> screen = Screen.Detail(id) }
            )
        }
        is Screen.Create -> {
            CreateGroupScreen(
                onBack = { screen = Screen.Home },
                onCreated = { id: Long -> screen = Screen.Detail(id) }
            )
        }
        is Screen.Detail -> {
            GroupDetailScreen(
                groupId = currentScreen.id,
                onBack = { screen = Screen.Home }
            )
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Create : Screen()
    data class Detail(val id: Long) : Screen()
}
