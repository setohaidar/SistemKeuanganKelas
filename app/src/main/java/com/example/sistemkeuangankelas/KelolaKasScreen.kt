package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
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
import com.example.sistemkeuangankelas.model.KasBulanan
import com.example.sistemkeuangankelas.model.KasBulananRequest
import com.example.sistemkeuangankelas.network.RetrofitClient
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.verticalScroll
import com.example.sistemkeuangankelas.utils.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaKasScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- STATE UTAMA ---
    var listKas by remember { mutableStateOf<List<KasBulanan>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // --- STATE FORM (BOTTOM SHEET) ---
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // Data Form
    var isEditMode by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<Long?>(null) }

    val listBulan = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    var inputBulan by remember { mutableStateOf(listBulan[0]) }
    var inputTahun by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR).toString()) }
    var inputNominal by remember { mutableStateOf("") }
    var inputKeterangan by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // --- FUNGSI LOAD DATA ---
    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                val api = RetrofitClient.getClient(context)
                val response = api.getAllKasBulanan()
                if (response.isSuccessful) {
                    listKas = response.body()
                        ?.sortedWith(compareByDescending<KasBulanan> { it.tahun }.thenByDescending { listBulan.indexOf(it.bulan) })
                        ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // --- FUNGSI RESET FORM ---
    fun resetForm() {
        isEditMode = false
        selectedId = null
        inputBulan = listBulan[Calendar.getInstance().get(Calendar.MONTH)]
        inputTahun = Calendar.getInstance().get(Calendar.YEAR).toString()
        inputNominal = ""
        inputKeterangan = ""
    }

    // --- FUNGSI BUKA FORM EDIT ---
    fun openEditForm(item: KasBulanan) {
        isEditMode = true
        selectedId = item.id
        inputBulan = item.bulan
        inputTahun = item.tahun.toString()
        inputNominal = String.format("%.0f", item.nominalWajib)
        inputKeterangan = item.keterangan ?: ""
        showBottomSheet = true
    }

    // Load data saat pertama kali dibuka
    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kas Kelas") },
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
            FloatingActionButton(
                onClick = {
                    resetForm() // Reset jadi mode tambah
                    showBottomSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (listKas.isEmpty()) {
                Text(
                    "Belum ada pengaturan kas.\nTekan + untuk menambah.",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Gray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listKas) { item ->
                        KasItemCard(item = item, onEditClick = { openEditForm(item) })
                    }
                }
            }
        }
    }

    // --- MODAL BOTTOM SHEET (FORMULIR) ---
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Text(
                    text = if (isEditMode) "Edit Kas Bulanan" else "Buat Kas Baru",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                // PILIH BULAN
                Box(modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }) {
                    OutlinedTextField(
                        value = inputBulan,
                        onValueChange = {},
                        label = { Text("Bulan") },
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
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        listBulan.forEach { bulan ->
                            DropdownMenuItem(
                                text = { Text(bulan) },
                                onClick = {
                                    inputBulan = bulan
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // INPUT TAHUN
                OutlinedTextField(
                    value = inputTahun,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) inputTahun = it },
                    label = { Text("Tahun") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // INPUT NOMINAL
                OutlinedTextField(
                    value = inputNominal,
                    onValueChange = { if (it.all { c -> c.isDigit() }) inputNominal = it },
                    label = { Text("Nominal Wajib (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    prefix = { Text("Rp ") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // INPUT KETERANGAN
                OutlinedTextField(
                    value = inputKeterangan,
                    onValueChange = { inputKeterangan = it },
                    label = { Text("Keterangan (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (inputTahun.isBlank() || inputNominal.isBlank()) {
                            Toast.makeText(context, "Lengkapi data!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isSaving = true
                        scope.launch {
                            try {
                                val api = RetrofitClient.getClient(context)
                                val request = KasBulananRequest(
                                    bulan = inputBulan,
                                    tahun = inputTahun.toInt(),
                                    nominalWajib = inputNominal.toDouble(),
                                    keterangan = if (inputKeterangan.isBlank()) null else inputKeterangan
                                )

                                val response = if (isEditMode && selectedId != null) {
                                    api.updateNominalKas(selectedId!!, request) // PUT
                                } else {
                                    api.aturNominalKas(request) // POST
                                }

                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                    showBottomSheet = false
                                    loadData() // Refresh list
                                } else {
                                    val errorMsg = response.errorBody()?.string() ?: "Gagal menyimpan"
                                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    Text(if (isSaving) "Menyimpan..." else "SIMPAN")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun KasItemCard(item: KasBulanan, onEditClick: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.bulan} ${item.tahun}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Wajib: ${formatRupiah(item.nominalWajib)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                if (!item.keterangan.isNullOrEmpty()) {
                    Text(text = item.keterangan, fontSize = 12.sp, color = Color.Gray)
                }
            }
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray)
            }
        }
    }
}