# Changelog - Perubahan Tema Aplikasi ke Orange

## Tanggal: 2 Januari 2026

### UPDATE TERBARU: Perbaikan Warna Teks (Semua Hitam/Gelap)

**Masalah yang Diperbaiki:**
- Teks pada TextField (Username/Email, Password) yang sebelumnya putih/tidak terlihat
- Label form yang tidak terbaca di background putih
- TextButton (Lupa Password, Daftar, Login) yang warnanya tidak terlihat

**Solusi:**
- Menambahkan `colors = OutlinedTextFieldDefaults.colors()` dengan warna eksplisit:
  - `unfocusedTextColor = Color.Black` - Teks hitam saat tidak fokus
  - `focusedTextColor = Color.Black` - Teks hitam saat fokus
  - `unfocusedLabelColor = Color.DarkGray` - Label abu gelap saat tidak fokus
  - `focusedLabelColor = MaterialTheme.colorScheme.primary` - Label orange saat fokus

- Menambahkan `color = Color.Black` pada judul halaman
- Menambahkan `color = Color.DarkGray` pada semua TextButton

**File yang Diperbaiki:**
1. MainActivity.kt - LoginScreen (Username/Email, Password, Lupa Password, Daftar)
2. RegisterScreen.kt - Semua TextField dan TextButton
3. LupaPasswordScreen.kt - Semua TextField dan TextButton
4. Theme.kt - onBackground dan onSurface menggunakan Color.Black (#000000)

---

### Perubahan Tema dari Biru Tua ke Orange

Aplikasi telah diubah dari tema biru tua menjadi tema orange yang hangat dan menarik dengan kontras yang baik untuk keterbacaan.

### File yang Dimodifikasi:

#### 1. Color.kt
**Perubahan:**
- Mengubah semua variabel warna dari biru tua ke orange
- Mode Terang (Light):
  - `Orange40 = #E65100` - Deep Orange 900 (warna utama - tidak terlalu terang)
  - `DeepOrange40 = #D84315` - Deep Orange 800 (orange gelap)
  - `DarkOrange40 = #BF360C` - Deep Orange 900 (orange lebih gelap)
  - `OrangeBackground = #FFF3E0` - Background putih keorangan lembut
  - `OrangeSurface = #FFFFFF` - Surface putih murni

- Mode Gelap (Dark):
  - `Orange80 = #FFAB91` - Orange muda untuk mode gelap
  - `DeepOrange80 = #FF8A65` - Orange sedang untuk mode gelap
  - `LightOrange80 = #FFCCBC` - Orange sangat muda untuk mode gelap

#### 2. Theme.kt
**Perubahan:**
- Menggunakan variabel warna orange di DarkColorScheme dan LightColorScheme
- Status bar menggunakan warna orange utama (#E65100)
- Kontras teks dioptimalkan:
  - Teks putih di atas warna orange primary/secondary/tertiary
  - Teks hitam (#000000) di atas background/surface putih - **DIPERBAIKI**
  - Teks terang (#E8E8E8) di atas background/surface gelap
  - onSurfaceVariant (#424242) untuk teks abu-abu gelap

#### 3. HomeScreen.kt
**Perubahan Menu:**
- Bayar Kas: #E65100 (Orange utama)
- Riwayat: #D84315 (Orange gelap)
- Tarik Dana: #BF360C (Orange lebih gelap)
- Profil: #FF6F00 (Orange sedang)
- Kelola Kas (Bendahara): #FF8A65 (Orange muda)
- Approval (Bendahara): #FFAB91 (Orange lebih muda)

### Keuntungan Tema Orange:
- ✅ Warna orange yang hangat dan menarik (#E65100)
- ✅ Tidak terlalu terang, menggunakan Deep Orange palette
- ✅ Kontras tinggi untuk keterbacaan optimal
- ✅ Konsisten dengan Material Design
- ✅ **Semua teks terbaca dengan jelas (HITAM pada background putih)** ⭐
- ✅ Status bar berwarna orange yang matching dengan tema
- ✅ Memberikan kesan energik dan friendly

