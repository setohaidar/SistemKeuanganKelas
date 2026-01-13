package com.example.sistemkeuangankelas.network

import android.content.Context
import com.example.sistemkeuangankelas.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// 1. Buat Interceptor Khusus untuk menyisipkan Token
class AuthInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val sessionManager = SessionManager(context)
        val token = sessionManager.getToken()

        val requestBuilder = chain.request().newBuilder()

        // Jika ada token, tambahkan ke Header Authorization
        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}

// 2. Update Object RetrofitClient
object RetrofitClient {
    // GANTI IP INI SESUAI KONEKSI ANDA:
    // - Jika pakai Emulator Android Studio: "http://10.0.2.2:8080/"
    // - Jika pakai HP Fisik: "http://192.168.x.x:8080/" (Cek IP Laptop via ipconfig)
    // 192.168.18.58
    // 172.22.218.21
    private const val BASE_URL = "http://10.189.218.21:8080/"

    private var retrofit: Retrofit? = null

    // Fungsi untuk inisialisasi Retrofit dengan Context (agar bisa baca Session)
    fun getClient(context: Context): ApiService {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            // Pasang AuthInterceptor di sini
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(AuthInterceptor(context)) // <--- PENTING!
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }

    // Fallback getter (opsional, untuk backward compatibility kode lama yg tidak pakai context)
    // Sebaiknya hindari pakai yang ini untuk request yang butuh login
    val apiService: ApiService
        get() {
            if (retrofit == null) {
                throw IllegalStateException("Retrofit belum diinisialisasi! Panggil getClient(context) dulu.")
            }
            return retrofit!!.create(ApiService::class.java)
        }
}