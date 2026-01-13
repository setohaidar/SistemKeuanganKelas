package com.example.sistemkeuangankelas.model // Sesuaikan dengan package Anda

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val token: String,
    val type: String = "Bearer",
    val id: Long,
    val username: String,
    val email: String,
    val role: String,
    val namaLengkap: String
)