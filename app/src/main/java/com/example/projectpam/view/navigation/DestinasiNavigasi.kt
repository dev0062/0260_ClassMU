package com.example.projectpam.view.navigation

import com.example.projectpam.R

/**
 * Kontrak destinasi navigasi (selaras pola DestinasiNavigasi Praktikum 8 & 10).
 */
interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiOnboarding : DestinasiNavigasi {
    override val route = "onboarding"
    override val titleRes = R.string.app_name
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.login_title
}

object DestinasiMahasiswa : DestinasiNavigasi {
    override val route = "mahasiswa_home"
    override val titleRes = R.string.mahasiswa_header_info
}

object DestinasiDosen : DestinasiNavigasi {
    override val route = "dosen_home"
    override val titleRes = R.string.dosen_history_title
}

object DestinasiAdmin : DestinasiNavigasi {
    override val route = "admin_home"
    override val titleRes = R.string.admin_title
}

object DestinasiDetailBroadcast : DestinasiNavigasi {
    override val route = "detail_broadcast"
    override val titleRes = R.string.detail_title
    const val broadcastIdArg = "broadcastId"
    val routeWithArgs = "$route/{$broadcastIdArg}"
}

object DestinasiBroadcastEntry : DestinasiNavigasi {
    override val route = "broadcast_entry"
    override val titleRes = R.string.broadcast_form_create_title
}

object DestinasiBroadcastEdit : DestinasiNavigasi {
    override val route = "broadcast_edit"
    override val titleRes = R.string.broadcast_form_edit_title
    const val broadcastIdArg = "broadcastId"
    val routeWithArgs = "$route/{$broadcastIdArg}"
}
