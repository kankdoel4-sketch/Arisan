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
    val activity = ctx as android.app.Activity
    val db = remember { AppDatabase.getDatabase(ctx) }
    val prefs = remember { AppPreferences(ctx) }
    val scope = rememberCoroutineScope()

    var groups by remember { mutableStateOf(listOf<Group>()) }
    var isAdmin by remember { mutableStateOf(false) }
    var loadingAd by remember { mutableStateOf(false) }

    // Load data saat layar dibuka
    LaunchedEffect(Unit) {
        RewardManager.loadAd(activity)
        scope.launch(Dispatchers.IO) {
            prefs.isAdmin.collectLatest { status ->
                isAdmin = status
            }
        }
        scope.launch(Dispatchers.IO) {
            db.groupDao().getAllGroups().collectLatest { list ->
                groups = list
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏠 ArisanKu") },
                actions = {
                    if (isAdmin) {
                        TextButton(onClick = {
                            scope.launch(Dispatchers.IO) {
                                prefs.setAdmin(false)
                            }
                        }) {
                            Text("Logout")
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

            // 👑 FITUR 3: JADI ADMIN DENGAN NONTON IKLAN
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
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tonton iklan singkat untuk membuka semua fitur",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                loadingAd = true
                                RewardManager.showAd(
                                    activity = activity,
                                    onReward = {
                                        scope.launch(Dispatchers.IO) {
                                            prefs.setAdmin(true)
                                        }
                                    },
                                    onDismiss = {
                                        loadingAd = false
                                    }
                                )
                            },
                            enabled = !loadingAd,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (loadingAd) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Memuat Iklan...")
                            } else {
                                Text("🎬 Tonton Iklan Jadi Admin")
                            }
                        }
                    }
                }
            }

            // TOMBOL BUAT GRUP (HANYA UNTUK ADMIN)
            if (isAdmin) {
                Button(
                    onClick = onGoToCreate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("➕ Buat Grup Baru")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // DAFTAR GRUP
            if (groups.isEmpty()) {
                Text("Belum ada grup arisan")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(groups) { group ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenGroup(group.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = group.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Rp ${group.amount} / ${if (group.isMonthly) "Bulanan" else "Mingguan"}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
