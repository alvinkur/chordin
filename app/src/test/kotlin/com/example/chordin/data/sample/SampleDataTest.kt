package com.example.chordin.data.sample

import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.chordSequence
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

    @Test
    fun `id lagu unik`() {
        val ids = SampleData.songs.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `lagu domain publik lengkap dan konsisten`() {
        val known = SampleData.chords.map { it.name }.toSet()
        assertTrue(SampleData.publicDomainSongs.size >= 5)
        SampleData.publicDomainSongs.forEach { song ->
            assertTrue("${song.title}: tidak punya lirik", song.hasSheet)
            assertTrue("${song.title}: credit kosong", !song.credit.isNullOrBlank())
            assertTrue("${song.title}: gratis", !song.premium)
            val marks = song.sections.flatMap { s -> s.lines.flatMap { it.marks } }
            assertTrue("${song.title}: chord di luar katalog", marks.all { it.chord in known })
            assertEquals("${song.title}: chords tidak sama dengan urutan lembar", song.sections.chordSequence(), song.chords)
            song.sections.flatMap { it.lines }.forEach { line ->
                assertTrue("${song.title}: offset di luar lirik", line.marks.all { it.offset in 0..line.lyrics.length })
                assertTrue("${song.title}: lirik tersisa kurung siku", '[' !in line.lyrics)
            }
        }
    }

    @Test
    fun `semua lagu bawaan gratis karena yang premium adalah fitur ulik`() {
        SampleData.songs.forEach { assertTrue("${it.title}: terkunci", !it.premium) }
    }

    @Test
    fun `lagu bertablatur tetap punya halaman detail`() {
        assertTrue(SampleData.song("sial").tablature != null)
    }
}
