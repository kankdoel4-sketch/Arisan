package com.example.arisanku.ui

import android.content.Intent
import android.net.Uri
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
import com.example.arisanku.RewardManager
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Member
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: Long,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activity = ctx as android.app.Activity
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()

    var gName by remember { mutableStateOf("") }
    var gAmount by remember { mutableStateOf(0) }
    var gMonthly by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf(listOf<Member>()) }
    var winners by remember { mutableStateOf(listOf<Member>()) }
    var addDialog by remember { mutableStateOf(false) }
    var winDialog by remember { mutableStateOf(false) }
    var winName by remember { mutableStateOf("") }
    var winWa by remember { mutableStateOf("") }
    var loadingUndi by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        RewardManager.loadAd(activity)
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
        scope.launch(Dispatchers.IO) {
            db.memberDao().getWinnersHistory(groupId).collectLatest { list ->
                winners = list
            }
        }
    }

    val semuaSudahLunas = members.isNotEmpty() && members.all { it.isPaid }

    fun jalankanUndian() {
        loadingUndi = true
        RewardManager.showAd(
            activity = activity,
            onReward = {
                scope.launch(Dispatchers.IO) {
                    val anggotaLunas = members.filter { it.isPaid }
                    if (anggotaLunas.isNotEmpty()) {
                        db.memberDao().resetAllWinners(groupId)
                        val pemenang = anggotaLunas[Random.nextInt(anggotaLunas.size)]
                        db.memberDao().setAsWinner(pemenang.id)
                        winName = pemenang.name
                        winWa = pemenang.whatsapp
                        winDialog = true
                    }
                    loadingUndi = false
                }
            },
            onDismiss = { loadingUndi = false }
        )
    }

    fun kirimWaPemenang() {
        val nomor = winWa
            .replace(Regex("[^0-9]"), "")
            .replaceFirst("^0".toRegex(), "+62")
        val pesan = """🎉 *SELAMAT $winName!*

Anda terpilih sebagai **PEMENANG ARISAN**
Grup: *$gName*
💰 Nominal: *Rp $gAmount*
⏰ Periode: ${if (gMonthly) "Bulanan" else "Mingguan"}

Silakan hubungi admin untuk pencairan dana. Terima kasih!"""
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$nomor?text=${Uri.encode(pesan)}")
                setPackage("com.whatsapp")
            }
            ctx.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$nomor?text=${Uri.encode(pesan)}")
            }
            ctx.startActivity(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (gName.isBlank()) "Detail Grup" else gName) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Kembali") }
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
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "💰 Rp $gAmount", style = MaterialTheme.typography.titleMedium)
                    Text("⏰ ${if (gMonthly) "Bulanan" else "Mingguan"}")
                    Text("✅ Lunas: ${members.count { it.isPaid }} / ${members.size}")
                    Text("🏆 Riwayat: ${winners.size} kali undian")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { addDialog = true },
                    modifier = Modifier.weight(1f)
                ) { Text("➕ Tambah Anggota") }

                Button(
                    onClick = { jalankanUndian() },
                    enabled = semuaSudahLunas && !loadingUndi,
                    modifier = Modifier.weight(1f)
                ) {
                    if (loadingUndi) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("🎲 Undi Pemenang")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("👥 Daftar Anggota") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("🏆 Riwayat Pemenang") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedTab == 0) {
                if (members.isEmpty()) {
                    Text(
                        text = "Belum ada anggota. Tekan tombol ➕ Tambah Anggota di atas.",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(members) { m ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (m.isWinner)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = m.isPaid,
                                        onCheckedChange = { cek ->
                                            scope.launch(Dispatchers.IO) {
                                                db.memberDao().updateMember(m.copy(isPaid = cek))
                                            }
                                        }
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(m.name, style = MaterialTheme.typography.titleSmall)
                                            if (m.isWinner) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("🏆")
                                            }
                                            if (m.winCount > 1) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("x${m.winCount}", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        Text(m.whatsapp, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(if (m.isPaid) "✅ Lunas" else "⏳ Belum")
                                }
                            }
                        }
                    }
                }
            } else {
                if (winners.isEmpty()) {
                    Text(
                        text = "Belum ada riwayat pemenang. Lakukan undian pertama!",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(winners.sortedByDescending { it.winCount }) { w ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🏆", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(w.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${w.whatsapp} • Menang ${w.winCount} kali", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (addDialog) {
        AddMemberDialog(
            dismiss = { addDialog = false },
            confirm = { nama, wa ->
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

    if (winDialog) {
        AlertDialog(
            onDismissRequest = { winDialog = false },
            title = { Text("🎉 Pemenang Terpilih!") },
            text = {
                Column {
                    Text("$winName")
                    Text("Nomor WA: $winWa")
                }
            },
            confirmButton = {
                Button(onClick = { kirimWaPemenang() }) {
                    Text("💬 Kirim WA")
                }
            },
            dismissButton = {
                TextButton(onClick = { winDialog = false }) {
                    Text("Tutup")
                }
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Anggota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it },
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
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = dismiss) { Text("Batal") }
        }
    )
}
