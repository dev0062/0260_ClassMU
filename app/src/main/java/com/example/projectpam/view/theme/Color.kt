package com.example.projectpam.view.theme

import androidx.compose.ui.graphics.Color

// Stitch Design System — Role-Based Palettes (ClassMU SRS v0.2)
val NavyPrimary = Color(0xFF1E40AF)          // Biru Navy (Umum & Mahasiswa)
val NavySoft = Color(0xFFEFEFFF)             // primary-container
val NavyOnSoft = Color(0xFF001453)           // on-primary-container
val NavyMuted = Color(0xFF3B5998)

val TealPrimary = Color(0xFF0F766E)          // Teal Dosen
val TealSoft = Color(0xFFCCFBF1)             // secondary-container
val TealOnSoft = Color(0xFF00201D)           // on-secondary-container
val TealMuted = Color(0xFF148F85)

val SlateAdminPrimary = Color(0xFF0F172A)    // Slate Admin
val SlateAdminSoft = Color(0xFFEEF0FF)       // tertiary-container
val SlateAdminOnSoft = Color(0xFF131B2E)     // on-tertiary-container
val SlateAdminMuted = Color(0xFF334155)

// Surfaces & Neutrals
val PaperBackground = Color(0xFFF8FAFC)      // surface / latar-terang
val CardSurface = Color(0xFFFFFFFF)          // surface-container-lowest
val SurfaceSubtle = Color(0xFFF1F5F9)        // surface-container-low
val BorderHairline = Color(0xFFE2E8F0)       // surface-container / outline-variant
val BorderStrong = Color(0xFF64748B)         // outline

// Ink / Typography Colors
val InkPrimary = Color(0xFF0F172A)           // on-surface
val InkSecondary = Color(0xFF475569)         // on-surface-variant
val InkMuted = Color(0xFF64748B)             // outline / placeholder

// Semantic Status Colors (Stitch exact tokens)
val ErrorRed = Color(0xFFBF0715)             // error
val ErrorRedBg = Color(0xFFFFEDEA)           // error-container
val ErrorRedOnBg = Color(0xFF410002)         // on-error-container

val WarningAmber = Color(0xFFB56100)         // warning
val WarningAmberBg = Color(0xFFFFEDE3)       // warning-container
val WarningAmberOnBg = Color(0xFF2F1500)     // on-warning-container

val SuccessGreen = Color(0xFF006E2D)         // success
val SuccessGreenBg = Color(0xFFDCFCE7)       // success-container
val SuccessGreenOnBg = Color(0xFF002109)     // on-success-container

// Broadcast Category Tones (Jadwal, Tugas, Ruangan, Umum — Stitch parity)
val CategoryRuanganFg = NavyOnSoft
val CategoryRuanganBg = NavySoft

val CategoryTugasFg = WarningAmberOnBg
val CategoryTugasBg = WarningAmberBg

val CategoryJadwalFg = TealOnSoft
val CategoryJadwalBg = TealSoft

val CategoryUmumFg = InkSecondary
val CategoryUmumBg = SurfaceSubtle

// Role Badge Colors
val RoleMahasiswaBg = NavySoft
val RoleMahasiswaFg = NavyOnSoft

val RoleDosenBg = TealSoft
val RoleDosenFg = TealOnSoft

val RoleAdminBg = SlateAdminSoft
val RoleAdminFg = SlateAdminOnSoft

// Dark mode equivalents
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceSubtle = Color(0xFF1E293B)
val DarkBorder = Color(0xFF334155)
val DarkInkPrimary = Color(0xFFF8FAFC)
val DarkInkSecondary = Color(0xFF94A3B8)

val DarkNavyPrimary = Color(0xFF93C5FD)
val DarkTealPrimary = Color(0xFF5EEAD4)
val DarkSlatePrimary = Color(0xFFCBD5E1)
val DarkOnPrimary = Color(0xFF0F172A)
