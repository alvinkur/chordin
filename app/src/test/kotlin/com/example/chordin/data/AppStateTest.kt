package com.example.chordin.data

import androidx.compose.runtime.saveable.SaverScope
import com.example.chordin.data.model.ThemeMode
import com.example.chordin.data.repository.Account
import com.example.chordin.data.sample.DemoConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStateTest {
    private val anyValue = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }

    @Test
    fun `signIn fills name and email`() {
        val state = AppState()

        state.signIn(Account("Raim Laode", "raim@example.com"))

        assertEquals("Raim Laode", state.name)
        assertEquals("raim@example.com", state.email)
    }

    @Test
    fun `firstName takes the text before the first space`() {
        val state = AppState(name = "  Raim Laode  ")

        assertEquals("Raim", state.firstName)
    }

    @Test
    fun `initials take the first letter of two words`() {
        val state = AppState(name = "Raim Laode")

        assertEquals("RL", state.initials)
    }

    @Test
    fun `initials skip blank words`() {
        val state = AppState(name = "  raim   laode  ")

        assertEquals("RL", state.initials)
    }

    @Test
    fun `logout clears session but keeps theme choice`() {
        val state = AppState()
        state.signIn(Account("Raim Laode", "raim@example.com"))
        state.premium = true
        state.homeLoaded = true
        state.themeMode = ThemeMode.Dark

        state.logout()

        assertEquals("", state.name)
        assertEquals("", state.email)
        assertEquals(DemoConfig.START_AS_PREMIUM, state.premium)
        assertFalse(state.homeLoaded)
        assertEquals(ThemeMode.Dark, state.themeMode)
    }

    @Test
    fun `premium starts from demo config`() {
        assertEquals(DemoConfig.START_AS_PREMIUM, AppState().premium)
    }

    @Test
    fun `theme starts following the system`() {
        assertEquals(ThemeMode.System, AppState().themeMode)
    }

    @Test
    fun `theme mode reads from storage by enum name`() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.System, ThemeMode.fromStorage(""))
        assertEquals(ThemeMode.Dark, ThemeMode.fromStorage("Dark"))
        assertEquals(ThemeMode.Light, ThemeMode.fromStorage("Light"))
        assertEquals(ThemeMode.System, ThemeMode.fromStorage("sepia"))
    }

    @Test
    fun `saver round trips theme mode`() {
        val state = AppState("Raim Laode", "raim@example.com", true, ThemeMode.Light, true)

        val saved = AppState.Saver.run { anyValue.save(state) }!!
        val restored = AppState.Saver.restore(saved)!!

        assertEquals(ThemeMode.Light, restored.themeMode)
        assertEquals("Raim Laode", restored.name)
        assertEquals("raim@example.com", restored.email)
        assertTrue(restored.premium)
        assertTrue(restored.homeLoaded)
    }

    @Test
    fun `saver restores legacy dark selected boolean`() {
        val restored = AppState.Saver.restore(listOf("", "", false, true, false))

        assertEquals(ThemeMode.Dark, restored?.themeMode)
    }
}
