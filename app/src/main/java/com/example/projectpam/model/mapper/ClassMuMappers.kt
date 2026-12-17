package com.example.projectpam.model.mapper

import com.example.projectpam.model.local.room.InfoPengumumanEntity
import com.example.projectpam.model.local.room.KrsEntity
import com.example.projectpam.model.local.room.MataKuliahEntity
import com.example.projectpam.model.local.room.UserEntity
import com.example.projectpam.api.dto.BroadcastDto
import com.example.projectpam.api.dto.CourseDto
import com.example.projectpam.api.dto.KrsDto
import com.example.projectpam.api.dto.UserDto
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.utils.ClassMuUtils

/**
 * Mapper Lapisan Data <-> Lapisan Domain (Room Entity, Retrofit DTO, Domain Model).
 */
fun UserModel.toEntity(): UserEntity = UserEntity(
    idUser = id,
    nomorInduk = nomorInduk,
    namaLengkap = nama,
    email = email,
    passwordHash = password,
    role = role.name,
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserEntity.toDomain(): UserModel = UserModel(
    id = idUser,
    nomorInduk = nomorInduk,
    nama = namaLengkap,
    email = email,
    password = passwordHash,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.MAHASISWA),
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserDto.toDomain(localPassword: String = ""): UserModel = UserModel(
    id = idUser,
    nomorInduk = nomorInduk,
    nama = namaLengkap,
    email = email,
    password = localPassword,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.MAHASISWA),
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserDto.toEntity(localPassword: String = ""): UserEntity = UserEntity(
    idUser = idUser,
    nomorInduk = nomorInduk,
    namaLengkap = namaLengkap,
    email = email,
    passwordHash = localPassword,
    role = role,
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun CourseInfo.toEntity(): MataKuliahEntity = MataKuliahEntity(
    idMk = idMk,
    kodeMk = kode,
    namaMk = nama,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    jadwal = jadwal,
    ruang = ruang,
    semester = semester
)

fun CourseDto.toEntity(): MataKuliahEntity = MataKuliahEntity(
    idMk = idMk,
    kodeMk = kodeMk,
    namaMk = namaMk,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    jadwal = jadwal,
    ruang = ruang,
    semester = semester
)

fun MataKuliahEntity.toDomain(): CourseInfo = CourseInfo(
    idMk = idMk,
    kode = kodeMk,
    nama = namaMk,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    jadwal = jadwal,
    ruang = ruang,
    semester = semester
)

fun KrsEntry.toEntity(): KrsEntity = KrsEntity(
    idKrs = idKrs,
    idMahasiswa = idMahasiswa,
    idMk = idMk,
    semester = semester,
    kelas = kelas,
    namaMahasiswa = namaMahasiswa,
    namaMk = namaMk
)

fun KrsDto.toEntity(): KrsEntity = KrsEntity(
    idKrs = idKrs,
    idMahasiswa = nim.ifBlank { idMahasiswa },
    idMk = kodeMk.ifBlank { idMk },
    semester = semester,
    kelas = kelas,
    namaMahasiswa = namaMahasiswa,
    namaMk = namaMk
)

fun KrsEntity.toDomain(): KrsEntry = KrsEntry(
    idKrs = idKrs,
    idMahasiswa = idMahasiswa,
    idMk = idMk,
    semester = semester,
    kelas = kelas,
    namaMahasiswa = namaMahasiswa,
    namaMk = namaMk
)

fun BroadcastMessage.toEntity(createdEpoch: Long): InfoPengumumanEntity = InfoPengumumanEntity(
    idPengumuman = id,
    idMk = idMk,
    kodeMk = kodeMatkul,
    namaMk = namaMatkul,
    kelas = kelas,
    idDosen = dosenId,
    namaDosen = namaDosen,
    judul = judul,
    isiPesan = isi,
    kategori = kategori.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    attachmentUri = attachmentUri,
    attachmentName = attachmentName,
    createdEpoch = createdEpoch
)

fun InfoPengumumanEntity.toDomain(
    readByUserIds: Set<String> = emptySet(),
    reactionsByUserId: Map<String, String> = emptyMap()
): BroadcastMessage = BroadcastMessage(
    id = idPengumuman,
    idMk = idMk,
    kodeMatkul = kodeMk,
    namaMatkul = namaMk,
    kelas = kelas,
    dosenId = idDosen,
    namaDosen = namaDosen,
    judul = judul,
    isi = isiPesan,
    kategori = runCatching { BroadcastCategory.valueOf(kategori) }.getOrDefault(BroadcastCategory.UMUM),
    createdAt = createdAt,
    updatedAt = updatedAt,
    attachmentUri = attachmentUri,
    attachmentName = attachmentName,
    readByUserIds = readByUserIds,
    reactionsByUserId = reactionsByUserId
)

fun BroadcastDto.toEntity(createdEpoch: Long): InfoPengumumanEntity = InfoPengumumanEntity(
    idPengumuman = idPengumuman,
    idMk = idMk,
    kodeMk = kodeMk,
    namaMk = namaMk,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    judul = judul,
    isiPesan = isiPesan,
    kategori = kategori,
    createdAt = ClassMuUtils.formatWibTimestamp(createdAt),
    updatedAt = updatedAt?.let { ClassMuUtils.formatWibTimestamp(it) },
    attachmentUri = attachmentUri,
    attachmentName = attachmentName,
    createdEpoch = ClassMuUtils.parseEpochMillis(createdAt, createdEpoch)
)
