package com.example.chordin.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import com.example.chordin.data.model.Arrangement
import com.example.chordin.data.model.RecentPractice
import com.example.chordin.data.model.PremiumSubscription
import com.example.chordin.data.model.ThemeMode
import com.example.chordin.data.repository.Account
import com.example.chordin.data.repository.AuthRepository
import com.example.chordin.data.sample.DemoConfig

/** Data akun yang sedang dipakai layar. Sumber aslinya AuthRepository. */
class AppState(
    name: String = "",
    email: String = "",
    premium: Boolean = DemoConfig.START_AS_PREMIUM,
    themeMode: ThemeMode = ThemeMode.System,
    homeLoaded: Boolean = false,
) {
    var name by mutableStateOf(name)
    var email by mutableStateOf(email)
    var premium by mutableStateOf(premium)
    var themeMode by mutableStateOf(themeMode)
    var homeLoaded by mutableStateOf(homeLoaded)

    /** Riwayat latihan akun ini; dimuat dari DataStore setelah masuk, tidak ikut disimpan Saver. */
    var recents by mutableStateOf<List<RecentPractice>>(emptyList())

    /** Ulikan akun ini; dimuat dari repository setelah masuk, tidak ikut disimpan Saver. */
    var arrangements by mutableStateOf<List<Arrangement>>(emptyList())

    /** Detail langganan Plus (paket, tanggal beli, berakhir); dimuat setelah masuk, tidak ikut disimpan Saver. */
    var subscription by mutableStateOf<PremiumSubscription?>(null)

    val firstName: String get() = name.trim().substringBefore(' ')
    val initials: String
        get() = name.split(' ').filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }

    fun signIn(account: Account) {
        name = account.name
        email = account.email
    }

    fun logout() {
        name = ""
        email = ""
        premium = DemoConfig.START_AS_PREMIUM
        subscription = null
        homeLoaded = false
        recents = emptyList()
        arrangements = emptyList()
    }

    companion object {
        val Saver = listSaver<AppState, Any>(
            save = {
                listOf(it.name, it.email, it.premium, it.themeMode.name, it.homeLoaded)
            },
            restore = {
                // Format lama menyimpan darkSelected (Boolean) di indeks 3
                val theme = when (val raw = it.getOrNull(3)) {
                    is String -> ThemeMode.fromStorage(raw)
                    is Boolean -> if (raw) ThemeMode.Dark else ThemeMode.System
                    else -> ThemeMode.System
                }
                AppState(
                    it[0] as String,
                    it[1] as String,
                    it[2] as Boolean,
                    theme,
                    it[4] as Boolean,
                )
            },
        )
    }
}
