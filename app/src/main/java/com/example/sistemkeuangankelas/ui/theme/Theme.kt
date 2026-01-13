package com.example.sistemkeuangankelas.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Orange80,
    secondary = DeepOrange80,
    tertiary = LightOrange80,

    // Warna background dan surface untuk mode gelap
    background = Color(0xFF1B1B1B),
    surface = Color(0xFF2C2C2C),

    // Warna teks untuk mode gelap - pastikan terlihat jelas
    onPrimary = Color(0xFF000000),        // Teks hitam di atas primary
    onSecondary = Color(0xFF000000),      // Teks hitam di atas secondary
    onTertiary = Color(0xFF000000),       // Teks hitam di atas tertiary
    onBackground = Color(0xFFE8E8E8),     // Teks terang di atas background gelap
    onSurface = Color(0xFFE8E8E8),        // Teks terang di atas surface gelap
)

private val LightColorScheme = lightColorScheme(
    primary = Orange40,             // Orange utama #E65100
    secondary = DeepOrange40,       // Orange gelap #D84315
    tertiary = DarkOrange40,        // Orange lebih gelap #BF360C

    // Warna background dan surface untuk mode terang
    background = Color(0xFFFFFFFF),     // Background putih murni
    surface = Color(0xFFFFFFFF),        // Surface putih murni

    // Warna teks untuk mode terang - SEMUA HITAM untuk keterbacaan
    onPrimary = Color.White,              // Teks putih di atas primary orange
    onSecondary = Color.White,            // Teks putih di atas secondary orange
    onTertiary = Color.White,             // Teks putih di atas tertiary orange
    onBackground = Color(0xFF000000),     // Teks HITAM di atas background putih
    onSurface = Color(0xFF000000),        // Teks HITAM di atas surface putih
    onSurfaceVariant = Color(0xFF424242), // Teks abu gelap untuk variasi

    // Warna tambahan untuk elemen UI
    primaryContainer = Color(0xFFFFCCBC), // Container orange muda
    onPrimaryContainer = Color(0xFF000000), // Teks hitam di container

    outline = Color(0xFF757575),          // Border abu-abu untuk TextField

    error = Color(0xFFD32F2F),            // Merah untuk error
    onError = Color.White                 // Teks putih di error
)

@Composable
fun SistemKeuanganKelasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // PENTING: Set ke FALSE agar warna tetap ORANGE #E65100 (tidak ikut wallpaper HP)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Status bar mengikuti warna utama ORANGE (#E65100)
            window.statusBarColor = colorScheme.primary.toArgb()
            // Set false agar icon status bar putih (karena background orange gelap)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}