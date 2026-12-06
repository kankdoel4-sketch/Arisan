package com.example.arisanku.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Member
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: Long,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()

    var gName by remember { mutableStateOf("") }
    var gAmount by remember { mutableStateOf(0) }
    var gMonthly by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf(listOf<Member>()) }
    var addDialog by remember { mutableStateOf(false) }

    // Ambil data grup + anggota dari database
    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            val group = db.groupDao().getGroupById(groupId)
            if (group != null) {
                gName = group.name
                gAmount = group.amount
                gMonthly = group.isMonthly
            }
        }
        scope.launch(Dispatchers.IO) {
            db.memberDao().getMembersByGroupId(groupId).collectLatest { list ->
                members = list
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (gName.isBlank()) "Detail Grup" else gName) },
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
                .padding(16.dp)
        ) {
            // KARTU INFO GRUP
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "💰 Nominal: Rp $gAmount",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "⏰ Periode: ${if (gMonthly) "Bulanan" else "Mingguan"}"
                    )
                    Text(
                        text = "✅ Lunas: ${members.count { it.isPaid }} / ${members.size} anggota"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TOMBOL TAMBAH ANGGOTA
            Button(
                onClick = { addDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("➕ Tambah Anggota Baru")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DAFTAR ANGGOTA
            if (members.isEmpty()) {
                Text(
                    text = "Belum ada anggota. Tekan tombol di atas untuk menambah.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(members) { member ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = member.isPaid,
                                    onCheckedChange = { newValue: Boolean ->
                                        scope.launch(Dispatchers.IO) {
                                            db.memberDao().updateMember(
                                                member.copy(isPaid = newValue)
                                            )
                                        }
                                    }
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = member.whatsapp,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = if (member.isPaid) "✅ Lunas" else "⏳ Belum"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH ANGGOTA
    if (addDialog) {
        AddMemberDialog(
            dismiss = { addDialog = false },
            confirm = { nama: String, wa: String ->
                scope.launch(Dispatchers.IO) {
                    db.memberDao().insertMember(
                        Member(
                            groupId = groupId,
                            name = nama.trim(),
                            whatsapp = wa.trim()
                        )
                    )
                }
                addDialog = false
            }
        )
    }
}

@Composable
fun AddMemberDialog(
    dismiss: () -> Unit,
    confirm: (String, String) -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Tambah Anggota Baru") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { v: String -> nama = v },
                    label = { Text("Nama Anggota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { v: String -> wa = v },
                    label = { Text("Nomor WhatsApp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { confirm(nama, wa) },
                enabled = nama.isNotBlank() && wa.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text("Batal")
            }
        }
    )
}
