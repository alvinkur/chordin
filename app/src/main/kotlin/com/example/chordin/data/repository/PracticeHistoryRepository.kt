package com.example.chordin.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chordin.data.model.PracticeHistory
import com.example.chordin.data.model.RecentPractice
import kotlinx.coroutines.flow.first

private val Context.historyDataStore by preferencesDataStore(name = "practice_history")

/** Riwayat latihan yang tersimpan per akun, supaya bertahan setelah aplikasi ditutup. */
object PracticeHistoryRepository {
    private fun key(email: String) = stringPreferencesKey("recent_${email.trim().lowercase()}")

    suspend fun read(context: Context, email: String): List<RecentPractice> {
        if (email.isBlank()) return emptyList()
        return PracticeHistory.parse(context.applicationContext.historyDataStore.data.first()[key(email)])
    }

    suspend fun save(context: Context, email: String, list: List<RecentPractice>) {
        if (email.isBlank()) return
        context.applicationContext.historyDataStore.edit { it[key(email)] = PracticeHistory.serialize(list) }
    }
}
