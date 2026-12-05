package com.example.chordin.data.model

import com.example.chordin.data.repository.InMemoryArrangementRepository
import com.example.chordin.data.sample.SampleData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrangementTest {
    private val song = SampleData.song("amazing-grace")

    private fun arrangement(id: String, name: String, at: Long, songId: String = song.id) =
        Arrangement(id, songId, name, song.sections, updatedAt = at)

    @Test
    fun `salinan lagu membawa lirik dan chord tanpa mengubah lagu asli`() {
        val copy = song.toArrangement("a1", "Versi saya", now = 500L)
        assertEquals(song.id, copy.songId)
        assertEquals(song.sections, copy.sections)
        assertEquals(500L, copy.updatedAt)
        assertTrue(song.hasSheet)
    }

    @Test
    fun `nama bawaan tidak bentrok`() {
        assertEquals("Versi saya", nextArrangementName(emptyList()))
        val one = arrangement("1", "Versi saya", 1)
        assertEquals("Versi saya 2", nextArrangementName(listOf(one)))
        assertEquals("Versi saya 3", nextArrangementName(listOf(one, arrangement("2", "Versi saya 2", 2))))
        assertEquals("Versi saya", nextArrangementName(listOf(arrangement("9", "Akustik", 1))))
    }

    @Test
    fun `daftar per lagu hanya lagu itu dan yang terbaru dulu`() {
        val list = listOf(
            arrangement("old", "A", 1), arrangement("new", "B", 9), arrangement("other", "C", 5, songId = "lain"),
        )
        assertEquals(listOf("new", "old"), list.forSong(song.id).map { it.id })
    }

    @Test
    fun `hanya premium yang boleh mengulik`() {
        assertTrue(canEditArrangements(userPremium = true))
        assertFalse(canEditArrangements(userPremium = false))
    }

    @Test
    fun `repository menyimpan, menimpa, dan menghapus`() = runBlocking {
        val repo = InMemoryArrangementRepository()
        repo.save(arrangement("a", "Satu", 1))
        repo.save(arrangement("b", "Dua", 2))
        repo.save(arrangement("a", "Satu (baru)", 3))
        assertEquals(listOf("Satu (baru)", "Dua"), repo.list().map { it.name })
        repo.delete("a")
        assertEquals(listOf("b"), repo.list().map { it.id })
    }
}
