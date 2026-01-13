package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.sistemkeuangankelas.model.AjukanPenarikanRequest
import com.example.sistemkeuangankelas.model.PenarikanKasItem
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.formatRupiah
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarikDanaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- State Data ---
    var saldoKas by remember { mutableDoubleStateOf(0.0) }
    var listPenarikan by remember { mutableStateOf<List<PenarikanKasItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // --- State UI ---
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Proses, 1 = Riwayat
    val tabs = listOf("Sedang Proses", "Riwayat Selesai")

    // --- State Dialog & Form ---
    var showDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var editId by remember { mutableStateOf<Long?>(null) }

    var namaKegiatan by remember { mutableStateOf("") }
    var tujuan by remember { mutableStateOf("") }
    var nominalStr by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // --- FUNGSI LOAD DATA ---
    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                val api = RetrofitClient.getClient(context)

                // 1. Ambil Saldo (Pastikan ambil key "saldoKas")
                val saldoRes = api.getSaldoKas()
                if (saldoRes.isSuccessful) {
                    val bodyMap = saldoRes.body()
                    if (bodyMap != null) {
                        saldoKas = bodyMap["saldoKas"] as? Double ?: 0.0
                    }
                }

                // 2. Ambil List Penarikan
                val riwayatRes = api.getPenarikanSaya()
                if (riwayatRes.isSuccessful) {
                    listPenarikan = riwayatRes.body() ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal memuat data: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    // --- FUNGSI FORM ---
    fun openDialog(item: PenarikanKasItem? = null) {
        if (item != null) {
            isEditMode = true
            editId = item.id
            namaKegiatan = item.namaKegiatan
            tujuan = item.tujuan
            nominalStr = item.nominal.toLong().toString()
        } else {
            isEditMode = false
            editId = null
            namaKegiatan = ""
            tujuan = ""
            nominalStr = ""
        }
        showDialog = true
    }

    fun submitData() {
        if (namaKegiatan.isBlank() || tujuan.isBlank() || nominalStr.isBlank()) {
            Toast.makeText(context, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show()
            return
        }

        val nominalInput = nominalStr.toDoubleOrNull() ?: 0.0

        if (nominalInput > saldoKas && !isEditMode) {
            Toast.makeText(context, "Nominal melebihi saldo kas saat ini!", Toast.LENGTH_LONG).show()
            return
        }

        scope.launch {
            isSubmitting = true
            try {
                val api = RetrofitClient.getClient(context)
                val request = AjukanPenarikanRequest(namaKegiatan, tujuan, nominalInput)

                val response = if (isEditMode && editId != null) {
                    api.editPenarikan(editId!!, request)
                } else {
                    api.ajukanPenarikan(request)
                }

                if (response.isSuccessful) {
                    Toast.makeText(context, if(isEditMode) "Berhasil diupdate" else "Berhasil diajukan", Toast.LENGTH_SHORT).show()
                    showDialog = false
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isSubmitting = false
            }
        }
    }

    val filteredList = if (selectedTab == 0) {
        listPenarikan.filter { it.status == "PENDING" }
    } else {
        listPenarikan.filter { it.status != "PENDING" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Penarikan Dana", fontWeight = FontWeight.Bold) },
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openDialog(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, "Ajukan") },
                text = { Text("Ajukan Baru") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {
            // 1. BANNER SALDO (TEMA ORANGE SOLID)
            SaldoKasBanner(saldoKas)

            // 2. TABS
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            // 3. LIST CONTENT
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                if (filteredList.isEmpty()) {
                    EmptyStateView(
                        message = if(selectedTab==0) "Tidak ada pengajuan yang sedang diproses" else "Belum ada riwayat penarikan selesai"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp, top = 16.dp, start = 16.dp, end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredList) { item ->
                            PenarikanItemCardNew(item = item, onEditClick = { openDialog(item) })
                        }
                    }
                }
            }
        }

        if (showDialog) {
            PenarikanFormDialog(
                title = if (isEditMode) "Edit Pengajuan" else "Ajukan Penarikan",
                nama = namaKegiatan, onNamaChange = { namaKegiatan = it },
                tujuan = tujuan, onTujuanChange = { tujuan = it },
                nominal = nominalStr, onNominalChange = { nominalStr = it },
                isSubmitting = isSubmitting,
                onDismiss = { showDialog = false },
                onSubmit = { submitData() },
                maxSaldo = saldoKas,
                isEdit = isEditMode
            )
        }
    }
}

// --- SUB-KOMPONEN ---

@Composable
fun SaldoKasBanner(saldo: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        // PERUBAHAN: Warna Solid Primary (Orange)
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Saldo Kas Tersedia",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatRupiah(saldo),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pastikan pengajuan tidak melebihi saldo",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(64.dp)
            )
        }
    }
}

@Composable
fun PenarikanItemCardNew(item: PenarikanKasItem, onEditClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.namaKegiatan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = item.status)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Keperluan:", fontSize = 12.sp, color = Color.Gray)
            Text(text = item.tujuan, fontSize = 14.sp, color = Color.DarkGray, maxLines = 2)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRupiah(item.nominal),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.weight(1f))

                if (item.status == "PENDING") {
                    FilledTonalIconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (item.status == "DITOLAK" && !item.alasanPenolakan.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                ContainerAlasan(item.alasanPenolakan)
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor, label) = when (status) {
        "PENDING" -> Triple(Color(0xFFFFF3E0), Color(0xFFEF6C00), "Menunggu")
        "DISETUJUI" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Disetujui")
        "DITOLAK" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Ditolak")
        else -> Triple(Color.LightGray, Color.Black, status)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ContainerAlasan(alasan: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Default.Info, null, tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Alasan: $alasan",
            fontSize = 12.sp,
            color = Color(0xFFC62828)
        )
    }
}

@Composable
fun EmptyStateView(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(message, color = Color.Gray)
    }
}

@Composable
fun PenarikanFormDialog(
    title: String,
    nama: String, onNamaChange: (String) -> Unit,
    tujuan: String, onTujuanChange: (String) -> Unit,
    nominal: String, onNominalChange: (String) -> Unit,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    maxSaldo: Double,
    isEdit: Boolean
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = nama,
                    onValueChange = onNamaChange,
                    label = { Text("Nama Kegiatan") },
                    placeholder = { Text("Contoh: Pembelian Spidol") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = tujuan,
                    onValueChange = onTujuanChange,
                    label = { Text("Tujuan Penggunaan") },
                    placeholder = { Text("Jelaskan detail kebutuhan...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nominal,
                    onValueChange = { if (it.all { char -> char.isDigit() }) onNominalChange(it) },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    leadingIcon = { Text("Rp", fontWeight = FontWeight.Bold) },
                    supportingText = {
                        if (!isEdit && (nominal.toDoubleOrNull() ?: 0.0) > maxSaldo) {
                            Text("Melebihi saldo tersedia", color = Color.Red)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSubmit,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                        } else {
                            Text("Simpan")
                        }
                    }
                }
            }
        }
    }
}