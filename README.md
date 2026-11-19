# ClassMU - Sistem Broadcast Message Info Perkuliahan

Aplikasi mobile bertema pendidikan untuk menyampaikan informasi dan pengumuman perkuliahan secara terpusat.

## Role Pengguna

1. **Mahasiswa** — Melihat informasi dan pesan broadcast terkait perkuliahan.
2. **Dosen** — Membuat dan menyampaikan pesan informasi terkait perkuliahan yang diampu.
3. **Admin** — Mengelola data akun pengguna (mahasiswa dan dosen).

## Struktur Awal Project

```text
app/src/main/java/com/example/projectpam/
├── data/
│   ├── local/          # Penyimpanan lokal / sesi pengguna
│   ├── model/          # Model data (User, MataKuliah, BroadcastMessage, dll.)
│   ├── remote/         # Layanan API / backend
│   └── repository/     # Pengelolaan sumber data
├── ui/
│   ├── components/     # Komponen UI yang dapat digunakan ulang
│   ├── navigation/     # Navigasi antar halaman berdasarkan role
│   ├── screen/
│   │   ├── admin/      # Halaman manajemen user (Admin)
│   │   ├── auth/       # Halaman login & autentikasi
│   │   ├── dosen/      # Halaman pembuatan pesan info perkuliahan (Dosen)
│   │   └── mahasiswa/  # Halaman lihat info perkuliahan (Mahasiswa)
│   └── theme/          # Tema, warna, dan tipografi aplikasi
├── utils/              # Fungsi bantuan dan konstanta
├── viewmodel/          # Manajemen state UI (ViewModel)
└── MainActivity.kt     # Entry point aplikasi
```
