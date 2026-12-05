package com.example.chordin.data.model

import com.example.chordin.data.model.Song
import com.example.chordin.data.model.isLocked
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumGatingTest {
    private val premiumSong = Song("premium", "Lagu Premium", "Artis", listOf("C"), premium = true)
    private val freeSong = Song("free", "Lagu Free", "Artis", listOf("C"))

    @Test
    fun `premium song is locked for free users`() {
        assertTrue(premiumSong.isLocked(userPremium = false))
    }

    @Test
    fun `premium song is open for premium users`() {
        assertFalse(premiumSong.isLocked(userPremium = true))
    }

    @Test
    fun `free song is never locked`() {
        assertFalse(freeSong.isLocked(userPremium = false))
        assertFalse(freeSong.isLocked(userPremium = true))
    }
}
