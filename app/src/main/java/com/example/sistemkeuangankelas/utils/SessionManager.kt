package com.example.sistemkeuangankelas.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_NAMA_LENGKAP = "nama_lengkap"
        const val KEY_ROLE = "role"
        const val KEY_USER_ID = "user_id" // Tambahan konstanta ID
    }

    /**
     * Fungsi simpan data login (Update: Menambahkan parameter id)
     * Pastikan LoginActivity Anda nanti memanggil fungsi ini dengan parameter id juga.
     */
    fun saveSession(token: String, username: String, role: String, namaLengkap: String, id: Long) {
        val editor = prefs.edit()
        editor.putString(KEY_TOKEN, token)
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_ROLE, role)
        editor.putString(KEY_NAMA_LENGKAP, namaLengkap)
        editor.putLong(KEY_USER_ID, id) // Simpan ID
        editor.apply()
    }

    // Ambil Token
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    // Ambil Username
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    // Ambil Role
    fun getRole(): String? {
        return prefs.getString(KEY_ROLE, null)
    }

    // Ambil Nama Lengkap
    fun getNamaLengkap(): String? {
        return prefs.getString(KEY_NAMA_LENGKAP, null)
    }

    // Ambil User ID (Tambahan)
    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1)
    }

    // Cek status login
    fun isLoggedIn(): Boolean {
        return getToken() != null
    }

    // Logout
    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}