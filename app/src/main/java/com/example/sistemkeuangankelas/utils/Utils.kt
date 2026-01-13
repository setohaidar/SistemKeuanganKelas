package com.example.sistemkeuangankelas.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

// Helper untuk format Rupiah
fun formatRupiah(number: Double?): String {
    if (number == null) return "Rp 0"
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(number).replace("Rp", "Rp ")
}

// Helper Format Tanggal & Waktu (Untuk Riwayat)
fun formatTanggalWaktu(dateString: String?): String {
    if (dateString.isNullOrEmpty() || dateString == "0000-00-00") return "-"

    try {
        // Deteksi format input dari server
        val inputFormat = if (dateString.contains("T")) {
            // Format ISO: 2025-03-10T14:30:00
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        } else if (dateString.length > 10) {
            // Format datetime biasa: 2025-03-10 14:30:00
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        } else {
            // Format tanggal saja: 2025-03-10
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        }

        val date = inputFormat.parse(dateString) ?: return dateString

        // Format Output: "12 Januari 2025, 14:30"
        val outputPattern = if (dateString.length > 10) "dd MMMM yyyy, HH:mm" else "dd MMMM yyyy"
        val outputFormat = SimpleDateFormat(outputPattern, Locale("id", "ID"))

        return outputFormat.format(date)

    } catch (e: Exception) {
        e.printStackTrace()
        return dateString // Jika gagal parsing, kembalikan teks asli
    }
}