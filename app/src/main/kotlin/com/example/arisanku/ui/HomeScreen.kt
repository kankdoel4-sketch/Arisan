package com.example.arisanku.ui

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
            db.groupDao().getAllGroups().collectLatest { groups = it }
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("🏠 ArisanKu") }) }) { p ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(p)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = onGoToCreate, Modifier.fillMaxWidth()) {
                Text("➕ Buat Grup Baru")
            }
            Spacer(Modifier.height(24.dp))
            if (groups.isEmpty()) Text("Belum ada grup")
            else LazyColumn {
                items(groups) { g ->
                    Card(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = { onOpenGroup(g.id) }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(g.name, style = MaterialTheme.typography.titleMedium)
                            Text("Rp ${g.amount} / ${if (g.isMonthly) "Bulan" else "Minggu"}")
                        }
                    }
                }
            }
        }
    }
}
