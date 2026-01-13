# Bug Fix - Status Iuran di Home Screen

## Tanggal: 2 Januari 2026

### Deskripsi Bug
Pada Home Screen, bagian "Iuran Januari 2026" menampilkan "**Belum ada tagihan**" padahal bendahara sudah membuat/set tagihan kas untuk bulan tersebut. Namun, ketika pengguna klik menu "**Bayar Kas**", tagihan tersebut muncul dengan normal.

### Akar Masalah
1. **HomeScreen** menggunakan endpoint `getStatusPembayaran()` untuk mengecek status iuran
2. Endpoint ini mengembalikan error 400 ketika belum ada **pembayaran** yang diajukan untuk bulan tersebut
3. Meskipun **tagihan sudah dibuat** oleh bendahara, jika belum ada yang bayar, endpoint mengembalikan error
4. HomeScreen salah menginterpretasi error 400 sebagai "belum ada tagihan", padahal seharusnya "belum ada yang bayar"

### Solusi
Mengubah logika di **HomeScreen.kt** untuk:
1. **Pertama**: Cek apakah ada tagihan untuk bulan ini dengan memanggil `getAllKasBulanan()`
2. **Kedua**: Jika tagihan ditemukan, baru cek status pembayaran user dengan `getStatusPembayaran()`
3. **Ketiga**: Jika tagihan ada tapi status pembayaran error (belum ada yang bayar), tampilkan "BELUM LUNAS" bukan "Belum ada tagihan"

### File yang Dimodifikasi

#### **HomeScreen.kt**
Lokasi: `app/src/main/java/com/example/sistemkeuangankelas/HomeScreen.kt`

**Perubahan pada LaunchedEffect:**

**Sebelumnya:**
```kotlin
// Langsung cek status pembayaran
val responseStatus = api.getStatusPembayaran(bulanIni, tahunIni)
if (responseStatus.isSuccessful) {
    // ... cek status
} else {
    statusIuran = "Belum ada tagihan" // ❌ SALAH!
}
```

**Sesudahnya:**
```kotlin
// 1. Cek dulu apakah ada tagihan bulan ini
val responseAllKas = api.getAllKasBulanan()
val existingBill = responseAllKas.body()?.find { 
    it.bulan == bulanIni && it.tahun == tahunIni 
}

if (existingBill != null) {
    // 2. Ada tagihan → Cek status pembayaran
    val responseStatus = api.getStatusPembayaran(bulanIni, tahunIni)
    if (responseStatus.isSuccessful) {
        // Cek apakah user sudah bayar
        val myStatus = data?.detailMahasiswa?.find {
            it.namaLengkap.equals(namaUser, ignoreCase = true)
        }
        if (myStatus != null) {
            if (myStatus.jumlahTunggakan?.toInt() == 0 || myStatus.status == "LUNAS") {
                statusIuran = "LUNAS"
                iuranColor = Color(0xFF4CAF50)
            } else {
                statusIuran = "BELUM LUNAS"
                iuranColor = Color(0xFFE91E63)
            }
        } else {
            // User belum bayar (tidak ada di list)
            statusIuran = "BELUM LUNAS" // ✅ BENAR!
            iuranColor = Color(0xFFE91E63)
        }
    } else {
        // Tagihan ada, tapi API error atau belum ada pembayaran
        statusIuran = "BELUM LUNAS" // ✅ BENAR!
        iuranColor = Color(0xFFE91E63)
    }
} else {
    // 3. Tidak ada tagihan untuk bulan ini
    statusIuran = "Belum ada tagihan"
    iuranColor = Color.Gray
}
```

### Hasil
- ✅ Jika bendahara sudah buat tagihan tapi user belum bayar → Tampil "**BELUM LUNAS**" (merah/pink)
- ✅ Jika user sudah bayar dan approved → Tampil "**LUNAS**" (hijau)
- ✅ Jika memang belum ada tagihan sama sekali → Tampil "**Belum ada tagihan**" (abu-abu)

### Testing
**Skenario 1: Bendahara baru buat tagihan, belum ada yang bayar**
- Sebelum: "Belum ada tagihan" ❌
- Sesudah: "BELUM LUNAS" ✅

**Skenario 2: User sudah bayar dan diapprove**
- Sebelum: "LUNAS" ✅
- Sesudah: "LUNAS" ✅

**Skenario 3: Memang belum ada tagihan bulan ini**
- Sebelum: "Belum ada tagihan" ✅
- Sesudah: "Belum ada tagihan" ✅

---

## Catatan Teknis
- Tidak ada perubahan pada API backend
- Tidak ada perubahan pada BayarKasScreen (sudah benar dari awal)
- Hanya memperbaiki logika fetch data di HomeScreen
- Waktu loading sedikit bertambah karena memanggil 2 endpoint (getAllKasBulanan + getStatusPembayaran)

