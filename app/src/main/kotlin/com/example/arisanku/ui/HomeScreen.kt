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
import com.example.arisanku.data.AppDatabase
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
    val scope = rememberCoroutineScope()
    var groups by remember { mutableStateOf(listOf<Group>()) }

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            db.groupDao().getAllGroups().collectLatest { list ->
                groups = list
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("🏠 ArisanKu") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGoToCreate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("➕ Buat Grup Baru")
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (groups.isEmpty()) {
                Text("Belum ada grup")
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
                                    text = "Rp ${group.amount} / ${if (group.isMonthly) "Bulan" else "Minggu"}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
