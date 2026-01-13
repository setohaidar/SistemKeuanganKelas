package com.example.sistemkeuangankelas.model

import java.math.BigDecimal

// Model untuk mengirim data pengajuan (POST)
data class AjukanPenarikanRequest(
    val namaKegiatan: String,
    val tujuan: String,
    val nominal: Double
)

// Model untuk menerima data riwayat (GET)
data class PenarikanKasItem(
    val id: Long,
    val namaKegiatan: String,
    val tujuan: String,
    val nominal: Double,
    val status: String, // PENDING, DISETUJUI, DITOLAK
    val alasanPenolakan: String?,
    val tanggalPengajuan: String?,
    val mahasiswa: MahasiswaRingkas?
)