package com.example.sistemkeuangankelas.model

import java.math.BigDecimal

// --- Model yang sudah ada ---
data class SaldoResponse(
    val totalKasMasuk: BigDecimal,
    val totalKasKeluar: BigDecimal,
    val saldoKas: BigDecimal
)

data class StatusPembayaranResponse(
    val bulan: String,
    val tahun: Int,
    val nominalWajib: BigDecimal,
    val totalMahasiswa: Int,
    val sudahLunas: Int,
    val belumLunas: Int,
    val totalTerkumpul: BigDecimal,
    val totalTarget: BigDecimal,
    val detailMahasiswa: List<TunggakanResponse>
)

data class TunggakanResponse(
    val mahasiswaId: Long?,
    val namaLengkap: String?,
    val nim: String?,
    val jumlahTunggakan: BigDecimal?,
    val status: String?
)

// --- TAMBAHAN BARU UNTUK FITUR KELOLA KAS ---

data class KasBulanan(
    val id: Long,
    val bulan: String,
    val tahun: Int,
    val nominalWajib: Double,
    val keterangan: String?
)

data class KasBulananRequest(
    val bulan: String,
    val tahun: Int,
    val nominalWajib: Double,
    val keterangan: String?
)