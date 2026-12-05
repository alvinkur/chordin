package com.example.chordin.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chordin.data.model.ThemeMode
import kotlinx.coroutines.flow.first

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Preferensi tampilan yang tidak terikat ke akun. */
object ThemeRepository {
    private val ThemeKey = stringPreferencesKey("theme_mode")

    suspend fun read(context: Context): ThemeMode {
        val stored = context.applicationContext.settingsDataStore.data.first()[ThemeKey]
        return ThemeMode.fromStorage(stored)
    }

    suspend fun save(context: Context, mode: ThemeMode) {
        context.applicationContext.settingsDataStore.edit { it[ThemeKey] = mode.name }
    }
}
