package com.example.sistemkeuangankelas.network

import com.example.sistemkeuangankelas.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import retrofit2.http.Path

interface ApiService {

    // =================================================================
    // OTENTIKASI (AUTH)
    // =================================================================

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/registrasi")
    suspend fun registrasi(@Body request: RegistrasiRequest): Response<ResponseMessage>

    @POST("api/auth/lupa-password")
    suspend fun lupaPassword(@Body request: LupaPasswordRequest): Response<ResponseMessage>


    // =================================================================
    // DASHBOARD & HOME
    // =================================================================

    // Ambil Total Saldo saat ini
    @GET("api/penarikan-kas/saldo")
    suspend fun getSaldoKas(): Response<Map<String, Double>>

    // (Endpoint getStatusPembayaran TELAH DIHAPUS agar lebih ringan)


    // =================================================================
    // FITUR BENDAHARA: KELOLA KAS BULANAN
    // =================================================================

    @POST("api/kas-bulanan/set-nominal")
    suspend fun aturNominalKas(@Body request: KasBulananRequest): Response<ResponseMessage>

    @GET("api/kas-bulanan/semua")
    suspend fun getAllKasBulanan(): Response<List<KasBulanan>>

    @PUT("api/kas-bulanan/update-nominal/{id}")
    suspend fun updateNominalKas(
        @Path("id") id: Long,
        @Body request: KasBulananRequest
    ): Response<ResponseMessage>


    // =================================================================
    // FITUR MAHASISWA: BAYAR KAS
    // =================================================================

    @POST("api/pembayaran-kas/ajukan")
    suspend fun ajukanPembayaran(@Body request: AjukanPembayaranRequest): Response<ResponseMessage>

    // --- TAMBAHAN PENTING ---
    // Endpoint ini menampilkan riwayat user sendiri (termasuk DITOLAK & PENDING)
    @GET("api/pembayaran-kas/saya")
    suspend fun getPembayaranSaya(): Response<List<PembayaranKasItem>>


    // =================================================================
    // FITUR BENDAHARA: APPROVAL PEMBAYARAN
    // =================================================================

    // PENTING: Menggunakan PembayaranApprovalItem agar tidak konflik nama class
    @GET("api/pembayaran-kas/pending")
    suspend fun getPembayaranPending(): Response<List<PembayaranApprovalItem>>

    @PUT("api/pembayaran-kas/setujui/{id}")
    suspend fun setujuiPembayaran(@Path("id") id: Long): Response<ResponseMessage>

    // UPDATE: Menambahkan parameter alasan penolakan
    @PUT("api/pembayaran-kas/tolak/{id}")
    suspend fun tolakPembayaran(
        @Path("id") id: Long,
        @Query("alasan") alasan: String
    ): Response<ResponseMessage>


    // =================================================================
    // FITUR RIWAYAT (TRANSPARANSI)
    // =================================================================

    @GET("api/pembayaran-kas/semua")
    suspend fun getRiwayatSemua(): Response<List<PembayaranKasItem>>


    // =================================================================
    // FITUR PENARIKAN KAS (PENGELUARAN)
    // =================================================================

    @POST("api/penarikan-kas/ajukan")
    suspend fun ajukanPenarikan(@Body request: AjukanPenarikanRequest): Response<ResponseMessage>

    @GET("api/penarikan-kas/saya")
    suspend fun getPenarikanSaya(): Response<List<PenarikanKasItem>>

    @GET("api/penarikan-kas/semua")
    suspend fun getAllPenarikan(): Response<List<PenarikanKasItem>>

    @PUT("api/penarikan-kas/setujui/{id}")
    suspend fun setujuiPenarikan(@Path("id") id: Long): Response<ResponseMessage>

    @PUT("api/penarikan-kas/edit/{id}")
    suspend fun editPenarikan(
        @Path("id") id: Long,
        @Body request: AjukanPenarikanRequest
    ): Response<ResponseMessage>

    // UPDATE: Menambahkan parameter alasan penolakan
    @PUT("api/penarikan-kas/tolak/{id}")
    suspend fun tolakPenarikan(
        @Path("id") id: Long,
        @Query("alasan") alasan: String
    ): Response<ResponseMessage>


    // =================================================================
    // FITUR PROFIL PENGGUNA
    // =================================================================

    @GET("api/mahasiswa/profil")
    suspend fun getProfil(): Response<ProfilResponse>

    @PUT("api/mahasiswa/profil")
    suspend fun editProfil(@Body request: EditProfilRequest): Response<ResponseMessage>

    @PUT("api/mahasiswa/ganti-password")
    suspend fun gantiPassword(@Body request: GantiPasswordRequest): Response<ResponseMessage>


    // =================================================================
    // FITUR ADMIN
    // =================================================================

    @GET("api/admin/mahasiswa")
    suspend fun getAllMahasiswaAdmin(): Response<List<MahasiswaAdminItem>>

    @POST("api/admin/assign-bendahara/{id}")
    suspend fun assignBendahara(@Path("id") id: Long): Response<ResponseMessage>

    @POST("api/admin/remove-bendahara/{id}")
    suspend fun removeBendahara(@Path("id") id: Long): Response<ResponseMessage>
}