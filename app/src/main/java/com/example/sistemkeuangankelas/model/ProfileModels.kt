package com.example.sistemkeuangankelas.model

// Model untuk menampung data dari GET /api/mahasiswa/profil
data class ProfilResponse(
    val username: String,
    val namaLengkap: String,
    val email: String,
    val nim: String,
    val role: String
)

// Pastikan Request ini sudah ada (seperti sebelumnya)
data class EditProfilRequest(
    val namaLengkap: String,
    val email: String
)

data class GantiPasswordRequest(
    val passwordLama: String,
    val passwordBaru: String
)