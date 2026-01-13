package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.PembayaranKasItem
import com.example.sistemkeuangankelas.model.PenarikanKasItem
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.formatRupiah
import com.example.sistemkeuangankelas.utils.formatTanggalWaktu
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

// Wrapper Class
sealed class TransaksiItem {
    data class Masuk(val data: PembayaranKasItem) : TransaksiItem()
    data class Keluar(val data: PenarikanKasItem) : TransaksiItem()

    // Helper untuk sorting
    val tanggal: String get() = when(this) {
        is Masuk -> data.tanggalBayar ?: "0000-00-00"
        is Keluar -> data.tanggalPengajuan ?: "0000-00-00"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // State Data
    var listTransaksi by remember { mutableStateOf<List<TransaksiItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // State Ringkasan
    var totalMasuk by remember { mutableStateOf(0.0) }
    var totalKeluar by remember { mutableStateOf(0.0) }
    var saldoAkhir by remember { mutableStateOf(0.0) }

    // Load Data
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val api = RetrofitClient.getClient(context)

                val defMasuk = async { api.getRiwayatSemua() }
                val defKeluar = async { api.getAllPenarikan() }

                val resMasuk = defMasuk.await()
                val resKeluar = defKeluar.await()

                val tempList = mutableListOf<TransaksiItem>()

                // 1. Proses Data Uang Masuk
                if (resMasuk.isSuccessful) {
                    val dataMasuk = resMasuk.body() ?: emptyList()
                    // Filter hanya yang DISETUJUI agar saldo akurat (Opsional, tergantung kebijakan)
                    // Jika ingin semua history tampil, hapus filter ini. Tapi untuk saldo biasanya yang 'Lunas'
                    val dataValid = dataMasuk.filter { it.status == "DISETUJUI" }

                    totalMasuk = dataValid.sumOf { it.nominal }
                    tempList.addAll(dataValid.map { TransaksiItem.Masuk(it) })
                }

                // 2. Proses Data Uang Keluar (Hanya yang DISETUJUI)
                if (resKeluar.isSuccessful) {
                    val dataKeluar = resKeluar.body() ?: emptyList()
                    val dataValid = dataKeluar.filter { it.status == "DISETUJUI" }

                    totalKeluar = dataValid.sumOf { it.nominal }
                    tempList.addAll(dataValid.map { TransaksiItem.Keluar(it) })
                }

                // 3. Hitung Saldo
                saldoAkhir = totalMasuk - totalKeluar

                // 4. SORTING: Terbaru ke Terlama
                listTransaksi = tempList.sortedByDescending { it.tanggal }

            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mutasi Rekening Kelas") },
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
        Column(modifier = Modifier.padding(padding)) {

            // --- RINGKASAN TOTAL ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ringkasan Keuangan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        InfoItem(label = "Masuk", value = totalMasuk, color = Color(0xFF2E7D32))
                        InfoItem(label = "Keluar", value = totalKeluar, color = Color(0xFFC62828))
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Saldo Akhir", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = formatRupiah(saldoAkhir),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // --- LIST DATA ---
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (listTransaksi.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada transaksi.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listTransaksi) { item ->
                            TransaksiCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: Double, color: Color) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(
            text = formatRupiah(value),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun TransaksiCard(item: TransaksiItem) {
    val isMasuk = item is TransaksiItem.Masuk

    val nominalColor = if (isMasuk) Color(0xFF2E7D32) else Color(0xFFC62828)
    val icon = if (isMasuk) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
    val containerIconColor = if (isMasuk) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Panah
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(containerIconColor, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = nominalColor)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Detail
            Column(modifier = Modifier.weight(1f)) {

                // BARIS 1: JUDUL TRANSAKSI (Bold)
                Text(
                    text = when(item) {
                        // Tampilkan Bulan & Tahun tagihan agar jelas
                        is TransaksiItem.Masuk -> "Iuran ${item.data.kasBulanan?.bulan} ${item.data.kasBulanan?.tahun}"
                        is TransaksiItem.Keluar -> item.data.namaKegiatan
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1
                )

                // BARIS 2: NAMA PELAKU (Oleh: ...)
                Text(
                    text = when(item) {
                        is TransaksiItem.Masuk -> "Oleh: ${item.data.mahasiswa?.namaLengkap ?: "Mahasiswa"}"
                        is TransaksiItem.Keluar -> "Oleh: ${item.data.mahasiswa?.namaLengkap ?: "Bendahara"}"
                    },
                    fontSize = 12.sp,
                    color = Color.Black,
                    maxLines = 1
                )

                // BARIS 3: TANGGAL & JAM
                Text(
                    text = formatTanggalWaktu(item.tanggal),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Nominal
            Text(
                text = (if (isMasuk) "+" else "-") + " " + formatRupiah(
                    when(item) {
                        is TransaksiItem.Masuk -> item.data.nominal
                        is TransaksiItem.Keluar -> item.data.nominal
                    }
                ),
                fontWeight = FontWeight.Bold,
                color = nominalColor,
                fontSize = 14.sp
            )
        }
    }
}