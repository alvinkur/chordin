package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SongSheetTest {
    @Test
    fun `parse memisahkan lirik dan posisi chord`() {
        val line = SongLine.parse("A-[G]mazing [G7]grace")
        assertEquals("A-mazing grace", line.lyrics)
        assertEquals(listOf(ChordMark("G", 2), ChordMark("G7", 9)), line.marks)
    }

    @Test
    fun `toChordPro adalah kebalikan parse`() {
        listOf("A-[G]mazing [G7]grace", "[C]Twinkle [F]star[G]", "tanpa chord", "[Am][C]dua chord").forEach {
            assertEquals(it, SongLine.parse(it).toChordPro())
        }
    }

    @Test
    fun `kurung tanpa penutup dan kurung kosong tidak merusak lirik`() {
        assertEquals(SongLine("a [b", emptyList()), SongLine.parse("a [b"))
        assertEquals(SongLine("ab", emptyList()), SongLine.parse("a[]b"))
    }

    @Test
    fun `urutan chord menggabungkan chord sama yang berurutan`() {
        val sections = listOf(
            SongSection.of("A", "[C]x [C]y [G]z"),
            SongSection.of("B", "[G]p [C]q"),
        )
        assertEquals(listOf("C", "G", "C"), sections.chordSequence())
    }
}
