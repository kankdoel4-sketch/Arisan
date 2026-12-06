package com.example.arisanku.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Group
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    onBack: () -> Unit,
    onCreated: (Long) -> Unit
) {
    val ctx = LocalContext.current
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()
    
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var monthly by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Grup Baru") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Kembali")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { newValue: String -> name = newValue },
                label = { Text("Nama Grup") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { newValue: String ->
                    amount = newValue.filter { char: Char -> char.isDigit() }
                },
                label = { Text("Nominal Arisan (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = !monthly,
                    onClick = { monthly = false }
                )
                Text("Mingguan")
                
                Spacer(modifier = Modifier.width(24.dp))
                
                RadioButton(
                    selected = monthly,
                    onClick = { monthly = true }
                )
                Text("Bulanan")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val nominal: Int = amount.toIntOrNull() ?: 0
                    if (name.isNotBlank() && nominal > 0) {
                        scope.launch(Dispatchers.IO) {
                            val groupId: Long = db.groupDao().insertGroup(
                                Group(
                                    name = name,
                                    amount = nominal,
                                    isMonthly = monthly
                                )
                            )
                            onCreated(groupId)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = name.isNotBlank() && amount.isNotEmpty()
            ) {
                Text("✅ Buat Grup Sekarang")
            }
        }
    }
}
