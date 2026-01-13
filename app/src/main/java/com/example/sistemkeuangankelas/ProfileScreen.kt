package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.EditProfilRequest
import com.example.sistemkeuangankelas.model.GantiPasswordRequest
import com.example.sistemkeuangankelas.model.ProfilResponse
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.SessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }

    // State Data Profil
    var profilData by remember { mutableStateOf<ProfilResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // State untuk Dialog
    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    // Ambil data profil saat layar dibuka
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val api = RetrofitClient.getClient(context)
                val response = api.getProfil()
                if (response.isSuccessful) {
                    profilData = response.body()
                } else {
                    Toast.makeText(context, "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                }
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
                title = { Text("Profil Saya", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // --- BAGIAN 1: FOTO & NAMA (HEADER) ---
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp).clip(CircleShape),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = profilData?.namaLengkap ?: "User",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = profilData?.nim ?: "-",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- BAGIAN 2: DETAIL DATA (READ ONLY) ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            InfoRow(icon = Icons.Default.Email, label = "Email", value = profilData?.email ?: "-")
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            InfoRow(icon = Icons.Default.VerifiedUser, label = "Username", value = profilData?.username ?: "-")
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            InfoRow(icon = Icons.Default.Badge, label = "Role", value = profilData?.role ?: "-")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- BAGIAN 3: TOMBOL AKSI ---
                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Data Diri")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showPasswordDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ganti Password")
                    }
                }
            }
        }
    }

    // --- DIALOG 1: EDIT PROFIL ---
    if (showEditDialog && profilData != null) {
        EditProfilDialog(
            currentName = profilData!!.namaLengkap,
            currentEmail = profilData!!.email,
            onDismiss = { showEditDialog = false },
            onSuccess = { newName, newEmail ->
                // Update tampilan lokal setelah sukses edit
                profilData = profilData?.copy(namaLengkap = newName, email = newEmail)

                // PERBAIKAN DI SINI: MENAMBAHKAN sessionManager.getUserId()
                sessionManager.saveSession(
                    sessionManager.getToken() ?: "",
                    profilData!!.username,
                    profilData!!.role,
                    newName,
                    sessionManager.getUserId() // Gunakan ID yang sudah tersimpan
                )
                showEditDialog = false
            }
        )
    }

    // --- DIALOG 2: GANTI PASSWORD ---
    if (showPasswordDialog) {
        GantiPasswordDialog(
            onDismiss = { showPasswordDialog = false }
        )
    }
}

// --- KOMPONEN PENDUKUNG ---

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun EditProfilDialog(
    currentName: String,
    currentEmail: String,
    onDismiss: () -> Unit,
    onSuccess: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nama by remember { mutableStateOf(currentName) }
    var email by remember { mutableStateOf(currentEmail) }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profil") },
        text = {
            Column {
                OutlinedTextField(
                    value = nama, onValueChange = { nama = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        try {
                            val api = RetrofitClient.getClient(context)
                            val response = api.editProfil(EditProfilRequest(nama, email))
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Profil Berhasil Diupdate", Toast.LENGTH_SHORT).show()
                                onSuccess(nama, email)
                            } else {
                                Toast.makeText(context, "Gagal update: Email mungkin sudah dipakai", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun GantiPasswordDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ganti Password") },
        text = {
            Column {
                OutlinedTextField(
                    value = oldPass, onValueChange = { oldPass = it },
                    label = { Text("Password Lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPass, onValueChange = { newPass = it },
                    label = { Text("Password Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (oldPass.isEmpty() || newPass.isEmpty()) return@Button
                    isLoading = true
                    scope.launch {
                        try {
                            val api = RetrofitClient.getClient(context)
                            val response = api.gantiPassword(GantiPasswordRequest(oldPass, newPass))
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Password Berhasil Diganti", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            } else {
                                Toast.makeText(context, "Password Lama Salah", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Proses..." else "Ganti Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}