package com.example.projectpam.model.local.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["nomor_induk"], unique = true),
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_user")
    val idUser: String,
    @ColumnInfo(name = "nomor_induk")
    val nomorInduk: String,
    @ColumnInfo(name = "nama_lengkap")
    val namaLengkap: String,
    @ColumnInfo(name = "email")
    val email: String,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String,
    @ColumnInfo(name = "role")
    val role: String,
    @ColumnInfo(name = "prodi")
    val prodi: String,
    @ColumnInfo(name = "fcm_token")
    val fcmToken: String? = null,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "created_at")
    val createdAt: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String
)

@Entity(
    tableName = "mata_kuliah",
    indices = [Index(value = ["kode_mk"], unique = true)]
)
data class MataKuliahEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_mk")
    val idMk: String,
    @ColumnInfo(name = "kode_mk")
    val kodeMk: String,
    @ColumnInfo(name = "nama_mk")
    val namaMk: String,
    @ColumnInfo(name = "kelas")
    val kelas: String,
    @ColumnInfo(name = "id_dosen")
    val idDosen: String,
    @ColumnInfo(name = "nama_dosen")
    val namaDosen: String,
    @ColumnInfo(name = "jadwal")
    val jadwal: String,
    @ColumnInfo(name = "ruang")
    val ruang: String,
    @ColumnInfo(name = "semester")
    val semester: String
)

@Entity(
    tableName = "krs",
    indices = [
        Index(value = ["id_mahasiswa"]),
        Index(value = ["id_mk"])
    ]
)
data class KrsEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_krs")
    val idKrs: String,
    @ColumnInfo(name = "id_mahasiswa")
    val idMahasiswa: String,
    @ColumnInfo(name = "id_mk")
    val idMk: String,
    @ColumnInfo(name = "semester")
    val semester: String,
    @ColumnInfo(name = "kelas")
    val kelas: String = "",
    @ColumnInfo(name = "nama_mahasiswa")
    val namaMahasiswa: String = "",
    @ColumnInfo(name = "nama_mk")
    val namaMk: String = ""
)

@Entity(
    tableName = "info_pengumuman",
    indices = [
        Index(value = ["id_mk"]),
        Index(value = ["id_dosen"])
    ]
)
data class InfoPengumumanEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_pengumuman")
    val idPengumuman: String,
    @ColumnInfo(name = "id_mk")
    val idMk: String,
    @ColumnInfo(name = "kode_mk")
    val kodeMk: String,
    @ColumnInfo(name = "nama_mk")
    val namaMk: String,
    @ColumnInfo(name = "kelas")
    val kelas: String,
    @ColumnInfo(name = "id_dosen")
    val idDosen: String,
    @ColumnInfo(name = "nama_dosen")
    val namaDosen: String,
    @ColumnInfo(name = "judul")
    val judul: String,
    @ColumnInfo(name = "isi_pesan")
    val isiPesan: String,
    @ColumnInfo(name = "kategori")
    val kategori: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String? = null,
    @ColumnInfo(name = "attachment_uri")
    val attachmentUri: String? = null,
    @ColumnInfo(name = "attachment_name")
    val attachmentName: String? = null,
    @ColumnInfo(name = "created_epoch")
    val createdEpoch: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "detail_broadcast",
    foreignKeys = [
        ForeignKey(
            entity = InfoPengumumanEntity::class,
            parentColumns = ["id_pengumuman"],
            childColumns = ["id_pengumuman"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_pengumuman", "id_mahasiswa"], unique = true),
        Index(value = ["id_mahasiswa"])
    ]
)
data class DetailBroadcastEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_detail")
    val idDetail: String,
    @ColumnInfo(name = "id_pengumuman")
    val idPengumuman: String,
    @ColumnInfo(name = "id_mahasiswa")
    val idMahasiswa: String,
    @ColumnInfo(name = "is_read")
    val isRead: Boolean = false,
    @ColumnInfo(name = "read_at")
    val readAt: String? = null,
    @ColumnInfo(name = "reaction")
    val reaction: String? = null
)
