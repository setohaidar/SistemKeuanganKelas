package com.example.sistemkeuangankelas.model

// PembayaranApprovalItem (Untuk fitur approval bendahara).
data class PembayaranApprovalItem(
    val id: Long,
    val nominal: Double,
    val tanggalBayar: String?,
    val status: String?,
    val mahasiswa: MahasiswaRingkas?,
    val kasBulanan: KasBulananRingkas?
)

data class MahasiswaRingkas(
    val id: Long,
    val namaLengkap: String,
    val nim: String
)

data class KasBulananRingkas(
    val id: Long,
    val bulan: String,
    val tahun: Int
)