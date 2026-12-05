package com.example.chordin.data.model

import com.example.chordin.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordFactsTest {
    @Test
    fun `fakta chord terbuka`() {
        val c = SampleData.chord("C")
        assertEquals(3, c.fingerCount)
        assertEquals(1..3, c.fretRange)
        assertEquals(5, c.soundedStrings)
    }

    @Test
    fun `barre dihitung satu jari dan fretnya ikut rentang`() {
        val f = SampleData.chord("F")
        assertEquals(4, f.fingerCount) // barre + tengah + manis + kelingking
        assertEquals(1..3, f.fretRange)
        assertEquals(6, f.soundedStrings)
        assertEquals(2..4, SampleData.chord("F#m").fretRange)
    }

    @Test
    fun `semua chord punya rentang fret yang masuk akal`() {
        SampleData.chords.forEach {
            assertTrue(it.name, it.fretRange.first >= 1 && it.fretRange.last <= 4)
            assertTrue(it.name, it.fingerCount in 1..4)
            assertTrue(it.name, it.soundedStrings in 3..6)
        }
    }

    @Test
    fun `pencarian tidak membedakan huruf besar dan mengabaikan spasi tepi`() {
        val cmaj7 = SampleData.chord("Cmaj7")
        assertTrue(cmaj7.matches(""))
        assertTrue(cmaj7.matches("  "))
        assertTrue(cmaj7.matches("maj7"))
        assertTrue(cmaj7.matches(" CMAJ "))
        assertFalse(cmaj7.matches("sus"))
        assertEquals(listOf("Am", "Amaj7", "Am7", "Am6"), SampleData.chords.filter { it.matches("am") }.map { it.name })
    }
}
