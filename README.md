# ClassMU — Sistem Broadcast Message Info Perkuliahan

Aplikasi mobile Android (**Jetpack Compose + Material 3 + Clean Architecture**) bertema pendidikan untuk menyampaikan informasi dan pengumuman perkuliahan secara terpusat antara dosen dan mahasiswa, dengan manajemen akun terkelola oleh admin.

- **Mobile Repository**: `0260_ClassMU` (repositori ini)
- **API Repository (PostgreSQL)**: [0260_API_ClassMU](https://github.com/dev0062/0260_API_ClassMU)

## 1. Deskripsi Proyek

**ClassMU** dirancang untuk mempermudah distribusi informasi perkuliahan (seperti perubahan jadwal, perpindahan ruangan, tugas, dan pengumuman umum) agar tersusun rapi per mata kuliah sesuai KRS dan tidak tenggelam di grup percakapan umum.

## 2. Role & Fitur Utama

1. **Mahasiswa** — Melihat feed pengumuman dari mata kuliah KRS yang diambil, menerima penanda belum dibaca, pull-to-refresh, mencari & memfilter berdasarkan mata kuliah/kategori, serta membaca detail pesan lengkap (termasuk akses cache lokal Room saat offline).
2. **Dosen** — Melihat mata kuliah yang diampu, membuat pesan broadcast baru (validasi batas 100 karakter judul & 1.000 karakter isi), mengedit pesan dengan penanda status `Diedit`, serta menghapus pesan setelah konfirmasi.
3. **Admin** — Mengelola akun pengguna (tambah user dengan password awal & validasi anti-duplikat NIM/email, ubah data, ubah status aktif/nonaktif, reset kata sandi, dan hapus akun selain akun sendiri) tanpa akses ke fitur broadcast.

## 3. Struktur Proyek (Clean Architecture)

```text
app/src/main/java/com/example/projectpam/
├── AplikasiClassMu.kt                    # Application class (Composition Root)
├── MainActivity.kt                       # Entry point aplikasi (orientasi portrait)
├── di/
│   └── AppContainer.kt                   # Manual DI Container (Data -> Domain UseCases -> Presentation)
├── domain/                               # Lapisan Domain murni Kotlin (zero Android/Room/Retrofit)
│   ├── model/
│   │   ├── AuthResult.kt                 # Hasil validasi autentikasi (REQ-AUTH-1..4)
│   │   ├── BroadcastActionResult.kt      # Hasil validasi & aksi broadcast (REQ-DSN-1..5)
│   │   ├── BroadcastMessage.kt           # Model InfoPengumuman & BroadcastCategory
│   │   ├── CourseInfo.kt                 # Model MataKuliah & KrsEntry
│   │   ├── SessionState.kt               # State sesi login & onboarding
│   │   ├── UserModel.kt                  # Model User & UserRole
│   │   └── UserSaveResult.kt             # Hasil validasi simpan & hapus user (REQ-ADM-3..5)
│   ├── repository/
│   │   ├── ClassMuRepository.kt          # Kontrak Repository Domain (Dependency Inversion)
│   │   └── SessionRepository.kt          # Kontrak Repository Sesi Lokal
│   └── usecase/
│       ├── ClassMuUseCases.kt            # Aggregator seluruh Domain Use Cases
│       ├── auth/                         # LoginUseCase, LogoutUseCase, ManageOnboardingUseCase, ObserveSessionUseCase
│       ├── admin/                        # AddUser, UpdateUser, ToggleUserStatus, ResetUserPassword, DeleteUser, FilterUsers
│       ├── dosen/                        # GetTaughtCourses, CreateBroadcast, UpdateBroadcast, DeleteBroadcast
│       └── mahasiswa/                    # GetEnrolledCourses, GetMahasiswaFeed, FilterBroadcasts, MarkBroadcastRead, RefreshFeed, ObserveClassMuData
├── data/                                 # Lapisan Data (Implementasi kontrak Domain)
│   ├── local/
│   │   ├── SessionManager.kt             # Implementasi SessionRepository (DataStore Preferences)
│   │   └── room/
│   │       ├── ClassMuDao.kt             # DAO Room (Flow & suspend query)
│   │       ├── ClassMuEntities.kt        # 5 Entity 3NF (User, MataKuliah, KRS, InfoPengumuman, DetailBroadcast)
│   │       └── DatabaseClassMu.kt        # RoomDatabase lokal
│   ├── mapper/
│   │   └── ClassMuMappers.kt             # Pemetaan Room Entity / DTO <-> Domain Model
│   ├── remote/
│   │   ├── ApiDto.kt                     # DTO Kotlinx Serialization
│   │   └── ServiceApiClassMu.kt          # Interface Retrofit 2 (REST API PostgreSQL)
│   └── repository/
│       └── OfflineFirstClassMuRepository.kt # Implementasi ClassMuRepository (Room + Retrofit)
├── presentation/                         # Lapisan Presentation (MVVM)
│   ├── mapper/
│   │   └── UiLabelMapper.kt              # Pemetaan enum Domain -> @StringRes (pisah dari Domain)
│   └── viewmodel/
│       ├── ClassMuUiState.kt             # Immutable UI State
│       ├── ClassMuViewModel.kt           # ViewModel hanya memanggil ClassMuUseCases
│       └── PenyediaViewModel.kt          # ViewModelProvider Factory via AppContainer
├── ui/
│   ├── components/
│   │   └── ClassMuComponents.kt          # Komponen UI global reusable
│   ├── navigation/
│   │   ├── ClassMuApp.kt                 # NavHost & HostNavigasi (Navigation Compose)
│   │   └── DestinasiNavigasi.kt          # Kontrak rute destinasi layar
│   ├── screen/
│   │   ├── admin/                        # AdminHomeScreen & UserFormSheet
│   │   ├── auth/                         # LoginScreen (validasi SRS)
│   │   ├── dosen/                        # DosenHomeScreen & CreateBroadcastScreen (Buat/Edit)
│   │   ├── mahasiswa/                    # MahasiswaHomeScreen & BroadcastDetailScreen
│   │   ├── onboarding/                   # OnboardingScreen (3 halaman)
│   │   └── profile/                      # ProfileScreen & Logout
│   └── theme/                            # Palet warna per role (Navy, Teal, Slate) & Tipografi
└── utils/
    └── ClassMuUtils.kt                   # Formatter WIB & konstanta validasi
```

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek ClassMU yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (19 November 2026)**
- **Inisialisasi Proyek & Struktur Awal** (`e742d70`): Initial commit proyek Android Jetpack Compose, konfigurasi Gradle & `.gitignore`, penyusunan struktur direktori awal (`data`, `ui`, `viewmodel`, `utils`), serta pembuatan dokumentasi awal `README.md`.

📅 **Minggu 2 (27–28 November 2026)**
- **Sistem Tema, String Resource & Komponen UI Global** (`42da0fc`): Implementasi tema awal (`Color.kt`, `Type.kt`, `Theme.kt`), penambahan ikon Material (`material-icons-extended`), pemusatan seluruh teks UI ke `res/values/strings.xml`, model data UI, serta widget global reusable (`ClassMuLogoMark`, `BroadcastCard`, `CategoryTag`, `RoleBadge`, `ClassMuSearchField`, `FilterChipRow`, `InitialsAvatar`, `EmptyStateView`).
- **Halaman Login & Antarmuka Mahasiswa** (`7b37d22`): Pembuatan halaman masuk menggunakan NIM/NIDN/Email (`LoginScreen`), beranda informasi perkuliahan dengan pencarian, filter kategori, penanda pesan belum dibaca (`MahasiswaHomeScreen`), serta halaman baca detail pesan (`BroadcastDetailScreen`) berbasis `stringResource`.
- **Antarmuka Dosen** (`dc6c4cf`): Implementasi beranda dosen berisi daftar kelas yang diampu dan riwayat broadcast (`DosenHomeScreen`), serta formulir pembuatan pesan broadcast perkuliahan (`CreateBroadcastScreen`).
- **Antarmuka Admin & Navigasi Role** (`67698a5`, `f372f40`): Implementasi halaman manajemen pengguna (`AdminHomeScreen`), bottom sheet tambah/edit pengguna (`UserFormSheet`), integrasi navigasi awal (`ClassMuApp`, `MainActivity`), dan pembaruan dokumentasi progress Minggu 2.

📅 **Minggu 3 (3 Desember 2026)**
- **Konfigurasi Lingkungan, Tema SRS & String Resource** (`8bd62e6`, `b496190`, `477b48a`, `94600c5`): Penyesuaian `minSdk = 26` & `targetSdk = 35`, penambahan plugin KSP, Room, Navigation Compose, DataStore, dan Retrofit; penguncian orientasi `portrait` & izin `INTERNET`; penerapan warna per role sesuai SRS 4.1 (Navy `#1E3A8A`, Teal `#0F766E`, Slate `#1E293B`, latar `#F8FAFC`); serta pembaruan menyeluruh `res/values/strings.xml`.
- **Model 3NF, Room Database & DataStore Sesi** (`c272dd7`, `75e1c05`, `1526423`, `cc0eb5a`, `9816fb7`, `ef9d701`, `925668a`, `00056c1`): Penyelarasan model dengan Kamus Data SRS (`User`, `MataKuliah`, `KRS`, `InfoPengumuman`, `DetailBroadcast`), utilitas format waktu WIB & validasi karakter, implementasi 5 entitas Room + DAO + `DatabaseClassMu`, dan manajemen sesi lokal `SessionManager` (DataStore Preferences).
- **Klien Retrofit API, Repository Offline-First & Arsitektur MVVM** (`e68fcb1`, `a24b14f`, `cc54d35`, `2950bd2`, `fc7238f`): Pembuatan DTO Kotlinx Serialization & interface `ServiceApiClassMu` untuk Backend PostgreSQL, implementasi `OfflineFirstClassMuRepository`, `ContainerApp` & `AplikasiClassMu`, serta `ClassMuViewModel` & `PenyediaViewModel` mengikuti pola Praktikum PAM.
- **Onboarding 3 Halaman, Validasi Login & Halaman Profil** (`5cc483b`, `66131c2`, `1f61568`, `260e415`): Penambahan badge `Diedit` & kategori SRS pada komponen global, layar In-App Onboarding 3 halaman (`OnboardingScreen`), penegakan pesan error login sesuai `REQ-AUTH-2` & `REQ-AUTH-4`, serta halaman `ProfileScreen` dengan konfirmasi Logout (`REQ-AUTH-5`).
- **Penyelarasan Fitur 3 Role & Migrasi Navigation Compose** (`36c169f`, `1553adc`, `ac37a4d`, `0d49488`, `6be0e9e`): Penambahan pull-to-refresh & filter KRS Mahasiswa (`REQ-MHS-1..5`), fitur edit broadcast + batas 100/1.000 karakter Dosen (`REQ-DSN-1..5`), password awal + validasi duplikat + reset kata sandi + proteksi hapus diri sendiri Admin (`REQ-ADM-1..5`), serta migrasi ke `NavHost` & `DestinasiNavigasi`.

📅 **Minggu 4 (11 Desember 2026)**
- **Lapisan Domain Clean Architecture (Pure Kotlin)** (`23987d5`, `2ac5d11`, `ef6bf3c`, `47f83df`, `ef95186`, `030fe63`): Pemisahan entitas domain bebas dependensi Android (`domain/model`), kontrak repository (`ClassMuRepository`, `SessionRepository`), serta 20 Use Case modular untuk 4 modul SRS (`auth`, `admin`, `dosen`, `mahasiswa` termasuk `FilterUsersUseCase` & `FilterBroadcastsUseCase`) yang tergabung di `ClassMuUseCases`.
- **Refaktor Data Mapper, Offline-First Sync, DI & Presentation Layer** (`4687ee6`, `534cf31`, `fc40094`, `fcf1ffb`, `ab84556`, `9c8daeb`): Pemisahan mapper Entity/DTO (`ClassMuMappers` termasuk `UserDto` & `CourseDto`), pemindahan `OfflineFirstClassMuRepository` (autentikasi REST API + fallback Room offline + sync mata kuliah) & `SessionManager`, penyusunan `AppContainer`, pemisahan lapisan `presentation/`, serta penyelarasan seluruh layar Jetpack Compose.
- **Unit Test Domain SRS & Dokumentasi UML** (`1b54491`, `0bd982c`, `226be67`): Penambahan unit test `ClassMuDomainUseCaseTest` & `ClassMuFilterUseCaseTest` (10/10 lulus verifikasi `REQ-AUTH`, `REQ-ADM`, `REQ-DSN`, `REQ-MHS`), diagram UML Use Case & 4 Activity di `docs/diagrams/`, serta panduan migrasi laptop.

📅 **Minggu 5 (14 Desember 2026)**
- **Penghapusan Data Hardcoded (`DummyData`) & Kesiapan Database Riil** (`0a59b5a`): Penghapusan menyeluruh `DummyData.kt`, `ensureSeedDataIfEmpty()`, daftar akun uji coba (`demoAccounts`) pada `LoginScreen`, serta referensi dummy pada seluruh `@Preview` layar; kini autentikasi dan sinkronisasi data (`users`, `mata_kuliah`/`krs`, `info_pengumuman`) langsung mengambil dari Backend REST API PostgreSQL dengan cache lokal Room untuk mode offline.
