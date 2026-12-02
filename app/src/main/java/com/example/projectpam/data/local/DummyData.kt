package com.example.projectpam.data.local

import com.example.projectpam.data.model.BroadcastCategory
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.CourseInfo
import com.example.projectpam.data.model.KrsEntry
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole

object DummyData {

    val initialUsers = listOf(
        UserModel(
            id = "u-mhs-1",
            nomorInduk = "20240140260",
            nama = "Dev Alldino Zain",
            email = "zain.devalldino@student.umy.ac.id",
            password = "mahasiswa123",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi",
            isActive = true,
            createdAt = "01 Sep 2026, 08:00 WIB",
            updatedAt = "01 Sep 2026, 08:00 WIB"
        ),
        UserModel(
            id = "u-mhs-2",
            nomorInduk = "20240140218",
            nama = "Nadia Putri Rahmawati",
            email = "nadia.putri@student.umy.ac.id",
            password = "mahasiswa123",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi",
            isActive = true,
            createdAt = "01 Sep 2026, 08:05 WIB",
            updatedAt = "01 Sep 2026, 08:05 WIB"
        ),
        UserModel(
            id = "u-mhs-3",
            nomorInduk = "20240140195",
            nama = "Raka Pratama",
            email = "raka.pratama@student.umy.ac.id",
            password = "mahasiswa123",
            role = UserRole.MAHASISWA,
            prodi = "Teknologi Informasi",
            isActive = false,
            createdAt = "01 Sep 2026, 08:10 WIB",
            updatedAt = "15 Nov 2026, 10:15 WIB"
        ),
        UserModel(
            id = "u-dsn-1",
            nomorInduk = "0514088502",
            nama = "Ir. Hendra Wijaya, M.Kom.",
            email = "hendra.wijaya@umy.ac.id",
            password = "dosen123",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            isActive = true,
            createdAt = "25 Agu 2026, 09:00 WIB",
            updatedAt = "25 Agu 2026, 09:00 WIB"
        ),
        UserModel(
            id = "u-dsn-2",
            nomorInduk = "0521038201",
            nama = "Dr. Ratna Sari, M.Cs.",
            email = "ratna.sari@umy.ac.id",
            password = "dosen123",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            isActive = true,
            createdAt = "25 Agu 2026, 09:15 WIB",
            updatedAt = "25 Agu 2026, 09:15 WIB"
        ),
        UserModel(
            id = "u-dsn-3",
            nomorInduk = "0509118804",
            nama = "Budi Santoso, M.T.",
            email = "budi.santoso@umy.ac.id",
            password = "dosen123",
            role = UserRole.DOSEN,
            prodi = "Teknologi Informasi",
            isActive = true,
            createdAt = "25 Agu 2026, 09:20 WIB",
            updatedAt = "25 Agu 2026, 09:20 WIB"
        ),
        UserModel(
            id = "u-adm-1",
            nomorInduk = "ADM-TI-001",
            nama = "Fajar Kurniawan",
            email = "admin.ti@umy.ac.id",
            password = "admin123",
            role = UserRole.ADMIN,
            prodi = "Tata Usaha Prodi TI",
            isActive = true,
            createdAt = "20 Agu 2026, 08:00 WIB",
            updatedAt = "20 Agu 2026, 08:00 WIB"
        )
    )

    val initialCourses = listOf(
        CourseInfo(
            idMk = "mk-1",
            kode = "TI501-B",
            nama = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            idDosen = "u-dsn-1",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            jadwal = "Selasa, 08:40 - 11:10 WIB",
            ruang = "Lab TI-02",
            semester = "2026/2027 Ganjil"
        ),
        CourseInfo(
            idMk = "mk-2",
            kode = "TI502-A",
            nama = "Rekayasa Perangkat Lunak",
            kelas = "Kelas A",
            idDosen = "u-dsn-1",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            jadwal = "Rabu, 13:00 - 15:30 WIB",
            ruang = "Ruang E6.204",
            semester = "2026/2027 Ganjil"
        ),
        CourseInfo(
            idMk = "mk-3",
            kode = "TI503-B",
            nama = "Jaringan Komputer",
            kelas = "Kelas B",
            idDosen = "u-dsn-2",
            namaDosen = "Dr. Ratna Sari, M.Cs.",
            jadwal = "Kamis, 09:30 - 12:00 WIB",
            ruang = "Lab Jaringan",
            semester = "2026/2027 Ganjil"
        ),
        CourseInfo(
            idMk = "mk-4",
            kode = "TI504-C",
            nama = "Kecerdasan Buatan",
            kelas = "Kelas C",
            idDosen = "u-dsn-3",
            namaDosen = "Budi Santoso, M.T.",
            jadwal = "Jumat, 08:00 - 10:30 WIB",
            ruang = "Ruang F2.102",
            semester = "2026/2027 Ganjil"
        )
    )

    val initialKrs = listOf(
        KrsEntry("krs-1", "u-mhs-1", "mk-1", "2026/2027 Ganjil"),
        KrsEntry("krs-2", "u-mhs-1", "mk-2", "2026/2027 Ganjil"),
        KrsEntry("krs-3", "u-mhs-1", "mk-3", "2026/2027 Ganjil"),
        KrsEntry("krs-4", "u-mhs-1", "mk-4", "2026/2027 Ganjil"),
        KrsEntry("krs-5", "u-mhs-2", "mk-1", "2026/2027 Ganjil"),
        KrsEntry("krs-6", "u-mhs-2", "mk-3", "2026/2027 Ganjil")
    )

    val initialBroadcasts = listOf(
        BroadcastMessage(
            id = "bc-1",
            idMk = "mk-1",
            kodeMatkul = "TI501-B",
            namaMatkul = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            dosenId = "u-dsn-1",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            judul = "Perpindahan Ruang Kuliah Pertemuan Minggu ke-10",
            isi = "Assalamu'alaikum teman-teman Kelas B. Untuk pertemuan besok Selasa pukul 08:40 WIB, ruang kuliah dipindahkan sementara dari Lab TI-02 ke Lab TI-04 karena ada pemeliharaan perangkat. Mohon membawa laptop dengan Android Studio sudah siap digunakan.",
            kategori = BroadcastCategory.RUANGAN,
            createdAt = "02 Des 2026, 09:15 WIB",
            updatedAt = null,
            readByUserIds = emptySet()
        ),
        BroadcastMessage(
            id = "bc-2",
            idMk = "mk-1",
            kodeMatkul = "TI501-B",
            namaMatkul = "Pengembangan Aplikasi Mobile",
            kelas = "Kelas B",
            dosenId = "u-dsn-1",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            judul = "Batas Pengumpulan Progres Mingguan & Kesesuaian SRS",
            isi = "Diingatkan kembali untuk seluruh peserta mata kuliah PAM agar menyesuaikan implementasi Jetpack Compose dengan dokumen SRS masing-masing serta memperbarui catatan progress mingguan di README repositori GitHub sebelum tenggat hari Minggu pukul 23:59 WIB.",
            kategori = BroadcastCategory.TUGAS,
            createdAt = "01 Des 2026, 16:40 WIB",
            updatedAt = "01 Des 2026, 17:05 WIB",
            readByUserIds = emptySet()
        ),
        BroadcastMessage(
            id = "bc-3",
            idMk = "mk-3",
            kodeMatkul = "TI503-B",
            namaMatkul = "Jaringan Komputer",
            kelas = "Kelas B",
            dosenId = "u-dsn-2",
            namaDosen = "Dr. Ratna Sari, M.Cs.",
            judul = "Jadwal Pengganti Praktikum Subnetting & Routing Statis",
            isi = "Pertemuan praktikum hari Kamis dimajukan menjadi pukul 08:30 WIB di Lab Jaringan. Pada 30 menit pertama akan dilaksanakan kuis singkat closed book mengenai subnetting VLSM. Silakan pelajari kembali modul pertemuan 6 sampai 8.",
            kategori = BroadcastCategory.JADWAL,
            createdAt = "30 Nov 2026, 11:20 WIB",
            updatedAt = null,
            readByUserIds = emptySet()
        ),
        BroadcastMessage(
            id = "bc-4",
            idMk = "mk-2",
            kodeMatkul = "TI502-A",
            namaMatkul = "Rekayasa Perangkat Lunak",
            kelas = "Kelas A",
            dosenId = "u-dsn-1",
            namaDosen = "Ir. Hendra Wijaya, M.Kom.",
            judul = "Pembagian Kelompok Presentasi Studi Kasus UML",
            isi = "Daftar pembagian kelompok dan topik studi kasus untuk presentasi pekan depan sudah diperbarui. Setiap kelompok diminta menyiapkan Use Case, Activity Diagram, dan ERD sebelum sesi asistensi hari Rabu di Ruang E6.204.",
            kategori = BroadcastCategory.UMUM,
            createdAt = "28 Nov 2026, 14:05 WIB",
            updatedAt = null,
            readByUserIds = setOf("u-mhs-1")
        ),
        BroadcastMessage(
            id = "bc-5",
            idMk = "mk-4",
            kodeMatkul = "TI504-C",
            namaMatkul = "Kecerdasan Buatan",
            kelas = "Kelas C",
            dosenId = "u-dsn-3",
            namaDosen = "Budi Santoso, M.T.",
            judul = "Kuliah Tamu Praktisi: Penerapan AI di Bidang Pendidikan",
            isi = "Pertemuan hari Jumat pekan ini akan diisi sesi kuliah tamu bersama praktisi industri. Kehadiran tetap dihitung sebagai presensi reguler, silakan hadir 10 menit sebelum sesi dimulai di Ruang F2.102.",
            kategori = BroadcastCategory.UMUM,
            createdAt = "26 Nov 2026, 08:30 WIB",
            updatedAt = null,
            readByUserIds = setOf("u-mhs-1")
        )
    )
}
