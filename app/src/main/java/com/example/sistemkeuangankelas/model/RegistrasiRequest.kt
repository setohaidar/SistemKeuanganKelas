package com.example.sistemkeuangankelas.model

data class RegistrasiRequest(
    val namaLengkap: String,
    val email: String,
    val nim: String,
    val username: String,
    val password: String
)