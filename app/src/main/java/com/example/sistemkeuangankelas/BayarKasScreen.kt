package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.AjukanPembayaranRequest
import com.example.sistemkeuangankelas.model.KasBulanan
import com.example.sistemkeuangankelas.model.PembayaranKasItem
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.SessionManager
import com.example.sistemkeuangankelas.utils.formatRupiah
import com.example.sistemkeuangankelas.utils.formatTanggalWaktu
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BayarKasScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // SessionManager tidak digunakan untuk filter nama lagi karena endpoint getPembayaranSaya sudah otomatis filter dari token
    // val sessionManager = SessionManager(context)

    // --- State Data ---
    var listKasAvailable by remember { mutableStateOf<List<KasBulanan>>(emptyList()) }
    var riwayatSaya by remember { mutableStateOf<List<PembayaranKasItem>>(emptyList()) } // Data Riwayat
    var isLoadingData by remember { mutableStateOf(true) }

    // --- State Form ---
    var selectedKas by remember { mutableStateOf<KasBulanan?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    // --- State Pesan Visual ---
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // --- State Tahun untuk Grid Status ---
    val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()

    // Fungsi Load Data (Diperbarui untuk mengambil Riwayat juga)
    fun loadData() {
        scope.launch {
            isLoadingData = true
            try {
                val api = RetrofitClient.getClient(context)

                // 1. Ambil Data Tagihan (KasBulanan)
                val responseKas = api.getAllKasBulanan()

                // 2. Ambil Riwayat Saya (Termasuk yang Ditolak)
                // Pastikan ApiService Anda punya endpoint getPembayaranSaya()
                val responseRiwayat = api.getPembayaranSaya()

                if (responseKas.isSuccessful) {
                    listKasAvailable = responseKas.body()
                        ?.sortedWith(compareByDescending<KasBulanan> { it.tahun }.thenByDescending { it.bulan })
                        ?: emptyList()
                } else {
                    Toast.makeText(context, "Gagal memuat daftar tagihan", Toast.LENGTH_SHORT).show()
                }

                if (responseRiwayat.isSuccessful) {
                    riwayatSaya = (responseRiwayat.body() ?: emptyList())
                        .sortedByDescending { it.id } // Urutkan dari yang terbaru
                }

            } catch (e: Exception) {
                Toast.makeText(context, "Error memuat data: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoadingData = false
            }
        }
    }

    // Load data saat layar dibuka
    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bayar Iuran Kas") },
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
            if (isLoadingData) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ==========================================================
                    // 1. GRID STATUS PEMBAYARAN (FITUR TAMBAHAN)
                    // ==========================================================
                    StatusKasGrid(
                        riwayatPembayaran = riwayatSaya,
                        tahunDipilih = currentYear
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(thickness = 1.dp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(24.dp))

                    // ==========================================================
                    // 2. FORM PEMBAYARAN (FITUR ASLI ANDA)
                    // ==========================================================
                    Icon(
                        imageVector = Icons.Default.Payment,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp), // Sedikit diperkecil agar muat
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Form Pengajuan Pembayaran",
                        style = MaterialTheme.typography.titleMedium, // Ukuran font disesuaikan
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pilih bulan tagihan yang tersedia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (listKasAvailable.isEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Text(
                                "Belum ada tagihan kas yang dibuka oleh Bendahara.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    } else {
                        // --- PILIH TAGIHAN ---
                        Text("Pilih Bulan Tagihan", modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), fontWeight = FontWeight.Bold)

                        Box(modifier = Modifier.fillMaxWidth().clickable { expanded = true }) {
                            OutlinedTextField(
                                value = if (selectedKas != null) "${selectedKas!!.bulan} ${selectedKas!!.tahun}" else "Pilih Bulan",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color.Black,
                                    disabledBorderColor = Color.Gray,
                                    disabledLabelColor = Color.Black,
                                    disabledTrailingIconColor = Color.Black
                                )
                            )
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                listKasAvailable.forEach { kas ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text("${kas.bulan} ${kas.tahun}", fontWeight = FontWeight.Bold)
                                                Text(formatRupiah(kas.nominalWajib), fontSize = 12.sp, color = Color.Gray)
                                            }
                                        },
                                        onClick = {
                                            selectedKas = kas
                                            expanded = false
                                            errorMessage = null
                                            successMessage = null
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- INFO DETAIL ---
                        if (selectedKas != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Detail Pembayaran", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Bulan:")
                                        Text("${selectedKas!!.bulan} ${selectedKas!!.tahun}")
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Nominal Wajib:")
                                        Text(formatRupiah(selectedKas!!.nominalWajib), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- PESAN ERROR / SUKSES ---
                        if (errorMessage != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.onErrorContainer)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(errorMessage!!, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (successMessage != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, "Sukses", tint = Color(0xFF2E7D32))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(successMessage!!, color = Color(0xFF2E7D32), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // --- TOMBOL SUBMIT ---
                        Button(
                            onClick = {
                                if (selectedKas == null) {
                                    errorMessage = "Silakan pilih bulan tagihan terlebih dahulu!"
                                    return@Button
                                }
                                isSubmitting = true
                                errorMessage = null
                                successMessage = null

                                scope.launch {
                                    try {
                                        val api = RetrofitClient.getClient(context)
                                        val request = AjukanPembayaranRequest(
                                            bulan = selectedKas!!.bulan,
                                            tahun = selectedKas!!.tahun,
                                            nominal = selectedKas!!.nominalWajib
                                        )

                                        val response = api.ajukanPembayaran(request)

                                        if (response.isSuccessful) {
                                            successMessage = "Pembayaran berhasil diajukan! Cek riwayat di bawah."
                                            selectedKas = null // Reset form
                                            loadData() // Refresh grid & history
                                        } else {
                                            val errorBody = response.errorBody()?.string()
                                            errorMessage = try {
                                                JSONObject(errorBody ?: "").getString("message")
                                            } catch (e: Exception) {
                                                errorBody ?: "Gagal mengajukan pembayaran"
                                            }
                                        }
                                    } catch (e: Exception) {
                                        errorMessage = "Gagal terhubung ke server: ${e.message}"
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            enabled = !isSubmitting && selectedKas != null,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("BAYAR SEKARANG")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(thickness = 1.dp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(24.dp))

                    // ==========================================================
                    // 3. DAFTAR RIWAYAT PENGAJUAN (FITUR TAMBAHAN)
                    // ==========================================================
                    Text(
                        text = "Riwayat Pengajuan Anda",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (riwayatSaya.isEmpty()) {
                        Text("Belum ada riwayat pengajuan.", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        // Loop manual karena di dalam Scrollable Column
                        riwayatSaya.forEach { item ->
                            RiwayatItemCard(item)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================================
// KOMPONEN: KARTU RIWAYAT (DENGAN ALASAN PENOLAKAN)
// ==========================================================
@Composable
fun RiwayatItemCard(item: PembayaranKasItem) {
    val statusColor = when (item.status) {
        "DISETUJUI" -> Color(0xFF4CAF50) // Hijau
        "PENDING" -> Color(0xFFFFC107)   // Kuning
        "DITOLAK" -> Color(0xFFE53935)   // Merah
        else -> Color.Gray
    }

    val statusText = when (item.status) {
        "DISETUJUI" -> "DITERIMA"
        "PENDING" -> "DIPROSES"
        else -> item.status
    }

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Baris Atas: Bulan & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.kasBulanan?.bulan} ${item.kasBulanan?.tahun}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                // Badge Status
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nominal
            Text(
                text = formatRupiah(item.nominal),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            // Tanggal
            Text(
                text = "Diajukan: ${formatTanggalWaktu(item.tanggalBayar)}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            // --- BAGIAN KHUSUS JIKA DITOLAK ---
            if (item.status == "DITOLAK") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Alasan Penolakan:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                        Text(
                            text = item.alasanPenolakan ?: "Tidak ada alasan spesifik.",
                            fontSize = 12.sp,
                            color = Color(0xFFC62828)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================================
// KOMPONEN: GRID STATUS (KALENDER)
// ==========================================================
@Composable
fun StatusKasGrid(
    riwayatPembayaran: List<PembayaranKasItem>,
    tahunDipilih: String
) {
    val bulanList = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Status Pembayaran $tahunDipilih",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(180.dp)
        ) {
            items(bulanList) { bulan ->
                // LOGIKA WARNA: Hijau hanya jika status == DISETUJUI
                val itemBayar = riwayatPembayaran.find {
                    it.kasBulanan?.bulan.equals(bulan, ignoreCase = true) &&
                            it.kasBulanan?.tahun.toString() == tahunDipilih &&
                            it.status == "DISETUJUI"
                }

                val isLunas = itemBayar != null
                val statusColor = if (isLunas) Color(0xFF4CAF50) else Color(0xFFFFEBEE)
                val textColor = if (isLunas) Color.White else Color(0xFFD32F2F)

                Box(
                    modifier = Modifier
                        .background(statusColor, shape = RoundedCornerShape(8.dp))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bulan.take(3),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(Color(0xFF4CAF50), "Lunas")
            LegendItem(Color(0xFFFFEBEE), "Belum/Proses/Ditolak")
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
    }
}