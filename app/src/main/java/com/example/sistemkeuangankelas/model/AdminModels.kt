package com.example.sistemkeuangankelas.model

// Model untuk data yang diterima dari API /api/admin/mahasiswa
data class MahasiswaAdminItem(
    val id: Long,
    val namaLengkap: String,
    val nim: String,
    val email: String,
    val role: String // "ADMIN", "BENDAHARA", "MAHASISWA"
)