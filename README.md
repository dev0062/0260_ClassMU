# ClassMU — Sistem Broadcast Message Info Perkuliahan

Aplikasi mobile Android (Jetpack Compose) bertema pendidikan untuk menyampaikan informasi dan pengumuman perkuliahan secara terpusat antara dosen dan mahasiswa, dengan manajemen akun terkelola oleh admin.

## 1. Deskripsi Proyek

**ClassMU** dirancang untuk mempermudah distribusi informasi perkuliahan (seperti perubahan jadwal/ruang kelas, pengumuman tugas, kuis, dan info penting lainnya) agar tersusun rapi per mata kuliah dan tidak tenggelam di grup percakapan umum.

## 2. Role & Fitur Utama

1. **Mahasiswa** — Melihat daftar informasi dan pengumuman perkuliahan berdasarkan kategori maupun mata kuliah yang diikuti, serta membaca detail pesan.
2. **Dosen** — Melihat kelas yang diampu, membuat pesan informasi broadcast baru untuk mata kuliah terkait, menyematkan pesan penting, serta mengelola riwayat pesan terkirim.
3. **Admin** — Mengelola data akun pengguna (menambah, mengubah, mengaktifkan/menonaktifkan, dan menghapus akun mahasiswa, dosen, maupun admin).

## 3. Struktur Proyek

```text
app/src/main/java/com/example/projectpam/
├── data/
│   ├── local/
│   │   └── DummyData.kt                 # Data contoh perkuliahan & pengguna untuk UI
│   ├── model/
│   │   ├── BroadcastMessage.kt          # Model pesan broadcast & kategori
│   │   └── UserModel.kt                 # Model pengguna, role, & mata kuliah
│   ├── remote/                          # Layanan API / backend (tahap selanjutnya)
│   └── repository/                      # Pengelolaan sumber data (tahap selanjutnya)
├── ui/
│   ├── components/
│   │   └── ClassMuComponents.kt         # Komponen UI reusable global
│   ├── navigation/
│   │   └── ClassMuApp.kt                # Navigasi antar layar berbasis role
│   ├── screen/
│   │   ├── admin/
│   │   │   ├── AdminHomeScreen.kt       # Halaman manajemen user (Admin)
│   │   │   └── UserFormSheet.kt         # Bottom sheet tambah/edit user
│   │   ├── auth/
│   │   │   └── LoginScreen.kt           # Halaman masuk & pratinjau cepat role
│   │   ├── dosen/
│   │   │   ├── DosenHomeScreen.kt       # Daftar kelas diampu & riwayat broadcast
│   │   │   └── CreateBroadcastScreen.kt # Form pembuatan pesan broadcast baru
│   │   └── mahasiswa/
│   │       ├── MahasiswaHomeScreen.kt   # Beranda info kuliah & daftar mata kuliah
│   │       └── BroadcastDetailScreen.kt # Halaman detail pesan pengumuman
│   └── theme/
│       ├── Color.kt                     # Palet warna ClassMU
│       ├── Theme.kt                     # Konfigurasi Material 3 theme
│       └── Type.kt                      # Skala tipografi aplikasi
├── utils/                               # Fungsi bantuan dan konstanta
├── viewmodel/                           # Manajemen state UI (ViewModel)
└── MainActivity.kt                      # Entry point aplikasi
```

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek ClassMU yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (19 November 2026)**
- **Inisialisasi Proyek & Struktur Awal** (`e742d70`): Initial commit proyek Android Jetpack Compose, konfigurasi Gradle & `.gitignore`, penyusunan struktur direktori awal (`data`, `ui`, `viewmodel`, `utils`), serta pembuatan dokumentasi awal `README.md`.

📅 **Minggu 2 (27 November 2026)**
- **Sistem Tema, String Resource & Komponen UI Global** (`42da0fc`): Implementasi tema warna *Academic Emerald* (`Color.kt`, `Type.kt`, `Theme.kt`), penambahan ikon Material (`material-icons-extended`), pemusatan seluruh teks UI ke `res/values/strings.xml`, model data UI & data contoh perkuliahan (`UserModel`, `BroadcastMessage`, `DummyData`), serta widget global reusable (`ClassMuLogoMark`, `BroadcastCard`, `CategoryTag`, `RoleBadge`, `ClassMuSearchField`, `FilterChipRow`, `InitialsAvatar`, `EmptyStateView`).
- **Halaman Login & Antarmuka Mahasiswa** (`7b37d22`): Pembuatan halaman masuk menggunakan NIM/NIDN/Email beserta akses pratinjau cepat untuk 3 role (`LoginScreen`), beranda informasi perkuliahan dengan pencarian, filter kategori, penanda pesan belum dibaca, tab daftar mata kuliah (`MahasiswaHomeScreen`), serta halaman baca detail pesan (`BroadcastDetailScreen`) berbasis `stringResource`.
- **Antarmuka Dosen** (`dc6c4cf`): Implementasi beranda dosen berisi daftar kelas yang diampu dan riwayat broadcast dengan aksi sematkan/hapus (`DosenHomeScreen`), serta formulir pembuatan pesan broadcast perkuliahan (`CreateBroadcastScreen`).
- **Antarmuka Admin & Navigasi Role** (`67698a5`): Implementasi halaman manajemen pengguna berisi ringkasan jumlah user, pencarian, filter role, kontrol status aktif/nonaktif (`AdminHomeScreen`), bottom sheet tambah/edit pengguna (`UserFormSheet`), serta integrasi navigasi utama berbasis role (`ClassMuApp`, `MainActivity`).
