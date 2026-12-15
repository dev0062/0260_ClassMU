# ClassMU — Sistem Broadcast Message Info Perkuliahan

Aplikasi mobile Android (**Jetpack Compose + Material 3 + Clean Architecture**) bertema pendidikan untuk menyampaikan informasi dan pengumuman perkuliahan secara terpusat antara dosen dan mahasiswa, dengan manajemen akun terkelola oleh admin.

- **Mobile Repository**: `0260_ClassMU` (repositori ini)
- **API Repository (PostgreSQL)**: [0260_API_ClassMU](https://github.com/dev0062/0260_API_ClassMU)

## 1. Deskripsi Proyek

**ClassMU** dirancang untuk mempermudah distribusi informasi perkuliahan (seperti perubahan jadwal, perpindahan ruangan, tugas, dan pengumuman umum) agar tersusun rapi per mata kuliah sesuai KRS dan tidak tenggelam di grup percakapan umum.

## 2. Role & Fitur Utama

1. **Mahasiswa** — Melihat feed pengumuman dari mata kuliah KRS yang diambil, menerima penanda belum dibaca, pull-to-refresh, mencari & memfilter berdasarkan mata kuliah/kategori, memberikan reaksi emoji 1-pilihan per pengumuman, serta membaca detail pesan lengkap beserta lampiran foto (termasuk akses cache lokal Room saat offline).
2. **Dosen** — Melihat mata kuliah yang diampu, membuat pesan broadcast baru (validasi batas 100 karakter judul & 1.000 karakter isi serta lampiran foto opsional maks. 2 MB), memantau ringkasan reaksi mahasiswa, mengedit pesan dengan penanda status `Diedit`, serta menghapus pesan setelah konfirmasi.
3. **Admin** — Mengelola akun pengguna (tambah user dengan password awal & validasi anti-duplikat NIM/email, ubah data, ubah status aktif/nonaktif, reset kata sandi, dan hapus akun selain akun sendiri) tanpa akses ke fitur broadcast.

## 3. Struktur Proyek (Clean Architecture)

```text
app/src/main/java/com/example/projectpam/
├── AplikasiClassMu.kt                    # Application class (Composition Root)
├── MainActivity.kt                       # Entry point aplikasi (orientasi portrait)
├── api/                                  # Lapisan Jaringan / REST API Client
│   ├── RetrofitApiClient.kt              # Factory OkHttp + Kotlinx Serialization + Retrofit
│   ├── dto/
│   │   └── ApiDto.kt                     # DTO request & response REST API
│   └── service/
│       └── ServiceApiClassMu.kt          # Kontrak endpoint Retrofit 2
├── model/                                # Lapisan Domain & Data Persistence (Clean Architecture)
│   ├── domain/                           # Model Domain murni Kotlin (zero Android/Room/Retrofit)
│   │   ├── AuthResult.kt                 # Hasil validasi autentikasi (REQ-AUTH-1..4)
│   │   ├── BroadcastActionResult.kt      # Hasil validasi & aksi broadcast (REQ-DSN-1..5)
│   │   ├── BroadcastMessage.kt           # Model InfoPengumuman, BroadcastCategory & Reaksi
│   │   ├── CourseInfo.kt                 # Model MataKuliah & KrsEntry
│   │   ├── SessionState.kt               # State sesi login & onboarding
│   │   ├── UserModel.kt                  # Model User & UserRole
│   │   └── UserSaveResult.kt             # Hasil validasi simpan & hapus user (REQ-ADM-3..5)
│   ├── local/                            # Persistensi Lokal (Room, DataStore, Keystore, Network)
│   │   ├── NetworkMonitor.kt             # Implementasi NetworkObserver (ConnectivityManager)
│   │   ├── SessionManager.kt             # Implementasi SessionRepository terenkripsi (DataStore)
│   │   ├── room/
│   │   │   ├── ClassMuDao.kt             # DAO Room (Flow & suspend query)
│   │   │   ├── ClassMuEntities.kt        # 5 Entity 3NF (User, MataKuliah, KRS, InfoPengumuman, DetailBroadcast)
│   │   │   └── DatabaseClassMu.kt        # RoomDatabase lokal (v2: reaksi & lampiran)
│   │   └── security/
│   │       └── SessionCryptoHelper.kt    # Enkripsi token lokal Android Keystore AES-256-GCM (SRS 5.3)
│   ├── mapper/
│   │   └── ClassMuMappers.kt             # Pemetaan Room Entity / DTO <-> Domain Model
│   ├── repository/                       # Kontrak & Implementasi Repository Offline-First
│   │   ├── ClassMuRepository.kt          # Kontrak Repository Domain (Dependency Inversion)
│   │   ├── NetworkObserver.kt            # Kontrak observasi konektivitas jaringan (SRS 5.4)
│   │   ├── OfflineFirstClassMuRepository.kt # Implementasi ClassMuRepository (Room + Retrofit)
│   │   └── SessionRepository.kt          # Kontrak Repository Sesi Lokal
│   └── usecase/                          # Lapisan Use Cases Clean Architecture
│       ├── ClassMuUseCases.kt            # Aggregator seluruh Domain Use Cases
│       ├── auth/                         # Login, Logout, ManageOnboarding, ObserveSession
│       ├── admin/                        # AddUser, UpdateUser, ToggleUserStatus, ResetUserPassword, DeleteUser, FilterUsers
│       ├── dosen/                        # GetTaughtCourses, CreateBroadcast, UpdateBroadcast, DeleteBroadcast
│       └── mahasiswa/                    # GetEnrolledCourses, GetMahasiswaFeed, FilterBroadcasts, MarkBroadcastRead, ToggleBroadcastReaction, RefreshFeed, ObserveClassMuData
├── viewmodel/                            # Lapisan Presentation (MVVM)
│   ├── ClassMuUiState.kt                 # Immutable UI State
│   ├── ClassMuViewModel.kt               # ViewModel hanya memanggil ClassMuUseCases
│   ├── PenyediaViewModel.kt              # ViewModelProvider Factory via AppContainer
│   └── mapper/
│       └── UiLabelMapper.kt              # Pemetaan enum Domain -> @StringRes (pisah dari Domain)
├── view/                                 # Lapisan UI (Jetpack Compose)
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
    ├── ClassMuUtils.kt                   # Formatter WIB & konstanta validasi
    └── di/
        └── AppContainer.kt               # Manual DI Container (api -> model -> viewmodel)
```

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek ClassMU yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (19 November 2026)**
- **Inisialisasi Proyek & Struktur Awal** (`e742d70`): Initial commit proyek Android Jetpack Compose, konfigurasi Gradle & `.gitignore`, penyusunan struktur direktori awal (`data`, `ui`, `viewmodel`, `utils`), serta pembuatan dokumentasi awal `README.md`.

📅 **Minggu 2 (27–28 November 2026)**
- **Sistem Tema, String Resource & Komponen UI Global** (`5d8497b`): Implementasi tema awal (`Color.kt`, `Type.kt`, `Theme.kt`), penambahan ikon Material (`material-icons-extended`), pemusatan seluruh teks UI ke `res/values/strings.xml`, model data UI, serta widget global reusable (`ClassMuLogoMark`, `BroadcastCard`, `CategoryTag`, `RoleBadge`, `ClassMuSearchField`, `FilterChipRow`, `InitialsAvatar`, `EmptyStateView`).
- **Halaman Login & Antarmuka Mahasiswa** (`ca6a1ee`): Pembuatan halaman masuk menggunakan NIM/NIDN/Email (`LoginScreen`), beranda informasi perkuliahan dengan pencarian, filter kategori, penanda pesan belum dibaca (`MahasiswaHomeScreen`), serta halaman baca detail pesan (`BroadcastDetailScreen`) berbasis `stringResource`.
- **Antarmuka Dosen** (`18c54d2`): Implementasi beranda dosen berisi daftar kelas yang diampu dan riwayat broadcast (`DosenHomeScreen`), serta formulir pembuatan pesan broadcast perkuliahan (`CreateBroadcastScreen`).
- **Antarmuka Admin & Navigasi Role** (`8c95e78`, `c9ae546`): Implementasi halaman manajemen pengguna (`AdminHomeScreen`), bottom sheet tambah/edit pengguna (`UserFormSheet`), integrasi navigasi awal (`ClassMuApp`, `MainActivity`), dan pembaruan dokumentasi progress Minggu 2.

📅 **Minggu 3 (3 Desember 2026)**
- **Konfigurasi Lingkungan, Tema SRS & String Resource** (`44876d4`, `ce9e30b`, `f11085b`, `afcecd0`): Penyesuaian `minSdk = 26` & `targetSdk = 35`, penambahan plugin KSP, Room, Navigation Compose, DataStore, dan Retrofit; penguncian orientasi `portrait` & izin `INTERNET`; penerapan warna per role sesuai SRS 4.1 (Navy `#1E3A8A`, Teal `#0F766E`, Slate `#1E293B`, latar `#F8FAFC`); serta pembaruan menyeluruh `res/values/strings.xml`.
- **Model 3NF, Room Database & DataStore Sesi** (`9b043e7`, `20e3379`, `bbf5659`, `2f11dd7`, `da4e827`, `868d3ef`, `af92fd8`): Penyelarasan model dengan Kamus Data SRS (`User`, `MataKuliah`, `KRS`, `InfoPengumuman`, `DetailBroadcast`), utilitas format waktu WIB & validasi karakter, implementasi 5 entitas Room + DAO + `DatabaseClassMu`, dan manajemen sesi lokal `SessionManager` (DataStore Preferences).
- **Klien Retrofit API, Repository Offline-First & Arsitektur MVVM** (`c4f4d4a`, `caeeb44`, `f3390d2`, `da77c6a`, `471cb08`): Pembuatan DTO Kotlinx Serialization & interface `ServiceApiClassMu` untuk Backend PostgreSQL, implementasi `OfflineFirstClassMuRepository`, `ContainerApp` & `AplikasiClassMu`, serta `ClassMuViewModel` & `PenyediaViewModel` mengikuti pola Praktikum PAM.
- **Onboarding 3 Halaman, Validasi Login & Halaman Profil** (`df7cf50`, `7d882df`, `568be3a`, `d408f6c`): Penambahan badge `Diedit` & kategori SRS pada komponen global, layar In-App Onboarding 3 halaman (`OnboardingScreen`), penegakan pesan error login sesuai `REQ-AUTH-2` & `REQ-AUTH-4`, serta halaman `ProfileScreen` dengan konfirmasi Logout (`REQ-AUTH-5`).
- **Penyelarasan Fitur 3 Role & Migrasi Navigation Compose** (`7236a16`, `17b5ff0`, `975cbe1`, `93bb829`, `68cd1ca`): Penambahan pull-to-refresh & filter KRS Mahasiswa (`REQ-MHS-1..5`), fitur edit broadcast + batas 100/1.000 karakter Dosen (`REQ-DSN-1..5`), password awal + validasi duplikat + reset kata sandi + proteksi hapus diri sendiri Admin (`REQ-ADM-1..5`), serta migrasi ke `NavHost` & `DestinasiNavigasi`.

📅 **Minggu 4 (11 Desember 2026)**
- **Lapisan Domain Clean Architecture (Pure Kotlin)** (`c16f98f`, `d2bb844`, `2d68da0`, `2676ea3`, `15c6a4c`, `2db5478`): Pemisahan entitas domain bebas dependensi Android (`domain/model`), kontrak repository (`ClassMuRepository`, `SessionRepository`), serta 20 Use Case modular untuk 4 modul SRS (`auth`, `admin`, `dosen`, `mahasiswa` termasuk `FilterUsersUseCase` & `FilterBroadcastsUseCase`) yang tergabung di `ClassMuUseCases`.
- **Refaktor Data Mapper, Offline-First Sync, DI & Presentation Layer** (`1adae55`, `15806d0`, `949fe7d`, `715e257`, `f082edc`, `e05a61c`): Pemisahan mapper Entity/DTO (`ClassMuMappers` termasuk `UserDto` & `CourseDto`), pemindahan `OfflineFirstClassMuRepository` (autentikasi REST API + fallback Room offline + sync mata kuliah) & `SessionManager`, penyusunan `AppContainer`, pemisahan lapisan `presentation/`, serta penyelarasan seluruh layar Jetpack Compose.
- **Unit Test Domain SRS & Dokumentasi UML** (`32503c0`, `cb1707e`, `9b83587`): Penambahan unit test `ClassMuDomainUseCaseTest` & `ClassMuFilterUseCaseTest` (10/10 lulus verifikasi `REQ-AUTH`, `REQ-ADM`, `REQ-DSN`, `REQ-MHS`), diagram UML Use Case & 4 Activity di `docs/diagrams/`, serta panduan migrasi laptop.

📅 **Minggu 5 (14–15 Desember 2026)**
- **Penghapusan Data & Nilai Hardcoded + Pembersihan Riwayat Git** (`9c02949`, `e0395ec`): Penghapusan total `DummyData.kt` (termasuk pembersihan dari seluruh riwayat Git), penghapusan `ensureSeedDataIfEmpty()` dan `demoAccounts` pada `LoginScreen`, pemindahan API Base URL ke `BuildConfig.API_BASE_URL` (`gradle.properties`), serta penghapusan token lokal dan default prodi hardcoded.
- **Sinkronisasi Penuh API Admin & Read-Receipt** (`3d64fb9`, `9347637`, `57859c7`, `aad85e5`): Penambahan `bearerToken` pada kontrak `ClassMuRepository` & Use Cases Admin/Mahasiswa, serta implementasi Retrofit CRUD Admin (`POST/PUT/DELETE /api/users`, `reset-password`) dengan penanganan error `409` dan sinkronisasi status baca (`POST /api/broadcasts/:id/read`) pada `OfflineFirstClassMuRepository`.
- **Enkripsi Sesi AES-256-GCM, Deteksi Offline & Banner UI** (`fbeb64c`, `5d7800d`, `bc1158d`, `f390369`, `0f805b6`, `a2e8a26`, `db12a0c`, `87cc27b`): Implementasi `SessionCryptoHelper` (Android Keystore AES-256-GCM sesuai SRS 5.3), `NetworkObserver` & `NetworkMonitor` (`ACCESS_NETWORK_STATE`), state `isOffline` di `ClassMuViewModel`, serta `OfflineStatusBanner` pada layar Mahasiswa, Dosen, Admin dan fallback detail aman sesuai SRS 5.4.
- **Unit Test Mapper & Utilitas SRS** (`c6f6438`): Pembaruan `ClassMuDomainUseCaseTest` dan penambahan `ClassMuMapperAndUtilsTest` (13/13 JUnit test lulus).
- **Penerapan Desain UI/UX Baru, Reaksi Emoji 1-Pilihan & Lampiran Foto** (`cfe9d4a`, `2647305`, `c1a64a2`, `0b9c0fe`, `f1eb4fa`): Penyelarasan sistem warna (`#1E40AF` Navy, `#0F766E` Teal, `#0F172A` Slate, `#F8FAFC` Surface), tipografi monospace (`MonoSmallTextStyle`), serta pembaruan seluruh 7 layar Compose (`LoginScreen`, `MahasiswaHomeScreen`, `BroadcastDetailScreen`, `DosenHomeScreen`, `CreateBroadcastScreen`, `AdminHomeScreen`/`UserFormSheet`, `ProfileScreen`) lengkap dengan `AttachmentImagePreview` & `StitchBottomNavBar`; penambahan fitur reaksi emoji 1-pilihan (`ToggleBroadcastReactionUseCase`) dan lampiran gambar opsional `<= 2 MB` (`PickVisualMedia`) pada Room v2 tanpa data hardcoded (total **14/14 JUnit test lulus** & `assembleDebug` sukses).
- **Restrukturisasi Paket `model`, `view`, `viewmodel`, `utils`, `api` + Clean Architecture** (`3f6ff05`): Penataan ulang struktur folder Android menjadi 5 paket utama (`model/`, `view/`, `viewmodel/`, `utils/`, `api/`) dengan tetap mempertahankan pemisahan layer Clean Architecture (domain, local/Room, usecase, repository, mapper, Retrofit API client `RetrofitApiClient.kt`), lolos verifikasi `14/14` JUnit test & `assembleDebug`.
