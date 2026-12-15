package com.example.projectpam.view.theme

import androidx.compose.ui.graphics.Color

// Modern Minimalist Design System — Role-Based Palettes (ClassMU)
val NavyPrimary = Color(0xFF254EDA)          // Crisp Royal Indigo (Mahasiswa & Umum)
val NavySoft = Color(0xFFEEF2FF)             // primary-container
val NavyOnSoft = Color(0xFF172B7A)           // on-primary-container
val NavyMuted = Color(0xFF4F6CE8)

val TealPrimary = Color(0xFF0D766E)          // Crisp Emerald Teal (Dosen)
val TealSoft = Color(0xFFE6FBF7)             // secondary-container
val TealOnSoft = Color(0xFF063A36)           // on-secondary-container
val TealMuted = Color(0xFF14948A)

val SlateAdminPrimary = Color(0xFF111827)    // Deep Charcoal Ink (Admin)
val SlateAdminSoft = Color(0xFFEDF0F7)       // tertiary-container
val SlateAdminOnSoft = Color(0xFF1E293B)     // on-tertiary-container
val SlateAdminMuted = Color(0xFF334155)

// Surfaces & Neutrals (Tonal Depth over Heavy Borders)
val PaperBackground = Color(0xFFF6F7FB)      // Soft atmospheric canvas
val CardSurface = Color(0xFFFFFFFF)          // Crisp elevated surface
val SurfaceSubtle = Color(0xFFEDF0F7)        // Tonal fill for inputs & pills
val BorderHairline = Color(0xFFE5E9F2)       // Ultra-subtle hairline
val BorderStrong = Color(0xFF64748B)         // outline

// Ink / Typography Colors
val InkPrimary = Color(0xFF0F172A)           // Primary ink
val InkSecondary = Color(0xFF526077)         // Muted secondary ink
val InkMuted = Color(0xFF8391A7)             // Placeholder & subtle metadata

// Semantic Status Colors
val ErrorRed = Color(0xFFD92D20)             // error
val ErrorRedBg = Color(0xFFFEF3F2)           // error-container
val ErrorRedOnBg = Color(0xFF912018)         // on-error-container

val WarningAmber = Color(0xFFB54708)         // warning
val WarningAmberBg = Color(0xFFFFF6ED)       // warning-container
val WarningAmberOnBg = Color(0xFF7A2E0E)     // on-warning-container

val SuccessGreen = Color(0xFF067647)         // success
val SuccessGreenBg = Color(0xFFECFDF3)       // success-container
val SuccessGreenOnBg = Color(0xFF085D3A)     // on-success-container

// Broadcast Category Tones (Jadwal, Tugas, Ruangan, Umum)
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
val DarkBackground = Color(0xFF090D16)
val DarkSurface = Color(0xFF121826)
val DarkSurfaceSubtle = Color(0xFF1B2336)
val DarkBorder = Color(0xFF263147)
val DarkInkPrimary = Color(0xFFF8FAFC)
val DarkInkSecondary = Color(0xFF94A3B8)

val DarkNavyPrimary = Color(0xFF93C5FD)
val DarkTealPrimary = Color(0xFF5EEAD4)
val DarkSlatePrimary = Color(0xFFE2E8F0)
val DarkOnPrimary = Color(0xFF090D16)
