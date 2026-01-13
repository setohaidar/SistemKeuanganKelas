package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.PembayaranApprovalItem
import com.example.sistemkeuangankelas.model.PenarikanKasItem
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.formatRupiah
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApprovalScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- State Tab (0 = Iuran, 1 = Penarikan) ---
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Iuran Masuk", "Penarikan Dana")

    // --- State Data ---
    var listIuranPending by remember { mutableStateOf<List<PembayaranApprovalItem>>(emptyList()) }
    var listPenarikanPending by remember { mutableStateOf<List<PenarikanKasItem>>(emptyList()) }

    var saldoKas by remember { mutableDoubleStateOf(0.0) }
    var isLoading by remember { mutableStateOf(true) }
    var processingId by remember { mutableStateOf<Long?>(null) }

    // --- State untuk Dialog Penolakan ---
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    var itemToRejectId by remember { mutableStateOf<Long?>(null) }
    var rejectType by remember { mutableStateOf("") } // "IURAN" atau "PENARIKAN"

    // --- Fungsi Load Data ---
    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                val api = RetrofitClient.getClient(context)

                // 1. Ambil Saldo (PERBAIKAN UTAMA DI SINI)
                val saldoResponse = api.getSaldoKas()
                if (saldoResponse.isSuccessful) {
                    // Masalah sebelumnya: values.firstOrNull() mengambil data acak (bisa totalKeluar atau totalMasuk)
                    // Solusi: Ambil spesifik key "saldoKas"
                    val data = saldoResponse.body()
                    saldoKas = data?.get("saldoKas") ?: 0.0
                }

                // 2. Ambil List sesuai Tab
                if (selectedTab == 0) {
                    val response = api.getPembayaranPending()
                    if (response.isSuccessful) {
                        listIuranPending = response.body() ?: emptyList()
                    }
                } else {
                    val response = api.getAllPenarikan()
                    if (response.isSuccessful) {
                        listPenarikanPending = response.body()?.filter { it.status == "PENDING" } ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // --- Fungsi Proses Approval (Setuju) ---
    fun approveItem(id: Long, type: String) {
        scope.launch {
            processingId = id
            try {
                val api = RetrofitClient.getClient(context)
                val response = if (type == "IURAN") api.setujuiPembayaran(id) else api.setujuiPenarikan(id)

                if (response.isSuccessful) {
                    Toast.makeText(context, "Berhasil disetujui", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                processingId = null
            }
        }
    }

    // --- Fungsi Proses Reject (Tolak dengan Alasan) ---
    fun rejectItemWithReason() {
        if (itemToRejectId == null) return

        val finalReason = if (rejectReason.isBlank()) "Ditolak oleh Bendahara" else rejectReason

        scope.launch {
            processingId = itemToRejectId
            try {
                val api = RetrofitClient.getClient(context)
                val response = if (rejectType == "IURAN") {
                    api.tolakPembayaran(itemToRejectId!!, finalReason)
                } else {
                    api.tolakPenarikan(itemToRejectId!!, finalReason)
                }

                if (response.isSuccessful) {
                    Toast.makeText(context, "Berhasil ditolak", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                processingId = null
                showRejectDialog = false
                rejectReason = ""
                itemToRejectId = null
            }
        }
    }

    // Reload data saat tab berubah
    LaunchedEffect(selectedTab) { loadData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Approval Bendahara") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column {
                // --- TAB ROW ---
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                // --- CONTENT AREA ---
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        if (selectedTab == 0) {
                            // === LIST IURAN ===
                            if (listIuranPending.isEmpty()) {
                                EmptyState("Tidak ada pembayaran iuran pending.")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(listIuranPending) { item ->
                                        ApprovalIuranCard(
                                            item = item,
                                            isProcessing = processingId == item.id,
                                            onApprove = { approveItem(item.id, "IURAN") },
                                            onReject = {
                                                // Buka Dialog
                                                itemToRejectId = item.id
                                                rejectType = "IURAN"
                                                rejectReason = ""
                                                showRejectDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            // === LIST PENARIKAN ===
                            if (listPenarikanPending.isEmpty()) {
                                EmptyState("Tidak ada pengajuan penarikan pending.")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(listPenarikanPending) { item ->
                                        ApprovalPenarikanCard(
                                            item = item,
                                            saldoKas = saldoKas,
                                            isProcessing = processingId == item.id,
                                            onApprove = { approveItem(item.id, "PENARIKAN") },
                                            onReject = {
                                                // Buka Dialog
                                                itemToRejectId = item.id
                                                rejectType = "PENARIKAN"
                                                rejectReason = ""
                                                showRejectDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- DIALOG INPUT ALASAN PENOLAKAN ---
            if (showRejectDialog) {
                AlertDialog(
                    onDismissRequest = { showRejectDialog = false },
                    title = { Text("Tolak Pengajuan") },
                    text = {
                        Column {
                            Text("Masukkan alasan penolakan:")
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = rejectReason,
                                onValueChange = { rejectReason = it },
                                placeholder = { Text("Contoh: Bukti transfer buram") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { rejectItemWithReason() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                        ) {
                            Text("Tolak")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRejectDialog = false }) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}

// --- KOMPONEN UI ---

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = Color.Gray)
    }
}

@Composable
fun ApprovalIuranCard(
    item: PembayaranApprovalItem,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(item.mahasiswa?.namaLengkap ?: "-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(item.mahasiswa?.nim ?: "-", fontSize = 12.sp, color = Color.Gray)
                }
                Badge("IURAN", Color(0xFFE3F2FD), Color(0xFF1565C0))
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))

            Text("Tagihan: ${item.kasBulanan?.bulan} ${item.kasBulanan?.tahun}")
            Text(formatRupiah(item.nominal), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)

            Spacer(modifier = Modifier.height(16.dp))

            ActionButtons(
                isProcessing = isProcessing,
                canApprove = true,
                onApprove = onApprove,
                onReject = onReject
            )
        }
    }
}

@Composable
fun ApprovalPenarikanCard(
    item: PenarikanKasItem,
    saldoKas: Double,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    // Validasi saldo lokal untuk visualisasi user
    val isSaldoCukup = saldoKas >= item.nominal

    Card(elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.namaKegiatan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Oleh: ${item.mahasiswa?.namaLengkap ?: "-"}", fontSize = 12.sp, color = Color.Gray)
                }
                Badge("TARIK", Color(0xFFFFEBEE), Color(0xFFC62828))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.tujuan, fontSize = 14.sp, color = Color.DarkGray, maxLines = 3)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatRupiah(item.nominal), fontWeight = FontWeight.Bold, color = Color(0xFFC62828), fontSize = 18.sp)

                // Indikator jika saldo kurang di UI
                if (!isSaldoCukup) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("(Saldo Kurang)", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ActionButtons(
                isProcessing = isProcessing,
                // Tombol dinyalakan jika saldo cukup (berdasarkan data yang sudah diperbaiki)
                canApprove = isSaldoCukup,
                onApprove = onApprove,
                onReject = onReject
            )
        }
    }
}

@Composable
fun ActionButtons(
    isProcessing: Boolean,
    canApprove: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    if (isProcessing) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tolak")
            }

            Button(
                onClick = onApprove,
                enabled = canApprove, // Diatur oleh isSaldoCukup
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF43A047),
                    disabledContainerColor = Color.Gray
                ),
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Terima")
            }
        }
    }
}

@Composable
fun Badge(text: String, bgColor: Color, textColor: Color) {
    Surface(color = bgColor, shape = MaterialTheme.shapes.small) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}