package com.example.projectpam.model.domain

/**
 * Entitas domain mata kuliah selaras Tabel MataKuliah pada Kamus Data SRS.
 */
data class CourseInfo(
    val idMk: String,
    val kode: String,
    val nama: String,
    val kelas: String,
    val idDosen: String,
    val namaDosen: String,
    val jadwal: String,
    val ruang: String,
    val semester: String
)

/**
 * Entitas domain relasi pengambilan mata kuliah mahasiswa (Tabel KRS pada Kamus Data SRS).
 */
data class KrsEntry(
    val idKrs: String,
    val idMahasiswa: String,
    val idMk: String,
    val semester: String,
    val kelas: String = "",
    val namaMahasiswa: String = "",
    val namaMk: String = ""
)
