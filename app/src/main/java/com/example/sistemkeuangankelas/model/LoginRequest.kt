package com.example.sistemkeuangankelas.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("usernameOrEmail")
    val usernameOrEmail: String,

    val password: String
)