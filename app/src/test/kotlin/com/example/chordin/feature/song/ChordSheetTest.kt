package com.example.chordin.feature.song

import com.example.chordin.data.model.SongLine
import org.junit.Assert.assertEquals
import org.junit.Test

class ChordSheetTest {
    @Test
    fun `baris dipecah di tiap kata dan tiap chord`() {
        assertEquals(
            listOf(
                LyricCell(0, null, "A-"),
                LyricCell(2, "G", "mazing "),
                LyricCell(9, "G7", "grace"),
            ),
            SongLine.parse("A-[G]mazing [G7]grace").cells(),
        )
        assertEquals(
            listOf(LyricCell(0, null, "satu "), LyricCell(5, null, "dua ")),
            SongLine.parse("satu dua ").cells(),
        )
    }

    @Test
    fun `chord di akhir tanpa lirik dan baris kosong`() {
        assertEquals(
            listOf(LyricCell(0, "C", "ab "), LyricCell(3, "G", "")),
            SongLine.parse("[C]ab [G]").cells(),
        )
        assertEquals(listOf(LyricCell(0, null, "")), SongLine("").cells())
    }

    @Test
    fun `gabungan kotak sama dengan lirik asli dan offset sesuai`() {
        val line = SongLine.parse("Up a[C]bove the [F]world so [C]high")
        val cells = line.cells()
        assertEquals(line.lyrics, cells.joinToString("") { it.text })
        cells.forEach { assertEquals(it.text, line.lyrics.substring(it.offset, it.offset + it.text.length)) }
    }

    @Test
    fun `kata yang dipotong chord tetap satu kelompok`() {
        val words = SongLine.parse("[Am]kanggo mbasuh dodo[C]tiro [G]sore").cells().words()
        assertEquals(
            listOf(
                listOf(LyricCell(0, "Am", "kanggo ")),
                listOf(LyricCell(7, null, "mbasuh ")),
                listOf(LyricCell(14, null, "dodo"), LyricCell(18, "C", "tiro ")),
                listOf(LyricCell(23, "G", "sore")),
            ),
            words,
        )
    }
}
