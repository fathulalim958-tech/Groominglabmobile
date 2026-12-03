# GroomingLabs — Android App (Barbershop & MUA Studio)

Aplikasi mobile Android berbasis **Java/XML** dan **SQLite** untuk manajemen pemesanan (*booking*), antrean *front-desk*, serta operasional *back-office* studio **Barbershop & MUA**.

---

## Fitur Utama

### 1. Autentikasi Multi-Role
* **Splash Screen**, **Login** (Admin, Kasir, Pelanggan), **Quick Login Demo**, **Register** akun pelanggan baru, dan **Lupa Password**.

### 2. Pelanggan
* **Home:** Pemilihan divisi layanan (**Barbershop** & **MUA Studio**) beserta kartu **Informasi Studio** (jam operasional harian).
* **Form Booking:**
  * Pilihan **1 paket layanan** (*single-select*) per pemesanan, dilengkapi opsi *Lihat Semua* dan estimasi total otomatis.
  * Pemilihan tanggal dan **Sesi Jam (Rentang 1 Jam)** dalam grid vertikal yang menampilkan sisa kuota slot serta status (*Tersedia*, *Penuh*, atau *Sesi jam sudah lewat*).
  * Validasi jadwal otomatis: tanggal libur khusus, tutup mingguan, jam buka–tutup harian, serta batas kuota per jam.
* **Tiket Aktif:** Menampilkan nomor antrean (`A-001` untuk Barbershop / `B-001` untuk MUA), nomor yang *Saat ini dilayani*, detail tiket, dan opsi pembatalan mandiri saat status masih *Menunggu*.
* **Riwayat:** Daftar transaksi yang sudah *Selesai* atau *Dibatalkan* dengan filter (**Semua**, **Barbershop**, **MUA**).
* **Profil:** Ringkasan akun, menu **Informasi Akun** (lihat & edit nama, email, nomor WhatsApp, kata sandi), **Riwayat Transaksi**, **Pusat Bantuan**, **Tentang Aplikasi**, serta tombol **Keluar**.

### 3. Kasir (Front-Desk)
* **Antrean Harian:** Daftar antrean aktif dengan ringkasan jumlah antrean & transaksi selesai, serta filter kategori (**Semua**, **Barber**, **MUA**).
* **Alur Status Ketat:** `Menunggu` → `Sedang Dilayani` → `Selesai` / `Dibatalkan`.
* **Pesanan Walk-In:** Pencatatan langsung bagi pelanggan yang datang ke lokasi tanpa *booking* sebelumnya.

### 4. Admin (Back-Office)
* **Dashboard Ringkasan:** Statistik *real-time* Total Omzet Selesai, jumlah paket layanan, dan jumlah akun terdaftar.
* **Kelola Katalog Layanan (CRUD):** Tambah, ubah, dan hapus paket Barbershop maupun MUA Studio.
* **Data Pengguna & Kasir:** Filter akun berdasarkan role (**Semua**, **Admin**, **Kasir**, **Pelanggan**), pendaftaran akun Kasir baru, dan penghapusan akun.
* **Jadwal & Hari Libur:** Pengaturan jam buka–tutup mingguan (Minggu–Sabtu), centang tutup rutin harian, batas **Kuota/Jam**, serta pengelolaan daftar tanggal libur khusus.
* **Laporan Transaksi & Omzet:** Rekap pendapatan berstatus *Selesai* secara keseluruhan dan rincian per divisi.

---

## Teknologi yang Digunakan
* **Bahasa:** Java
* **UI Layout:** XML (`ConstraintLayout`, `LinearLayout`, `CardView`, `ScrollView`)
* **Database Lokal:** SQLite (`SQLiteOpenHelper` — `DBConfig.java` v3)
* **Build System:** Groovy Gradle (`build.gradle`)

---

## Cara Menjalankan (Run) Proyek

### 1. Prasyarat
* **Android Studio** (versi terbaru / Hedgehog ke atas) atau **Android SDK + ADB**
* **JDK 17**
* **Emulator Android** (AVD) atau **HP Android** dengan USB Debugging aktif
* Koneksi internet saat pertama kali membuka proyek (untuk *download* dependensi Gradle)

### 2. Clone / Download Proyek
Buka terminal atau Git Bash, lalu jalankan:
```bash
git clone https://github.com/veganpowers/GroomingLabs-Android.git
cd GroomingLabs-Android
```

### 3. Build & Jalankan ke Emulator
* **Via Android Studio:** Buka folder proyek, tunggu Gradle sync selesai, lalu klik **Run ▶** (`Shift + F10`).
* **Via Terminal (PowerShell):** Pastikan emulator sudah berjalan (`adb devices`), lalu jalankan:
```powershell
.\gradlew.bat installDebug --offline --no-daemon
adb shell am start -n com.example.groominglabs/.SplashActivity
```

---

## Akun Demo Default

Database SQLite lokal otomatis membuat akun dan data layanan bawaan saat aplikasi pertama kali dijalankan:

| Role | Email | Password | Keterangan |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@groominglabs.com` | `admin123` | Akses penuh Back-Office |
| **Kasir** | `kasir@groominglabs.com` | `kasir123` | Antrean & Walk-In |
| **Pelanggan** | `user@groominglabs.com` | `user123` | Akun Pelanggan Demo |

---

## Struktur Utama Proyek

```text
app/src/main/java/com/example/groominglabs/
├── BaseActivity.java             # Kelas dasar Activity (skinning & transisi layar)
├── DBConfig.java                 # Skema SQLite (6 tabel) & data seed awal
├── UIHelper.java                 # Utilitas format Rupiah, badge pill & skinning UI
├── SplashActivity.java           # Layar pembuka
├── MainActivity.java             # Login multi-role & Quick Login
├── RegisterActivity.java         # Pendaftaran pelanggan
├── LupaPasswordActivity.java     # Reset kata sandi
├── DashboardUserActivity.java    # Dashboard 4 tab Pelanggan (Home, Tiket, Riwayat, Profil)
├── BookingActivity.java          # Form booking, grid sesi jam 1 jam & validasi jadwal/kuota
├── DashboardKasirActivity.java   # Antrean kasir & filter kategori
├── WalkInActivity.java           # Input pesanan Walk-In
├── DashboardAdminActivity.java   # Statistik & menu Back-Office
├── KelolaLayananActivity.java    # CRUD katalog layanan
├── KelolaPenggunaActivity.java   # Kelola akun kasir & pengguna
├── KelolaJadwalActivity.java     # Jam operasional 7 hari, kuota/jam & hari libur
└── LaporanAdminActivity.java     # Rekap omzet & riwayat transaksi selesai
```
