# Panduan Pindah Laptop — Project ClassMU

Dokumen ini berisi daftar kebutuhan software, langkah clone, konfigurasi environment, dan catatan file lokal agar setup di laptop baru **sama persis** dengan laptop ini.

---

## 1. Status Repository GitHub Saat Ini

| Komponen | Folder Lokal | Remote GitHub |
| --- | --- | --- |
| **Aplikasi Android (Mobile)** | `ProjectPAM` | `https://github.com/dev0062/0260_ClassMU.git` |
| **Backend REST API** | `0260_API_ClassMU` | `https://github.com/dev0062/0260_API_ClassMU.git` |

> [!IMPORTANT]
> Di laptop ini, folder `docs/` (yang berisi 5 file PNG diagram Use Case & Activity di `docs/diagrams/`) **belum di-commit ke GitHub**. Sebelum pindah laptop, pastikan Anda commit & push folder `docs/` atau copy manual lewat flashdisk/Google Drive.

---

## 2. Software yang Harus Diinstall di Laptop Baru

1. **Git** (`git-scm.com`)
2. **Android Studio** (termasuk **Android SDK** & **JDK / Java 11+**)
   - `compileSdk`: `37`
   - `minSdk`: `26`
   - `targetSdk`: `35`
   - `JavaVersion`: `11`
   - `Gradle`: `9.6.0` (otomatis di-download oleh `./gradlew.bat`)
3. **Node.js & npm** (laptop ini memakai Node `v24.14.1` dan npm `11.13.0`, minimal Node v18+)
4. **PostgreSQL** (untuk menjalankan backend `0260_API_ClassMU` + database `classmu_db`)
5. *(Opsional)* **Python 3** (laptop ini memakai `Python 3.13.6`, hanya jika ingin menjalankan ulang script generator diagram)

---

## 3. Langkah Setup Cepat di Laptop Baru

### Opsi A — Pakai Script Otomatis
Copy file `setup_laptop_baru.ps1` ke folder tujuan di laptop baru (misal `D:\Kuliah\Project\`), lalu buka PowerShell dan jalankan:

```powershell
.\setup_laptop_baru.ps1
```

Script tersebut otomatis:
- Mengecek apakah `git`, `node`, `npm`, dan `psql` sudah terinstall.
- Meng-clone `0260_ClassMU` ke folder `ProjectPAM`.
- Meng-clone `0260_API_ClassMU` ke folder `0260_API_ClassMU`.
- Menjalankan `npm install` di `0260_API_ClassMU`.
- Membuat file `.env` dari `.env.example` jika belum ada.

### Opsi B — Langkah Manual

1. **Clone kedua repository dalam satu folder induk yang sama**:
   ```powershell
   git clone https://github.com/dev0062/0260_ClassMU.git ProjectPAM
   git clone https://github.com/dev0062/0260_API_ClassMU.git 0260_API_ClassMU
   ```

2. **Setup Backend API (`0260_API_ClassMU`)**:
   ```powershell
   cd 0260_API_ClassMU
   npm install
   copy .env.example .env
   ```
   Edit `.env` sesuai konfigurasi PostgreSQL di laptop baru:
   ```env
   PORT=8080
   DATABASE_URL=postgresql://postgres:postgres@localhost:5432/classmu_db
   JWT_SECRET=ganti_dengan_secret_key_panjang_dan_aman
   JWT_EXPIRES_IN=7d
   ```
   Buat database `classmu_db` di PostgreSQL lalu jalankan skema SQL-nya:
   ```powershell
   psql -U postgres -c "CREATE DATABASE classmu_db;"
   psql -U postgres -d classmu_db -f database/schema_postgresql.sql
   ```
   Jalankan API server:
   ```powershell
   npm run dev
   ```

3. **Setup Aplikasi Android (`ProjectPAM`)**:
   - Buka folder `ProjectPAM` di **Android Studio**.
   - Android Studio akan otomatis membuat file `local.properties` dengan `sdk.dir=<lokasi Android SDK di laptop baru>`.
   - Tunggu **Gradle Sync** selesai, lalu uji build:
     ```powershell
     .\gradlew.bat :app:assembleDebug --console=plain
     ```
   - Jalankan aplikasi di **Android Emulator** atau HP Android.

---

## 4. File Lokal yang Tidak Ikut di Git (`.gitignore`)

File berikut memang tidak masuk Git dan akan dibuat ulang di laptop baru:
- `ProjectPAM/local.properties` $\rightarrow$ otomatis dibuat Android Studio sesuai path SDK laptop baru.
- `ProjectPAM/.idea/` $\rightarrow$ otomatis dibuat Android Studio saat membuka project.
- `0260_API_ClassMU/.env` $\rightarrow$ buat dari `.env.example`.
- `0260_API_ClassMU/node_modules/` $\rightarrow$ otomatis dibuat oleh `npm install`.
