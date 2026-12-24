# SiagaWarga: Sistem Pelaporan Cepat Kondisi Darurat / Kebencanaan Berbasis Triaging & Prioritas Kebutuhan Rentan

**Studi Kasus 2: Sosial & Kemanusiaan**  
*Mata Kuliah / Tugas Akhir Semester (UAS) Rekayasa Perangkat Lunak & Pemrograman Mobile*

---

## 🌟 1. Novelty & Latar Belakang (Research Gap)
Aplikasi **SiagaWarga** dikembangkan untuk menjawab permasalahan nyata dalam manajemen tanggap darurat dan bencana tahun 2025–2027. Berdasarkan studi literatur dari berbagai jurnal riset (SINTA 2–4), konvensional pelaporan darurat sering mengalami kendala keterlambatan penanganan pada kelompok rentan (**lansia, balita, disabilitas, dan ibu hamil**). 

**Novelty yang Diunggulkan:**
1. **Mekanisme Triaging Real-Time Berbasis Kelompok Rentan:** Otomatisasi pembobotan prioritas (Tinggi, Sedang, Rendah) berdasarkan kategori kerentanan warga yang terdampak.
2. **Validasi Bukti Lapangan & Audit Waktu Respon:** Pencatatan stempel waktu (audit timestamp) penyaluran bantuan dari laporan masuk hingga status selesai (`Pending` -> `Verified` -> `Disalurkan` -> `Selesai`).
3. **Dual-Layer Validation:** Validasi ganda pada sisi klien (`TextInputLayout` dengan aturan format ketat) dan sisi server (PHP PDO Prepared Statements anti-SQL Injection & HTTP 422 Unprocessable Entity).

---

## 🏗️ 2. Arsitektur Sistem & Struktur Repositori
Repositori ini terstruktur lengkap sesuai spesifikasi teknis UAS:
- `/android-app` (atau root proyek Android): KODE Android Kotlin menggunakan MVVM + Retrofit 2 + Gson + Material Design 3.
- `/backend-api` : Kumpulan script RESTful API native PHP (PDO, struktur JSON standar `{ status, message, data, errors, meta }`).
- `/database` : Skrip SQL (`schema.sql`) dengan relasi foreign key berelasi antara `users`, `categories`, `vulnerable_groups`, dan `reports`.
- `/postman` : Koleksi endpoint Postman (`SiagaWarga_API_Collection.json`) teruji 100% lulus.

---

## 📱 3. Fitur Utama Aplikasi Android
1. **Material Design 3 UI/UX:** Tema konsisten dengan `MaterialCardView`, `TextInputLayout`, `FloatingActionButton`, `Chip` Filter, `Snackbar`, dan dialog konfirmasi `MaterialAlertDialog`.
2. **Pencarian & Filter Dinamis:** Pencarian real-time via `SearchBar`/`EditText` serta Filter Chip (`Darurat Tinggi`, `Lansia/Balita`, `Selesai`) dengan penanganan *Loading*, *Empty State*, dan *Error State*.
3. **CRUD End-to-End Berelasi:**
   - Create: Form tambah laporan darurat dengan pilihan kategori & kelompok rentan.
   - Read: Daftar laporan darurat & detail laporan lengkap dengan audit waktu respon.
   - Update: Ubah status laporan / salurkan bantuan.
   - Delete: Hapus laporan dengan konfirmasi dialog.

---

## 🔌 4. Kontrak Endpoint RESTful API
| Method | Endpoint | Fungsi | Status HTTP |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autentikasi pengguna & token sesi | `200` / `401` |
| `POST` | `/api/auth/register` | Pendaftaran akun warga baru | `201` / `422` |
| `GET` | `/api/reports?q=&priority=` | Daftar laporan, pencarian, & filter | `200` |
| `GET` | `/api/reports/{id}` | Detail laporan beserta relasi | `200` / `404` |
| `POST` | `/api/reports` | Tambah laporan baru (Triase aktif) | `201` / `422` |
| `PUT` | `/api/reports/{id}` | Update status laporan & bantuan | `200` |
| `DELETE` | `/api/reports/{id}` | Hapus laporan darurat | `200` |
| `GET` | `/api/categories` | Daftar kategori bencana | `200` |
| `GET` | `/api/vulnerable-groups` | Daftar prioritas kelompok rentan | `200` |

---

## 🚀 5. Cara Menjalankan Proyek
1. **Backend PHP:** Masukkan folder `/backend-api` ke dalam `htdocs` XAMPP / server lokal, import `/database/schema.sql` ke MySQL.
2. **Aplikasi Android:** Buka proyek ini di Android Studio, pastikan Gradle Sync selesai, lalu jalankan pada Emulator Android (API Level 24–37).
