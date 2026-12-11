package com.example.chordin.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chordin.data.model.PlusPlan
import com.example.chordin.data.model.PremiumSubscription
import com.example.chordin.data.sample.DemoConfig
import kotlinx.coroutines.flow.first

private val Context.premiumDataStore by preferencesDataStore(name = "premium")

/** Status premium demo yang tersimpan per akun, supaya bertahan setelah aplikasi ditutup. */
object PremiumRepository {
    private fun id(email: String) = email.trim().lowercase()
    private fun key(email: String) = booleanPreferencesKey("premium_${id(email)}")
    private fun planKey(email: String) = stringPreferencesKey("premium_plan_${id(email)}")
    private fun sinceKey(email: String) = longPreferencesKey("premium_since_${id(email)}")
    private fun untilKey(email: String) = longPreferencesKey("premium_until_${id(email)}")

    suspend fun read(context: Context, email: String): Boolean {
        if (email.isBlank()) return DemoConfig.START_AS_PREMIUM
        return context.applicationContext.premiumDataStore.data.first()[key(email)]
            ?: DemoConfig.START_AS_PREMIUM
    }

    suspend fun save(context: Context, email: String, premium: Boolean) {
        if (email.isBlank()) return
        context.applicationContext.premiumDataStore.edit { it[key(email)] = premium }
    }

    /** Detail langganan, atau null untuk akun yang premium-nya dibuat sebelum tanggal dicatat. */
    suspend fun readSubscription(context: Context, email: String): PremiumSubscription? {
        if (email.isBlank()) return null
        val prefs = context.applicationContext.premiumDataStore.data.first()
        val plan = prefs[planKey(email)]?.let { name -> PlusPlan.entries.firstOrNull { it.name == name } }
        val since = prefs[sinceKey(email)]
        val until = prefs[untilKey(email)]
        if (plan == null || since == null || until == null) return null
        return PremiumSubscription(plan, since, until)
    }

    /** Simpan langganan baru atau hasil perpanjangan, sekaligus menandai akun sebagai premium. */
    suspend fun saveSubscription(context: Context, email: String, subscription: PremiumSubscription) {
        if (email.isBlank()) return
        context.applicationContext.premiumDataStore.edit {
            it[key(email)] = true
            it[planKey(email)] = subscription.plan.name
            it[sinceKey(email)] = subscription.purchasedAt
            it[untilKey(email)] = subscription.expiresAt
        }
    }
}
