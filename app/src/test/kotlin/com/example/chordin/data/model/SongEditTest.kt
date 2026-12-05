package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SongEditTest {
    private val line = SongLine.parse("A-[G]mazing [G7]grace")

    @Test
    fun `menambah chord di posisi baru menjaga urutan`() {
        assertEquals("[C]A-[G]mazing [G7]grace", line.withChordAt(0, "C").toChordPro())
        assertEquals("A-[G]mazing [G7]gra[Em]ce", line.withChordAt(12, "Em").toChordPro())
    }

    @Test
    fun `chord di posisi yang sama diganti, bukan ditumpuk`() {
        assertEquals("A-[D]mazing [G7]grace", line.withChordAt(2, "D").toChordPro())
    }

    @Test
    fun `posisi di luar lirik dijepit`() {
        assertEquals("A-[G]mazing [G7]grace[Am]", line.withChordAt(999, "Am").toChordPro())
        assertEquals("[Am]A-[G]mazing [G7]grace", line.withChordAt(-5, "Am").toChordPro())
    }

    @Test
    fun `menghapus chord`() {
        assertEquals("A-mazing [G7]grace", line.withoutChordAt(2).toChordPro())
        assertEquals(line, line.withoutChordAt(7))
    }

    @Test
    fun `updateLine hanya mengubah baris yang dituju`() {
        val sections = listOf(
            SongSection.of("A", "[C]satu", "[C]dua"),
            SongSection.of("B", "[C]tiga"),
        )
        val result = sections.updateLine(0, 1) { it.withChordAt(0, "G") }
        assertEquals(listOf("[C]satu", "[G]dua"), result[0].lines.map { it.toChordPro() })
        assertEquals(sections[1], result[1])
        assertEquals(sections, sections.updateLine(5, 0) { it.withChordAt(0, "G") })
    }
}
