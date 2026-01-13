package com.example.sistemkeuangankelas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sistemkeuangankelas.model.LoginRequest
import com.example.sistemkeuangankelas.network.RetrofitClient
import com.example.sistemkeuangankelas.utils.SessionManager
import com.example.sistemkeuangankelas.ui.theme.SistemKeuanganKelasTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SistemKeuanganKelasTheme {
                MainApp()
            }
        }
    }
}

// --- DEFINE NAVIGATION STATE (SEMUA FITUR) ---
enum class ScreenState {
    LOGIN, REGISTER, HOME, LUPA_PASSWORD,
    KELOLA_KAS, BAYAR_KAS, APPROVAL, TARIK_DANA, RIWAYAT, PROFIL,
    ADMIN_DASHBOARD
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    // Cek sesi login saat aplikasi dibuka
    var currentScreen by remember {
        mutableStateOf(if (sessionManager.isLoggedIn()) ScreenState.HOME else ScreenState.LOGIN)
    }

    // Variabel pesan sukses (misal: setelah register/reset password)
    var loginSuccessMessage by remember { mutableStateOf<String?>(null) }

    when (currentScreen) {
        ScreenState.HOME -> {
            HomeScreen(
                namaUser = sessionManager.getNamaLengkap() ?: "User",
                role = sessionManager.getRole() ?: "-",
                onLogout = {
                    sessionManager.logout()
                    currentScreen = ScreenState.LOGIN
                    loginSuccessMessage = null
                },
                onNavigateToAturKas = { currentScreen = ScreenState.KELOLA_KAS },
                onNavigateToBayarKas = { currentScreen = ScreenState.BAYAR_KAS },
                onNavigateToApproval = { currentScreen = ScreenState.APPROVAL },
                onNavigateToTarikDana = { currentScreen = ScreenState.TARIK_DANA },
                onNavigateToRiwayat = { currentScreen = ScreenState.RIWAYAT },
                onNavigateToProfil = { currentScreen = ScreenState.PROFIL },
                onNavigateToAdmin = { currentScreen = ScreenState.ADMIN_DASHBOARD }
            )
        }
        ScreenState.LOGIN -> {
            LoginScreen(
                successMessage = loginSuccessMessage,
                onLoginSuccess = {
                    currentScreen = ScreenState.HOME
                    loginSuccessMessage = null
                },
                onNavigateToRegister = {
                    currentScreen = ScreenState.REGISTER
                    loginSuccessMessage = null
                },
                onNavigateToForgotPass = {
                    currentScreen = ScreenState.LUPA_PASSWORD
                    loginSuccessMessage = null
                }
            )
        }
        ScreenState.REGISTER -> {
            RegisterScreen(
                onRegisterSuccess = {
                    loginSuccessMessage = "Registrasi Berhasil! Silakan Login."
                    currentScreen = ScreenState.LOGIN
                },
                onBackToLogin = {
                    currentScreen = ScreenState.LOGIN
                    loginSuccessMessage = null
                }
            )
        }
        ScreenState.LUPA_PASSWORD -> {
            LupaPasswordScreen(
                onSuccess = {
                    loginSuccessMessage = "Password berhasil direset! Silakan login dengan password baru."
                    currentScreen = ScreenState.LOGIN
                },
                onBack = {
                    currentScreen = ScreenState.LOGIN
                    loginSuccessMessage = null
                }
            )
        }
        // --- SCREEN FITUR ---
        ScreenState.KELOLA_KAS -> {
            KelolaKasScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.BAYAR_KAS -> {
            BayarKasScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.APPROVAL -> {
            ApprovalScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.TARIK_DANA -> {
            TarikDanaScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.RIWAYAT -> {
            RiwayatScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.PROFIL -> {
            ProfileScreen(onBack = { currentScreen = ScreenState.HOME })
        }
        ScreenState.ADMIN_DASHBOARD -> {
            AdminScreen(onBack = { currentScreen = ScreenState.HOME })
        }
    }
}

@Composable
fun LoginScreen(
    successMessage: String? = null,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPass: () -> Unit
) {
    var usernameOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sistem Keuangan Kelas 3SI2",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Black
        )

        if (successMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = successMessage,
                    color = Color(0xFF2E7D32),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = usernameOrEmail,
            onValueChange = { usernameOrEmail = it },
            label = { Text("Username / Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null)
                }
            }
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onNavigateToForgotPass) {
                Text("Lupa Password?", fontSize = 12.sp, color = Color.DarkGray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (usernameOrEmail.isBlank() || password.isBlank()) return@Button
                errorMessage = null
                isLoading = true
                scope.launch {
                    try {
                        val apiService = RetrofitClient.getClient(context)
                        val response = apiService.login(LoginRequest(usernameOrEmail, password))

                        if (response.isSuccessful) {
                            val body = response.body()
                            if (body != null) {
                                // PERBAIKAN DI SINI: MENAMBAHKAN body.id
                                sessionManager.saveSession(
                                    body.token,
                                    body.username,
                                    body.role,
                                    body.namaLengkap,
                                    body.id
                                )
                                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess()
                            }
                        } else {
                            errorMessage = "Login Gagal: Cek Username/Password"
                        }
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp)) else Text("MASUK")
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("Belum punya akun? Daftar sekarang", color = Color.DarkGray)
        }
    }
}