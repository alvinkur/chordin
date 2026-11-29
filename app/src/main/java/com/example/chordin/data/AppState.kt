package com.example.chordin.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue

/** Data akun yang sedang dipakai layar. Sumber aslinya AuthRepository. */
class AppState(
    name: String = "",
    email: String = "",
    premium: Boolean = DemoConfig.START_AS_PREMIUM,
    darkSelected: Boolean = false,
    homeLoaded: Boolean = false,
) {
    var name by mutableStateOf(name)
    var email by mutableStateOf(email)
    var premium by mutableStateOf(premium)
    var darkSelected by mutableStateOf(darkSelected)
    var homeLoaded by mutableStateOf(homeLoaded)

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
        homeLoaded = false
    }

    companion object {
        val Saver = listSaver<AppState, Any>(
            save = { listOf(it.name, it.email, it.premium, it.darkSelected, it.homeLoaded) },
            restore = {
                AppState(
                    it[0] as String, it[1] as String,
                    it[2] as Boolean, it[3] as Boolean, it[4] as Boolean,
                )
            },
        )
    }
}
