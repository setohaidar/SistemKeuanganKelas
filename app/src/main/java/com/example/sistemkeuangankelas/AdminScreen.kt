package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.MahasiswaAdminItem
import com.example.sistemkeuangankelas.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- State Data ---
    var listMahasiswa by remember { mutableStateOf<List<MahasiswaAdminItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isProcessingId by remember { mutableStateOf<Long?>(null) } // Untuk loading tombol per item

    // --- Fungsi Load Data ---
    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                val api = RetrofitClient.getClient(context)
                val response = api.getAllMahasiswaAdmin()

                if (response.isSuccessful) {
                    // --- LOGIKA SORTING NIM DI SINI ---
                    // Mengubah NIM ke Long agar urutan angka benar (bukan urutan string)
                    listMahasiswa = (response.body() ?: emptyList())
                        .sortedBy { it.nim.toLongOrNull() ?: Long.MAX_VALUE }
                } else {
                    Toast.makeText(context, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // --- Fungsi Assign Bendahara ---
    fun setBendahara(id: Long) {
        scope.launch {
            isProcessingId = id
            try {
                val api = RetrofitClient.getClient(context)
                val response = api.assignBendahara(id)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Berhasil dijadikan Bendahara", Toast.LENGTH_SHORT).show()
                    loadData() // Refresh list
                } else {
                    Toast.makeText(context, "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isProcessingId = null
            }
        }
    }

    // --- Fungsi Remove Bendahara ---
    fun copotBendahara(id: Long) {
        scope.launch {
            isProcessingId = id
            try {
                val api = RetrofitClient.getClient(context)
                val response = api.removeBendahara(id)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Berhasil dicopot dari Bendahara", Toast.LENGTH_SHORT).show()
                    loadData() // Refresh list
                } else {
                    Toast.makeText(context, "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isProcessingId = null
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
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
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listMahasiswa) { mhs ->
                        MahasiswaCard(
                            mahasiswa = mhs,
                            isProcessing = isProcessingId == mhs.id,
                            onPromote = { setBendahara(mhs.id) },
                            onDemote = { copotBendahara(mhs.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MahasiswaCard(
    mahasiswa: MahasiswaAdminItem,
    isProcessing: Boolean,
    onPromote: () -> Unit,
    onDemote: () -> Unit
) {
    val isBendahara = mahasiswa.role == "BENDAHARA"

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kolom Info Mahasiswa
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mahasiswa.namaLengkap,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = mahasiswa.nim,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Badge Role
                Surface(
                    color = if (isBendahara) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isBendahara) "BENDAHARA" else "MAHASISWA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBendahara) Color(0xFF2E7D32) else Color.Gray,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Tombol Aksi
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Button(
                    onClick = if (isBendahara) onDemote else onPromote,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBendahara) Color(0xFFC62828) else Color(0xFFE65100)
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (isBendahara) "Copot" else "Jadikan Bendahara",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}