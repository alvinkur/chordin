package com.example.chordin.navigation

import com.example.chordin.data.model.ChordStatus
import com.example.chordin.data.model.PlusPlan
import com.example.chordin.data.model.Practice
import java.io.Serializable

sealed interface Route : Serializable {
    data object Splash : Route
    data object Auth : Route
    data object Home : Route
    data object Library : Route
    data class Learn(val sheet: PickSheet? = null) : Route
    data class Subscribe(val songId: String? = null) : Route
    data class SubscribePayment(
        val songId: String? = null,
        val plan: PlusPlan = PlusPlan.Monthly,
        /** True saat akun premium memperpanjang dari halaman status Plus. */
        val renew: Boolean = false,
    ) : Route
    data class SubscribeSuccess(val songId: String? = null) : Route
    data object PremiumStatus : Route
    data object Profile : Route
    data class ChordDetail(val name: String) : Route
    data class SongDetail(val id: String) : Route
    data class CameraPermission(val practice: Practice) : Route
    data class Calibration(val practice: Practice) : Route
    data class Camera(val practice: Practice) : Route
    data class SongFinished(val songId: String, val results: List<ChordStatus>) : Route
    data object TrackerError : Route
}
