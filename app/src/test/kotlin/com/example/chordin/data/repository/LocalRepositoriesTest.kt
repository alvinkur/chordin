package com.example.chordin.data.repository

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRepositoriesTest {
    @Test
    fun `chord catalog has unique names and finds a chord`() {
        val names = LocalChordRepository.chords.map { it.name }

        assertEquals(names.size, names.toSet().size)
        assertEquals("Am", LocalChordRepository.chord("Am").name)
    }

    @Test(expected = NoSuchElementException::class)
    fun `unknown chord name fails clearly`() {
        LocalChordRepository.chord("H7")
    }

    @Test
    fun `every song only references chords that exist in the catalog`() {
        val known = LocalChordRepository.chords.map { it.name }.toSet()

        LocalSongRepository.songs.forEach { song ->
            assertTrue(
                "Lagu ${song.id} memakai chord di luar katalog",
                known.containsAll(song.chords),
            )
        }
    }

    @Test
    fun `song catalog finds a song by id`() {
        assertEquals("Komang", LocalSongRepository.song("komang").title)
    }

    @Test(expected = NoSuchElementException::class)
    fun `unknown song id fails clearly`() {
        LocalSongRepository.song("tidak-ada")
    }

    @Test
    fun `repositories can be replaced without touching screens`() {
        val onlyC = object : ChordRepository {
            override val chords: List<Chord> = listOf(
                Chord("C", Level.Basic, dots = emptyList()),
            )

            override fun chord(name: String): Chord = chords.first { it.name == name }
        }

        val repositories = Repositories(chords = onlyC, songs = LocalSongRepository)

        assertEquals(listOf("C"), repositories.chords.chords.map { it.name })
    }
}
