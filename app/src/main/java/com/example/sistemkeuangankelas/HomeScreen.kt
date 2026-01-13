package com.example.sistemkeuangankelas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    namaUser: String,
    role: String,
    onLogout: () -> Unit,
    // Callback Navigasi
    onNavigateToAturKas: () -> Unit,
    onNavigateToBayarKas: () -> Unit,
    onNavigateToApproval: () -> Unit,
    onNavigateToTarikDana: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    onNavigateToProfil: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current

    // --- State Data ---
    var saldo by remember { mutableDoubleStateOf(0.0) }
    var isLoading by remember { mutableStateOf(true) }

    // --- Load Data ---
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val api = RetrofitClient.getClient(context)
            val responseSaldo = api.getSaldoKas()
            if (responseSaldo.isSuccessful) {
                val body = responseSaldo.body()
                saldo = body?.get("saldoKas") as? Double ?: 0.0
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal memuat data: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Halo, $namaUser", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = when(role) {
                                "BENDAHARA" -> "Bendahara Kelas"
                                "ADMIN" -> "Administrator"
                                else -> "Mahasiswa"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)) // Background abu sangat muda agar card terlihat pop-up
                .padding(16.dp)
        ) {

            // --- KARTU 1: TOTAL SALDO ---
            SaldoKasCard(saldo = saldo)

            Spacer(modifier = Modifier.height(24.dp))

            // --- MENU UTAMA ---
            Text(
                "Menu Utama",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Generate Menu List
            val menus = remember(role) {
                val list = mutableListOf<MenuItem>()

                if (role == "ADMIN") {
                    list.add(MenuItem("Admin Panel", Icons.Default.AdminPanelSettings, Color(0xFF455A64)))
                } else {
                    list.add(MenuItem("Bayar Kas", Icons.Default.Payment, Color(0xFF43A047)))
                    list.add(MenuItem("Riwayat", Icons.Default.History, Color(0xFFFB8C00)))
                    list.add(MenuItem("Tarik Dana", Icons.Default.MonetizationOn, Color(0xFFE53935)))
                    list.add(MenuItem("Profil", Icons.Default.Person, Color(0xFF1E88E5)))

                    if (role == "BENDAHARA") {
                        list.add(MenuItem("Kelola Kas", Icons.Default.Settings, Color(0xFF546E7A)))
                        list.add(MenuItem("Approval", Icons.Default.FactCheck, Color(0xFF00897B)))
                    }
                }
                list
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2), // Tetap 2 kolom agar rapi
                horizontalArrangement = Arrangement.spacedBy(16.dp), // Jarak horizontal antar item
                verticalArrangement = Arrangement.spacedBy(16.dp),   // Jarak vertikal antar item
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(menus) { menu ->
                    MenuCard(
                        menu = menu,
                        onClick = {
                            when (menu.title) {
                                "Admin Panel" -> onNavigateToAdmin()
                                "Bayar Kas" -> onNavigateToBayarKas()
                                "Riwayat" -> onNavigateToRiwayat()
                                "Tarik Dana" -> onNavigateToTarikDana()
                                "Profil" -> onNavigateToProfil()
                                "Kelola Kas" -> onNavigateToAturKas()
                                "Approval" -> onNavigateToApproval()
                            }
                        }
                    )
                }
            }
        }
    }
}

// --- SUB-COMPONENTS YANG DIPERBAIKI ---

@Composable
fun SaldoKasCard(saldo: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp), // Sudut lebih bulat
        elevation = CardDefaults.cardElevation(6.dp), // Bayangan lebih tegas
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Total Saldo Kas",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(saldo),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            // Icon Background Transparan
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.15f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(80.dp)
                    .offset(x = 10.dp, y = 10.dp) // Sedikit geser agar artistik
            )
        }
    }
}

data class MenuItem(val title: String, val icon: ImageVector, val color: Color)

@Composable
fun MenuCard(menu: MenuItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f) // MEMAKSA RASIO 1:1 (KOTAK PERSEGI)
            .shadow(4.dp, RoundedCornerShape(16.dp)) // Shadow manual agar lebih terlihat
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Lingkaran Background Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(menu.color.copy(alpha = 0.1f)), // Warna transparan sesuai tema icon
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = null,
                    tint = menu.color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = menu.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF424242),
                maxLines = 1
            )
        }
    }
}