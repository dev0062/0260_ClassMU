package com.example.projectpam.data.local

import com.example.projectpam.data.model.BroadcastCategory
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.CourseInfo
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole

object DummyData {

    val initialCourses = listOf(
        CourseInfo(
            kode = "TI501",
            nama = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            jadwal = "Selasa, 08:40 - 11:10",
            ruang = "Lab TI-02",
            namaDosen = "Ir. Hendra Wijaya, M.Kom."
        ),
        CourseInfo(
            kode = "TI502",
            nama = "Rekayasa Perangkat Lunak",
            kelas = "Kelas A",
            jadwal = "Rabu, 13:00 - 15:30",
            ruang = "Ruang E6.204",
            namaDosen = "Ir. Hendra Wijaya, M.Kom."
        ),
        CourseInfo(
            kode = "TI503",
            nama = "Jaringan Komputer",
            kelas = "Kelas B",
            jadwal = "Kamis, 09:30 - 12:00",
            ruang = "Lab Jaringan",
            namaDosen = "Dr. Ratna Sari, M.Cs."
        ),
        CourseInfo(
            kode = "TI504",
            nama = "Kecerdasan Buatan",
            kelas = "Kelas C",
            jadwal = "Jumat, 08:00 - 10:30",
            ruang = "Ruang F2.102",
            namaDosen = "Budi Santoso, M.T."
        )
    )

    val initialUsers = listOf(
        UserModel(
            id = "u-mhs-1",
            nama = "Zain Devalldino",
            nomorInduk = "20240140260",
            email = "zain.devalldino@student.umy.ac.id",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi"
        ),
        UserModel(
            id = "u-mhs-2",
            nama = "Nadia Putri Rahmawati",
            nomorInduk = "20240140218",
            email = "nadia.putri@student.umy.ac.id",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi"
        ),
        UserModel(
            id = "u-mhs-3",
            nama = "Raka Pratama",
            nomorInduk = "20240140195",
            email = "raka.pratama@student.umy.ac.id",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi",
            isActive = false
        ),
        UserModel(
            id = "u-dsn-1",
            nama = "Ir. Hendra Wijaya, M.Kom.",
            nomorInduk = "0514088502",
            email = "hendra.wijaya@umy.ac.id",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            mataKuliahDiampu = listOf(
                "TI501 · Pengembangan Aplikasi Mobile (Kelas B)",
                "TI502 · Rekayasa Perangkat Lunak (Kelas A)"
            )
        ),
        UserModel(
            id = "u-dsn-2",
            nama = "Dr. Ratna Sari, M.Cs.",
            nomorInduk = "0521038201",
            email = "ratna.sari@umy.ac.id",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            mataKuliahDiampu = listOf(
                "TI503 · Jaringan Komputer (Kelas B)"
            )
        ),
        UserModel(
            id = "u-dsn-3",
            nama = "Budi Santoso, M.T.",
            nomorInduk = "0509118804",
            email = "budi.santoso@umy.ac.id",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            mataKuliahDiampu = listOf(
                "TI504 · Kecerdasan Buatan (Kelas C)"
            )
        ),
        UserModel(
            id = "u-adm-1",
            nama = "Fajar Kurniawan",
            nomorInduk = "ADM-TI-001",
            email = "admin.ti@umy.ac.id",
            role = UserRole.ADMIN,
            prodi = "Tata Usaha Prodi TI"
        )
    )

    val initialBroadcasts = listOf(
        BroadcastMessage(
            id = "bc-1",
            judul = "Perubahan Ruang Kuliah Pertemuan Minggu ke-10",
            isi = "Assalamu'alaikum teman-teman Kelas B. Untuk pertemuan besok Selasa, ruang kuliah dipindahkan sementara dari Lab TI-02 ke Lab TI-04 karena ada agenda pemeliharaan perangkat. Mohon membawa laptop masing-masing dengan Android Studio sudah siap digunakan.",
            kodeMatkul = "TI501",
            namaMatkul = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            dosenId = "u-dsn-1",
            waktuKirim = "Hari ini, 09:15",
            kategori = BroadcastCategory.JADWAL,
            infoTambahan = "Selasa, 08:40 WIB · Pindah ke Lab TI-04",
            isPinned = true,
            isRead = false
        ),
        BroadcastMessage(
            id = "bc-2",
            judul = "Batas Pengumpulan Progres UI & Update README GitHub",
            isi = "Diingatkan kembali untuk seluruh peserta mata kuliah PAM agar mendorong progres tampilan antarmuka (UI) serta memperbarui dokumentasi progress mingguan di README repositori masing-masing paling lambat Minggu pukul 23.59 WIB. Pastikan pesan commit rapi dan jelas.",
            kodeMatkul = "TI501",
            namaMatkul = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            dosenId = "u-dsn-1",
            waktuKirim = "Kemarin, 16:40",
            kategori = BroadcastCategory.TUGAS,
            infoTambahan = "Tenggat: Minggu, 29 Nov 2026 · 23:59 WIB",
            isPinned = false,
            isRead = false
        ),
        BroadcastMessage(
            id = "bc-3",
            judul = "Kuis Evaluasi Materi Subnetting & Routing Statis",
            isi = "Minggu depan pada 30 menit pertama perkuliahan akan diadakan kuis tertulis mengenai perhitungan subnetting VLSM dan konfigurasi routing statis. Sifat kuis closed book, silakan pelajari kembali modul pertemuan 6 sampai 8.",
            kodeMatkul = "TI503",
            namaMatkul = "Jaringan Komputer",
            kelas = "Kelas B",
            namaDosen = "Dr. Ratna Sari, M.Cs.",
            dosenId = "u-dsn-2",
            waktuKirim = "Kemarin, 11:20",
            kategori = BroadcastCategory.PENTING,
            infoTambahan = "Kamis, 09:30 WIB · Lab Jaringan (Closed Book)",
            isPinned = true,
            isRead = false
        ),
        BroadcastMessage(
            id = "bc-4",
            judul = "Pembagian Kelompok Presentasi Studi Kasus UML",
            isi = "Daftar pembagian kelompok dan topik studi kasus untuk presentasi pekan depan sudah diperbarui. Masing-masing kelompok diminta menyiapkan diagram Use Case, Activity, dan Class Diagram sebelum sesi asistensi hari Rabu.",
            kodeMatkul = "TI502",
            namaMatkul = "Rekayasa Perangkat Lunak",
            kelas = "Kelas A",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            dosenId = "u-dsn-1",
            waktuKirim = "24 Nov, 14:05",
            kategori = BroadcastCategory.PENGUMUMAN,
            infoTambahan = "Asistensi: Rabu, 13:00 WIB · Ruang E6.204",
            isPinned = false,
            isRead = true
        ),
        BroadcastMessage(
            id = "bc-5",
            judul = "Kuliah Tamu Praktisi Industri: Penerapan LLM di Pendidikan",
            isi = "Pertemuan hari Jumat pekan ini akan diisi kuliah tamu bersama praktisi rekayasa AI. Kehadiran tetap dihitung sebagai presensi reguler. Silakan hadir 10 menit sebelum sesi dimulai.",
            kodeMatkul = "TI504",
            namaMatkul = "Kecerdasan Buatan",
            kelas = "Kelas C",
            namaDosen = "Budi Santoso, M.T.",
            dosenId = "u-dsn-3",
            waktuKirim = "22 Nov, 08:30",
            kategori = BroadcastCategory.PENGUMUMAN,
            infoTambahan = "Jumat, 08:00 WIB · Ruang F2.102",
            isPinned = false,
            isRead = true
        )
    )
}
