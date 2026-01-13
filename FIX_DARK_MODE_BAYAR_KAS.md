# Fix Warna Teks BayarKasScreen untuk Dark Mode

## Tanggal: 2 Januari 2026

### Deskripsi Masalah
Pada **BayarKasScreen** (Form Pengajuan Pembayaran), terdapat masalah tampilan teks:

1. **Dropdown Bulan Tagihan**: 
   - Teks berwarna hitam (hardcoded `Color.Black`)
   - Tidak terlihat ketika pengguna menggunakan **tema gelap** (dark mode) di HP
   
2. **Detail Pembayaran**:
   - Background card berwarna putih (`Color(0xFFF5F5F5)`)
   - Teks mengikuti tema default (bisa putih di dark mode)
   - Tidak terlihat karena putih di atas putih

### Solusi yang Diterapkan

#### 1. Dropdown "Pilih Bulan Tagihan" - Dinamis Sesuai Tema

**File**: `BayarKasScreen.kt` (baris ~129-143)

**Sebelumnya:**
```kotlin
colors = OutlinedTextFieldDefaults.colors(
    disabledTextColor = Color.Black,        // ❌ Hardcoded hitam
    disabledBorderColor = Color.Gray,
    disabledLabelColor = Color.Black,
    disabledTrailingIconColor = Color.Black
)
```

**Sesudahnya:**
```kotlin
colors = OutlinedTextFieldDefaults.colors(
    disabledTextColor = MaterialTheme.colorScheme.onSurface,     // ✅ Dinamis
    disabledBorderColor = MaterialTheme.colorScheme.outline,     // ✅ Dinamis
    disabledLabelColor = MaterialTheme.colorScheme.onSurface,    // ✅ Dinamis
    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface // ✅ Dinamis
)
```

**Hasil:**
- ✅ **Dark Mode**: Teks putih, border abu-abu terang
- ✅ **Light Mode**: Teks hitam, border abu-abu gelap

---

#### 2. Card "Detail Pembayaran" - Teks Hitam

**File**: `BayarKasScreen.kt` (baris ~171-186)

**Sebelumnya:**
```kotlin
Column(modifier = Modifier.padding(16.dp)) {
    Text("Detail Pembayaran", fontWeight = FontWeight.Bold)  // ❌ Default (putih di dark)
    // ...
    Text("Bulan:")                                            // ❌ Default
    Text("${selectedKas!!.bulan} ${selectedKas!!.tahun}")    // ❌ Default
    // ...
    Text("Nominal Wajib:")                                    // ❌ Default
}
```

**Sesudahnya:**
```kotlin
Column(modifier = Modifier.padding(16.dp)) {
    Text("Detail Pembayaran", fontWeight = FontWeight.Bold, color = Color.Black)  // ✅ Hitam
    // ...
    Text("Bulan:", color = Color.Black)                                           // ✅ Hitam
    Text("${selectedKas!!.bulan} ${selectedKas!!.tahun}", color = Color.Black)   // ✅ Hitam
    // ...
    Text("Nominal Wajib:", color = Color.Black)                                   // ✅ Hitam
}
```

**Catatan:**
- Background card tetap putih: `Color(0xFFF5F5F5)`
- Teks nominal (angka Rp) tetap menggunakan `MaterialTheme.colorScheme.primary` (hijau/orange) untuk emphasis
- Semua teks label dan data lainnya **hitam eksplisit** agar kontras dengan background putih

---

## Perbandingan Hasil

### Dropdown "Pilih Bulan Tagihan"

| Mode | Sebelumnya | Sesudahnya |
|------|-----------|-----------|
| **Dark Mode** | ❌ Teks hitam (tidak terlihat di background gelap) | ✅ Teks putih (terlihat jelas) |
| **Light Mode** | ✅ Teks hitam (terlihat jelas) | ✅ Teks hitam (terlihat jelas) |

### Card "Detail Pembayaran"

| Mode | Background | Sebelumnya | Sesudahnya |
|------|-----------|-----------|-----------|
| **Dark Mode** | Putih (#F5F5F5) | ❌ Teks putih (tidak terlihat) | ✅ Teks hitam (terlihat jelas) |
| **Light Mode** | Putih (#F5F5F5) | ✅ Teks hitam (terlihat jelas) | ✅ Teks hitam (terlihat jelas) |

---

## Detail Teknis

### MaterialTheme.colorScheme Properties yang Digunakan

#### `onSurface`
- **Light Mode**: Hitam atau abu sangat gelap (#1B1B1B)
- **Dark Mode**: Putih atau abu sangat terang (#E0E0E0)
- **Kegunaan**: Teks di atas surface/background utama

#### `outline`
- **Light Mode**: Abu-abu sedang (#79747E)
- **Dark Mode**: Abu-abu terang (#938F99)
- **Kegunaan**: Border, garis pemisah

#### `primary`
- **Light Mode**: Hijau/Orange utama
- **Dark Mode**: Hijau/Orange lebih terang
- **Kegunaan**: Aksen, highlight, emphasis

---

## File yang Dimodifikasi

1. **BayarKasScreen.kt** 
   - Path: `app/src/main/java/com/example/sistemkeuangankelas/BayarKasScreen.kt`
   - Perubahan:
     - Baris ~129-143: Dropdown TextField colors
     - Baris ~171-186: Detail Pembayaran card text colors

---

## Testing Checklist

### ✅ Dark Mode (Tema Gelap di HP)
- [ ] Buka aplikasi dengan dark mode aktif
- [ ] Navigasi ke "Bayar Kas"
- [ ] Cek dropdown "Pilih Bulan" → Teks harus **putih/terang**
- [ ] Pilih bulan → Detail Pembayaran muncul
- [ ] Cek card Detail Pembayaran → Teks harus **hitam** (kontras dengan background putih)

### ✅ Light Mode (Tema Terang di HP)
- [ ] Buka aplikasi dengan light mode aktif
- [ ] Navigasi ke "Bayar Kas"
- [ ] Cek dropdown "Pilih Bulan" → Teks harus **hitam**
- [ ] Pilih bulan → Detail Pembayaran muncul
- [ ] Cek card Detail Pembayaran → Teks harus **hitam** (kontras dengan background putih)

---

## Catatan Tambahan

### Best Practice yang Diterapkan:
1. **Gunakan Material Theme Colors** untuk komponen yang harus responsif terhadap tema
2. **Gunakan Hardcoded Colors** untuk komponen dengan background custom yang tidak mengikuti tema (seperti card putih)
3. **Kontras yang Baik**: Pastikan rasio kontras minimal 4.5:1 untuk keterbacaan (WCAG AA standard)

### Rekomendasi ke Depan:
Jika ada komponen lain yang menggunakan background custom (bukan dari `MaterialTheme.colorScheme`), pastikan warna teks di-hardcode untuk memastikan kontras yang baik.

---

## Status: ✅ SELESAI

Masalah warna teks pada BayarKasScreen telah berhasil diperbaiki untuk kompatibilitas dengan dark mode dan light mode.

