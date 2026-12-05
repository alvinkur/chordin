package com.example.chordin.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.chordin.data.sample.DemoConfig
import kotlinx.coroutines.flow.first

private val Context.premiumDataStore by preferencesDataStore(name = "premium")

/** Status premium demo yang tersimpan per akun, supaya bertahan setelah aplikasi ditutup. */
object PremiumRepository {
    private fun key(email: String) = booleanPreferencesKey("premium_${email.trim().lowercase()}")

    suspend fun read(context: Context, email: String): Boolean {
        if (email.isBlank()) return DemoConfig.START_AS_PREMIUM
        return context.applicationContext.premiumDataStore.data.first()[key(email)]
            ?: DemoConfig.START_AS_PREMIUM
    }

    suspend fun save(context: Context, email: String, premium: Boolean) {
        if (email.isBlank()) return
        context.applicationContext.premiumDataStore.edit { it[key(email)] = premium }
    }
}
