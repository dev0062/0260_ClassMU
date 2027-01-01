package com.example.projectpam.model.usecase

import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.domain.BroadcastActionResult
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.SessionState
import com.example.projectpam.model.domain.UserDeleteResult
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.model.repository.SessionRepository
import com.example.projectpam.model.usecase.admin.AddUserUseCase
import com.example.projectpam.model.usecase.admin.DeleteUserUseCase
import com.example.projectpam.model.usecase.admin.ResetUserPasswordUseCase
import com.example.projectpam.model.usecase.admin.ToggleUserStatusUseCase
import com.example.projectpam.model.usecase.admin.UpdateUserUseCase
import com.example.projectpam.model.usecase.auth.LoginUseCase
import com.example.projectpam.model.usecase.auth.LogoutUseCase
import com.example.projectpam.model.usecase.auth.UpdatePushNotificationsUseCase
import com.example.projectpam.model.usecase.auth.UpdateThemeModeUseCase
import com.example.projectpam.model.usecase.dosen.CreateBroadcastUseCase
import com.example.projectpam.model.usecase.dosen.DeleteBroadcastUseCase
import com.example.projectpam.model.usecase.dosen.GetTaughtCoursesUseCase
import com.example.projectpam.model.usecase.mahasiswa.GetEnrolledCoursesUseCase
import com.example.projectpam.model.usecase.mahasiswa.GetMahasiswaFeedUseCase
import com.example.projectpam.model.usecase.mahasiswa.ToggleBroadcastReactionUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit test Lapisan Domain (Pure Kotlin, tanpa Android/Room/Retrofit)
 * untuk memverifikasi aturan bisnis SRS: REQ-AUTH, REQ-ADM, REQ-DSN, REQ-MHS.
 */
class ClassMuDomainUseCaseTest {

    private lateinit var fakeRepo: FakeClassMuRepository
    private lateinit var fakeSession: FakeSessionRepository

    private val adminUser = UserModel(
        id = "u-adm-1",
        nomorInduk = "ADM001",
        nama = "Admin Akademik",
        email = "admin@umy.ac.id",
        password = "admin123",
        role = UserRole.ADMIN,
        prodi = "Teknologi Informasi",
        isActive = true,
        createdAt = "01 Sep 2026, 08:00 WIB",
        updatedAt = "01 Sep 2026, 08:00 WIB"
    )

    private val dosenUser = UserModel(
        id = "u-dsn-1",
        nomorInduk = "0512038901",
        nama = "Dr. Budi Santoso",
        email = "budi@mail.umy.ac.id",
        password = "dosen123",
        role = UserRole.DOSEN,
        prodi = "Teknologi Informasi",
        isActive = true,
        createdAt = "01 Sep 2026, 08:00 WIB",
        updatedAt = "01 Sep 2026, 08:00 WIB"
    )

    private val mahasiswaUser = UserModel(
        id = "u-mhs-1",
        nomorInduk = "20240140260",
        nama = "Dev Alldino Zain",
        email = "zain.ft24@mail.umy.ac.id",
        password = "mahasiswa123",
        role = UserRole.MAHASISWA,
        prodi = "Teknologi Informasi",
        isActive = true,
        createdAt = "01 Sep 2026, 08:00 WIB",
        updatedAt = "01 Sep 2026, 08:00 WIB"
    )

    private val inactiveUser = mahasiswaUser.copy(
        id = "u-mhs-off",
        nomorInduk = "20240140999",
        email = "nonaktif.ft24@mail.umy.ac.id",
        isActive = false
    )

    private val coursePam = CourseInfo(
        idMk = "mk-pam",
        kode = "TI501",
        nama = "Pengembangan Aplikasi Mobile",
        kelas = "A",
        idDosen = dosenUser.id,
        namaDosen = dosenUser.nama,
        jadwal = "Senin, 08:00",
        ruang = "Lab Mobile",
        semester = "Ganjil 2026/2027"
    )

    private val courseOther = CourseInfo(
        idMk = "mk-ai",
        kode = "TI502",
        nama = "Kecerdasan Buatan",
        kelas = "B",
        idDosen = "u-dsn-other",
        namaDosen = "Dosen Lain",
        jadwal = "Selasa, 10:00",
        ruang = "R.302",
        semester = "Ganjil 2026/2027"
    )

    @Before
    fun setUp() {
        fakeRepo = FakeClassMuRepository(
            initialUsers = listOf(adminUser, dosenUser, mahasiswaUser, inactiveUser),
            initialCourses = listOf(coursePam, courseOther),
            initialKrs = listOf(KrsEntry("krs-1", mahasiswaUser.id, coursePam.idMk, "Ganjil 2026/2027"))
        )
        fakeSession = FakeSessionRepository()
    }

    @Test
    fun `REQ-AUTH-2 login menolak kolom kosong`() = runBlocking {
        val useCase = LoginUseCase(fakeRepo, fakeSession)
        val result = useCase("   ", "")
        assertEquals(AuthResult.EmptyFields, result)
        assertNull(fakeSession.state.value.loggedInUserId)
    }

    @Test
    fun `REQ-AUTH-4 login menolak akun nonaktif dan kredensial salah`() = runBlocking {
        val useCase = LoginUseCase(fakeRepo, fakeSession)
        assertEquals(AuthResult.InvalidCredentials, useCase("20240140260", "salah"))
        assertEquals(AuthResult.AccountInactive, useCase(inactiveUser.nomorInduk, inactiveUser.password))
    }

    @Test
    fun `REQ-AUTH-3 dan REQ-AUTH-5 login menyimpan sesi dan logout menghapus sesi`() = runBlocking {
        val login = LoginUseCase(fakeRepo, fakeSession)
        val logout = LogoutUseCase(fakeSession)

        val result = login(mahasiswaUser.nomorInduk, mahasiswaUser.password)
        assertTrue(result is AuthResult.Success)
        assertEquals(mahasiswaUser.id, fakeSession.state.value.loggedInUserId)

        logout()
        assertNull(fakeSession.state.value.loggedInUserId)
        assertNull(fakeSession.state.value.authToken)

        val updatePush = UpdatePushNotificationsUseCase(fakeSession, fakeRepo)
        assertTrue(fakeSession.state.value.notificationsEnabled)
        updatePush(false, mahasiswaUser, listOf(coursePam), "tok")
        assertFalse(fakeSession.state.value.notificationsEnabled)
        updatePush(true, mahasiswaUser, listOf(coursePam), "tok")
        assertTrue(fakeSession.state.value.notificationsEnabled)

        val updateTheme = UpdateThemeModeUseCase(fakeSession)
        assertEquals(AppThemeMode.SYSTEM, fakeSession.state.value.themeMode)
        updateTheme(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, fakeSession.state.value.themeMode)
        updateTheme(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, fakeSession.state.value.themeMode)
    }

    @Test
    fun `REQ-ADM-3 tambah user memvalidasi duplikat NIM dan email serta password kuat minimal 8 karakter`() = runBlocking {
        val addUser = AddUserUseCase(fakeRepo)

        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Baru", "2024001", "baru@umy.ac.id", "lemah123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Rizky 123", "20240140778", "rizky.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Rizky Pratama", "2024ABC0778", "rizky.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.DuplicateIdentifier,
            addUser("Duplikat", mahasiswaUser.nomorInduk, "unik.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.DuplicateEmail,
            addUser("Duplikat", "20240140777", mahasiswaUser.email, "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        // QA negative hardening: all-zeros NIM, space in password, double-dot email, newline in name
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Budi\nSantoso", "20240140779", "budi.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Budi Santoso", "00000000000", "budi.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Budi Santoso", "20240140779", "budi..s.ft24@mail.umy.ac.id", "Rahasia123", UserRole.MAHASISWA, "TI", true)
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser("Budi Santoso", "20240140779", "budi.ft24@mail.umy.ac.id", "Ab1     c", UserRole.MAHASISWA, "TI", true)
        )
    }

    @Test
    fun `QA multi-MK dosen memvalidasi semester aktif dan format kelas pada tambah maupun edit user`() = runBlocking {
        val addUser = AddUserUseCase(fakeRepo)
        val updateUser = UpdateUserUseCase(fakeRepo)

        // Tolak MK semester Genap (4) pada periode Ganjil
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser(
                nama = "Dr. Asroni",
                nomorInduk = "0512038999",
                email = "asroni.qa@mail.umy.ac.id",
                password = "Password123",
                role = UserRole.DOSEN,
                prodi = "TI",
                isActive = true,
                courseAssignments = listOf(
                    CourseAssignmentInput(kodeMk = "QA501", namaMk = "PAM", semester = "5", kelas = "A,B"),
                    CourseAssignmentInput(kodeMk = "QA402", namaMk = "RPL", semester = "4", kelas = "C")
                )
            )
        )
        // Tolak MK dosen tanpa kelas atau format kelas tidak valid
        assertEquals(
            UserSaveResult.InvalidInput,
            addUser(
                nama = "Dr. Asroni",
                nomorInduk = "0512038999",
                email = "asroni.qa@mail.umy.ac.id",
                password = "Password123",
                role = UserRole.DOSEN,
                prodi = "TI",
                isActive = true,
                courseAssignments = listOf(
                    CourseAssignmentInput(kodeMk = "QA501", namaMk = "PAM", semester = "5", kelas = "")
                )
            )
        )
        // Terima multi-MK dosen valid dengan kelas berbeda per MK
        val addOk = addUser(
            nama = "Dr. Asroni",
            nomorInduk = "0512038999",
            email = "asroni.qa@mail.umy.ac.id",
            password = "Password123",
            role = UserRole.DOSEN,
            prodi = "TI",
            isActive = true,
            courseAssignments = listOf(
                CourseAssignmentInput(kodeMk = "QA501", namaMk = "PAM", semester = "5", kelas = "A,B"),
                CourseAssignmentInput(kodeMk = "QA303", namaMk = "IBD", semester = "3", kelas = "C,D")
            )
        )
        assertTrue(addOk is UserSaveResult.Success)

        // UpdateUserUseCase tolak kelas kosong atau semester tidak aktif, tapi terima multi-MK valid & list kosong
        assertEquals(
            UserSaveResult.InvalidInput,
            updateUser(
                userId = dosenUser.id,
                nama = dosenUser.nama,
                nomorInduk = dosenUser.nomorInduk,
                email = dosenUser.email,
                role = UserRole.DOSEN,
                prodi = dosenUser.prodi,
                isActive = true,
                courseAssignments = listOf(
                    CourseAssignmentInput(kodeMk = "TI501", namaMk = "PAM", semester = "5", kelas = "")
                )
            )
        )
        assertEquals(
            UserSaveResult.InvalidInput,
            updateUser(
                userId = dosenUser.id,
                nama = dosenUser.nama,
                nomorInduk = dosenUser.nomorInduk,
                email = dosenUser.email,
                role = UserRole.DOSEN,
                prodi = dosenUser.prodi,
                isActive = true,
                courseAssignments = listOf(
                    CourseAssignmentInput(kodeMk = "TI402", namaMk = "MK Genap", semester = "2", kelas = "A")
                )
            )
        )
        val editOk = updateUser(
            userId = dosenUser.id,
            nama = dosenUser.nama,
            nomorInduk = dosenUser.nomorInduk,
            email = dosenUser.email,
            role = UserRole.DOSEN,
            prodi = dosenUser.prodi,
            isActive = true,
            courseAssignments = listOf(
                CourseAssignmentInput(kodeMk = "TI501", namaMk = "PAM", semester = "5", kelas = "A,E")
            )
        )
        assertTrue(editOk is UserSaveResult.Success)
    }

    @Test
    fun `REQ-ADM-4 dan REQ-ADM-5 admin tidak bisa hapus atau nonaktifkan akun sendiri`() = runBlocking {
        val deleteUser = DeleteUserUseCase(fakeRepo)
        val toggleStatus = ToggleUserStatusUseCase(fakeRepo)
        val resetPass = ResetUserPasswordUseCase(fakeRepo)

        assertEquals(UserDeleteResult.CannotDeleteSelf, deleteUser(adminUser, adminUser.id))
        assertNull(toggleStatus(adminUser, adminUser.id))
        assertEquals(UserDeleteResult.Unauthorized, deleteUser(mahasiswaUser, dosenUser.id))
        assertEquals(UserDeleteResult.Success, deleteUser(adminUser, inactiveUser.id))
        assertEquals(UserDeleteResult.HasRelatedData, deleteUser(adminUser, dosenUser.id))
        assertEquals(UserDeleteResult.CannotDeleteMahasiswa, deleteUser(adminUser, mahasiswaUser.id))
        assertFalse(resetPass(adminUser, dosenUser.id, "lemah123"))
        assertTrue(resetPass(adminUser, dosenUser.id, "Password123"))
    }

    @Test
    fun `REQ-DSN-1 dan REQ-DSN-2 validasi role dosen, ownership MK, serta batas 100 dan 1000 karakter`() = runBlocking {
        val createBroadcast = CreateBroadcastUseCase(fakeRepo)
        val getTaught = GetTaughtCoursesUseCase()

        assertEquals(listOf(coursePam), getTaught(dosenUser, listOf(coursePam, courseOther)))
        assertEquals(
            BroadcastActionResult.UnauthorizedRole,
            createBroadcast(adminUser, coursePam, BroadcastCategory.UMUM, "Judul", "Isi")
        )
        assertEquals(
            BroadcastActionResult.AccountInactive,
            createBroadcast(dosenUser.copy(isActive = false), coursePam, BroadcastCategory.UMUM, "Judul", "Isi")
        )
        val deleteBroadcast = DeleteBroadcastUseCase(fakeRepo)
        assertEquals(
            BroadcastActionResult.AccountInactive,
            deleteBroadcast(dosenUser.copy(isActive = false), "bc-1")
        )
        assertEquals(
            BroadcastActionResult.CourseNotTaughtByDosen,
            createBroadcast(dosenUser, courseOther, BroadcastCategory.JADWAL, "Judul", "Isi")
        )
        assertEquals(
            BroadcastActionResult.TitleTooLong,
            createBroadcast(dosenUser, coursePam, BroadcastCategory.TUGAS, "A".repeat(101), "Isi valid")
        )
        assertEquals(
            BroadcastActionResult.BodyTooLong,
            createBroadcast(dosenUser, coursePam, BroadcastCategory.RUANGAN, "Judul valid", "B".repeat(1001))
        )

        val ok = createBroadcast(dosenUser, coursePam, BroadcastCategory.JADWAL, "Perubahan Ruang", "Pindah ke Lab 2")
        assertTrue(ok is BroadcastActionResult.Success)
        assertEquals(
            BroadcastActionResult.InvalidClass,
            createBroadcast(dosenUser, coursePam, BroadcastCategory.JADWAL, "Judul", "Isi", targetKelas = "ALL")
        )
        assertEquals(
            BroadcastActionResult.InvalidClass,
            createBroadcast(dosenUser, coursePam, BroadcastCategory.JADWAL, "Judul", "Isi", targetKelas = "C")
        )
        val genapCourse = coursePam.copy(idMk = "mk-genap", kode = "TI402", semester = "4")
        assertEquals(listOf(coursePam), getTaught(dosenUser, listOf(coursePam, genapCourse, courseOther)))
        assertEquals(
            BroadcastActionResult.InactiveSemesterTerm,
            createBroadcast(dosenUser, genapCourse, BroadcastCategory.JADWAL, "Judul", "Isi", targetKelas = "A")
        )
    }

    @Test
    fun `REQ-MHS-1 feed mahasiswa hanya menampilkan pengumuman dari mata kuliah KRS`() {
        val enrolledUseCase = GetEnrolledCoursesUseCase()
        val feedUseCase = GetMahasiswaFeedUseCase(enrolledUseCase)

        val bcPam = BroadcastMessage(
            id = "bc-1", idMk = coursePam.idMk, kodeMatkul = coursePam.kode,
            namaMatkul = coursePam.nama, kelas = coursePam.kelas,
            dosenId = dosenUser.id, namaDosen = dosenUser.nama,
            judul = "Info PAM", isi = "Tugas Minggu 4",
            kategori = BroadcastCategory.TUGAS, createdAt = "11 Des 2026, 09:00 WIB"
        )
        val bcAi = bcPam.copy(id = "bc-2", idMk = courseOther.idMk, kodeMatkul = courseOther.kode)

        val feed = feedUseCase(
            currentUser = mahasiswaUser,
            allCourses = listOf(coursePam, courseOther),
            krsEntries = listOf(KrsEntry("krs-1", mahasiswaUser.id, coursePam.idMk, "Ganjil 2026/2027", kelas = "A")),
            allBroadcasts = listOf(
                bcPam,
                bcPam.copy(id = "bc-all", kelas = "ALL"),
                bcPam.copy(id = "bc-b", kelas = "B"),
                bcAi
            )
        )
        assertEquals(listOf("bc-1", "bc-all"), feed.map { it.id })
    }

    @Test
    fun `SRS v0_2 reaksi emoji 1-pilihan hanya menerima emoji terdaftar dan menghitung total akurat`() = runBlocking {
        val msg = BroadcastMessage(
            id = "bc-r1", idMk = coursePam.idMk, kodeMatkul = coursePam.kode,
            namaMatkul = coursePam.nama, kelas = coursePam.kelas,
            dosenId = dosenUser.id, namaDosen = dosenUser.nama,
            judul = "Info", isi = "Pesan",
            kategori = BroadcastCategory.RUANGAN, createdAt = "15 Des 2026, 09:00 WIB",
            attachmentUri = "content://media/photo/1",
            attachmentName = "lab.jpg",
            reactionsByUserId = mapOf("m1" to "👍", "m2" to "❤️", "m3" to "👍")
        )
        assertTrue(msg.hasAttachment)
        assertEquals(3, msg.totalReactions)
        assertEquals(2, msg.reactionCounts["👍"])
        assertEquals(1, msg.reactionCounts["❤️"])
        assertEquals("👍", msg.reactionFor("m1"))

        val toggleUseCase = ToggleBroadcastReactionUseCase(fakeRepo)
        toggleUseCase("bc-r1", mahasiswaUser.id, "INVALID_EMOJI")
        assertNull(fakeRepo.lastReactionEmoji)
        toggleUseCase("bc-r1", mahasiswaUser.id, "🙏")
        assertEquals("🙏", fakeRepo.lastReactionEmoji)
    }
}

private class FakeSessionRepository : SessionRepository {
    val state = MutableStateFlow(SessionState())
    override val sessionFlow: Flow<SessionState> = state

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        state.value = state.value.copy(hasCompletedOnboarding = completed)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        state.value = state.value.copy(notificationsEnabled = enabled)
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        state.value = state.value.copy(themeMode = mode)
    }

    override suspend fun saveUserSession(userId: String, token: String) {
        state.value = state.value.copy(loggedInUserId = userId, authToken = token)
    }

    override suspend fun clearUserSession() {
        state.value = state.value.copy(loggedInUserId = null, authToken = null)
    }
}

private class FakeClassMuRepository(
    initialUsers: List<UserModel>,
    initialCourses: List<CourseInfo>,
    initialKrs: List<KrsEntry>
) : ClassMuRepository {
    private val usersFlow = MutableStateFlow(initialUsers)
    private val coursesFlow = MutableStateFlow(initialCourses)
    private val krsFlow = MutableStateFlow(initialKrs)
    private val broadcastsFlow = MutableStateFlow<List<BroadcastMessage>>(emptyList())

    override fun observeUsers(): Flow<List<UserModel>> = usersFlow
    override fun observeCourses(): Flow<List<CourseInfo>> = coursesFlow
    override fun observeKrs(): Flow<List<KrsEntry>> = krsFlow
    override fun observeBroadcasts(): Flow<List<BroadcastMessage>> = broadcastsFlow

    override suspend fun getUserById(userId: String): UserModel? =
        usersFlow.value.firstOrNull { it.id == userId }

    override suspend fun authenticate(identifier: String, password: String): AuthResult {
        val user = usersFlow.value.firstOrNull {
            it.nomorInduk.equals(identifier, true) || it.email.equals(identifier, true)
        } ?: return AuthResult.InvalidCredentials
        if (user.password != password) return AuthResult.InvalidCredentials
        if (!user.isActive) return AuthResult.AccountInactive
        return AuthResult.Success(user, "token-${user.id}")
    }

    override suspend fun syncFromServerIfAvailable(
        bearerToken: String?,
        currentUser: UserModel?
    ): Boolean = false

    override suspend fun addUser(
        nama: String, nomorInduk: String, email: String, password: String,
        role: UserRole, prodi: String, isActive: Boolean, bearerToken: String?,
        kodeMk: String?, namaMk: String?, semester: String?, kelas: String?,
        courseAssignments: List<CourseAssignmentInput>
    ): UserSaveResult {
        if (usersFlow.value.any { it.nomorInduk.equals(nomorInduk, true) }) {
            return UserSaveResult.DuplicateIdentifier
        }
        if (usersFlow.value.any { it.email.equals(email, true) }) {
            return UserSaveResult.DuplicateEmail
        }
        val created = UserModel(
            id = "u-new-${usersFlow.value.size}", nomorInduk = nomorInduk, nama = nama,
            email = email, password = password, role = role, prodi = prodi,
            isActive = isActive, createdAt = "now", updatedAt = "now"
        )
        usersFlow.value = usersFlow.value + created
        return UserSaveResult.Success(created)
    }

    override suspend fun updateUser(
        userId: String, nama: String, nomorInduk: String, email: String,
        role: UserRole, prodi: String, isActive: Boolean, bearerToken: String?,
        courseAssignments: List<CourseAssignmentInput>?
    ): UserSaveResult {
        val existing = usersFlow.value.firstOrNull { it.id == userId } ?: return UserSaveResult.InvalidInput
        val updated = existing.copy(nama = nama, nomorInduk = nomorInduk, email = email, role = role, prodi = prodi, isActive = isActive)
        usersFlow.value = usersFlow.value.map { if (it.id == userId) updated else it }
        return UserSaveResult.Success(updated)
    }

    override suspend fun toggleUserActive(userId: String, bearerToken: String?): UserModel? {
        val target = usersFlow.value.firstOrNull { it.id == userId } ?: return null
        val toggled = target.copy(isActive = !target.isActive)
        usersFlow.value = usersFlow.value.map { if (it.id == userId) toggled else it }
        return toggled
    }

    override suspend fun resetUserPassword(userId: String, newPassword: String, bearerToken: String?): Boolean {
        if (usersFlow.value.none { it.id == userId }) return false
        usersFlow.value = usersFlow.value.map { if (it.id == userId) it.copy(password = newPassword) else it }
        return true
    }

    override suspend fun deleteUser(userId: String, bearerToken: String?): UserDeleteResult {
        val target = usersFlow.value.firstOrNull { it.id == userId } ?: return UserDeleteResult.Failed
        if (target.id == "u-mhs-1") return UserDeleteResult.CannotDeleteMahasiswa
        if (target.role == UserRole.DOSEN && coursesFlow.value.any { it.idDosen == userId }) {
            return UserDeleteResult.HasRelatedData
        }
        usersFlow.value = usersFlow.value.filterNot { it.id == userId }
        return UserDeleteResult.Success
    }

    override suspend fun createBroadcast(
        dosen: UserModel, course: CourseInfo, category: BroadcastCategory,
        judul: String, isi: String, targetKelas: String, attachmentUri: String?, attachmentName: String?, bearerToken: String?
    ): BroadcastMessage? {
        val msg = BroadcastMessage(
            id = "bc-${broadcastsFlow.value.size + 1}", idMk = course.idMk,
            kodeMatkul = course.kode, namaMatkul = course.nama, kelas = targetKelas,
            dosenId = dosen.id, namaDosen = dosen.nama, judul = judul, isi = isi,
            kategori = category, createdAt = "now",
            attachmentUri = attachmentUri, attachmentName = attachmentName
        )
        broadcastsFlow.value = broadcastsFlow.value + msg
        return msg
    }

    override suspend fun updateBroadcast(
        messageId: String, course: CourseInfo, category: BroadcastCategory,
        judul: String, isi: String, targetKelas: String, attachmentUri: String?, attachmentName: String?, bearerToken: String?
    ): BroadcastMessage? {
        val existing = broadcastsFlow.value.firstOrNull { it.id == messageId } ?: return null
        val updated = existing.copy(
            kelas = targetKelas, judul = judul, isi = isi, kategori = category,
            attachmentUri = attachmentUri, attachmentName = attachmentName, updatedAt = "now"
        )
        broadcastsFlow.value = broadcastsFlow.value.map { if (it.id == messageId) updated else it }
        return updated
    }

    override suspend fun deleteBroadcast(messageId: String, bearerToken: String?): Boolean {
        broadcastsFlow.value = broadcastsFlow.value.filterNot { it.id == messageId }
        return true
    }

    override suspend fun markBroadcastRead(messageId: String, userId: String, bearerToken: String?) = Unit
    override suspend fun markAllBroadcastsRead(
        userId: String,
        unreadMessageIds: List<String>,
        bearerToken: String?
    ) = Unit

    var lastReactionEmoji: String? = null

    override suspend fun toggleBroadcastReaction(
        messageId: String,
        userId: String,
        emoji: String,
        bearerToken: String?
    ) {
        lastReactionEmoji = emoji
    }
}
