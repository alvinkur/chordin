package com.example.chordin.data.sample

import com.example.chordin.data.model.Finger
import com.example.chordin.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {
    @Test
    fun `nama chord unik`() {
        val names = SampleData.chords.map { it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `tiap senar tepat satu peran dan tiap jari dipakai sekali`() {
        SampleData.chords.forEach { chord ->
            val fretted = chord.dots.map { it.string }.toSet() +
                (chord.barre?.let { (it.fromString..it.toString).toSet() } ?: emptySet())
            (0..5).forEach { string ->
                val roles = listOf(string in chord.muted, string in chord.open, string in fretted)
                assertEquals("${chord.name} senar $string", 1, roles.count { it })
            }
            assertEquals("${chord.name}: dua titik di satu senar", chord.dots.size, chord.dots.map { it.string }.toSet().size)
            assertEquals("${chord.name}: jari dipakai dua kali", chord.dots.size, chord.dots.map { it.finger }.toSet().size)
            if (chord.barre != null) assertTrue("${chord.name}: telunjuk sudah dipakai barre", chord.dots.none { it.finger == Finger.Index })
            assertTrue("${chord.name}: fret di luar diagram", chord.dots.all { it.fret in 1..4 })
        }
    }

    @Test
    fun `semua chord lagu ada di katalog`() {
        val names = SampleData.chords.map { it.name }.toSet()
        SampleData.songs.forEach { song -> assertTrue(song.title, song.chords.all { it in names }) }
    }
}
