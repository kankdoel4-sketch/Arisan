package com.example.arisanku.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.arisanku.RewardManager
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.AppPreferences
import com.example.arisanku.data.Group
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGoToCreate: () -> Unit,
    onOpenGroup: (Long) -> Unit
) {
    val ctx = LocalContext.current
    val db = remember { AppDatabase.getDatabase(ctx) }
    val prefs = remember { AppPreferences(ctx) }
    val scope = rememberCoroutineScope()
    
    var groups by remember { mutableStateOf(listOf<Group>()) }
    var isAdmin by remember { mutableStateOf(false) }
    var loadingAd by remember { mutableStateOf(false) }

    // Load data & cek status admin
    LaunchedEffect(Unit) {
        RewardManager.loadAd(ctx as android.app.Activity)
        scope.launch(Dispatchers.IO) {
            prefs.isAdmin.collectLatest { status -> isAdmin = status }
        }
        scope.launch(Dispatchers.IO) {
            db.groupDao().getAllGroups().collectLatest { list -> groups = list }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏠 ArisanKu") },
                actions = {
                    if (isAdmin) {
                        TextButton(onClick = {
                            scope.launch(Dispatchers.IO) { prefs.setAdmin(false) }
                        }) {
                            Text("Logout Admin")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 👑 TOMBOL JADI ADMIN (HANYA MUNCUL KALAU BELUM JADI ADMIN)
            if (!isAdmin) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "👑 Aktifkan Fitur Admin",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tonton iklan singkat untuk membuka semua fitur",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Button(
                            onClick = {
                                loadingAd = true
                                RewardManager.showAd(
                                    activity = ctx as android.app.Activity,
                                    onReward = {
                                        scope.launch(Dispatchers.IO) {
                                            prefs.setAdmin(true)
                                        }
                                    },
                                    
