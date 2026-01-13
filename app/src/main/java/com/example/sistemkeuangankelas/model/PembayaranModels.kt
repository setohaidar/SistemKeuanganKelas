package com.example.sistemkeuangankelas.model

import com.google.gson.annotations.SerializedName

// Model untuk Mengirim Request Bayar
data class AjukanPembayaranRequest(
    val bulan: String,
    val tahun: Int,
    val nominal: Double
)

// Model Utama Riwayat Pembayaran
data class PembayaranKasItem(
    val id: Long,

    @SerializedName("nominalBayar", alternate = ["nominal", "jumlahBayar"])
    val nominal: Double,

    val status: String, // "PENDING", "DISETUJUI", "DITOLAK"
    val tanggalBayar: String?,
    val buktiPembayaran: String?,

    // Field Penting untuk Alasan Penolakan
    @SerializedName("alasanPenolakan")
    val alasanPenolakan: String?,

    // Objek Nested
    val kasBulanan: KasBulananDetail?,
    val mahasiswa: MahasiswaDetail?
)

data class KasBulananDetail(
    val id: Long,
    val bulan: String,
    val tahun: Int,
    val nominalWajib: Double
)

data class MahasiswaDetail(
    val id: Long,
    val namaLengkap: String?,
    val nim: String?,
    val email: String?
)