package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TransposeTest {
    @Test
    fun `chord dasar bergeser naik dan turun`() {
        assertEquals("D", Transpose.chord("C", 2))
        assertEquals("A", Transpose.chord("G", 2))
        assertEquals("B", Transpose.chord("C", -1))
        assertEquals("C#", Transpose.chord("C", 1))
        assertEquals("G", Transpose.chord("G", 12))
        assertEquals("G", Transpose.chord("G", -24))
    }

    @Test
    fun `akhiran chord ikut terbawa`() {
        assertEquals("Cm", Transpose.chord("Am", 3))
        assertEquals("Dmaj7", Transpose.chord("Cmaj7", 2))
        assertEquals("Bsus4", Transpose.chord("Asus4", 2))
        assertEquals("Gm", Transpose.chord("F#m", 1))
        assertEquals("Cadd9", Transpose.chord("Aadd9", 3))
    }

    @Test
    fun `chord slash menggeser nada bass juga`() {
        assertEquals("A/C#", Transpose.chord("G/B", 2))
    }

    @Test
    fun `bemol dibaca dan bisa dipakai di hasil`() {
        assertEquals("C", Transpose.chord("Bb", 2))
        assertEquals("Db", Transpose.chord("C", 1, preferFlats = true))
        assertEquals("Ebm", Transpose.chord("Cm", 3, preferFlats = true))
    }

    @Test
    fun `nama yang tidak dikenali tidak diubah`() {
        assertEquals("N.C.", Transpose.chord("N.C.", 2))
        assertEquals("", Transpose.chord("", 2))
        assertEquals("H", Transpose.chord("H", 2))
    }

    @Test
    fun `lembar digeser tanpa mengubah lirik dan posisi`() {
        val sections = listOf(SongSection.of("A", "[C]satu [G]dua", "[Am]tiga"))
        val moved = sections.transposed(2)
        assertEquals(listOf("[D]satu [A]dua", "[Bm]tiga"), moved[0].lines.map { it.toChordPro() })
        assertEquals(sections[0].lines.map { it.lyrics }, moved[0].lines.map { it.lyrics })
        assertEquals(sections, sections.transposed(0))
        assertEquals(sections, sections.transposed(12))
    }

    @Test
    fun `lembar yang memakai bemol tetap memakai bemol`() {
        val sections = listOf(SongSection.of("A", "[Bb]satu [F]dua"))
        // Bb +1 = B; F +1 = Gb (bukan F#) karena lembar ini memakai bemol
        assertEquals("[B]satu [Gb]dua", sections.transposed(1)[0].lines[0].toChordPro())
        assertEquals("[Bb]satu [F]dua", sections.transposed(1).transposed(-1)[0].lines[0].toChordPro())
    }

    @Test
    fun `transpose bolak-balik mengembalikan lembar semula`() {
        val sections = listOf(SongSection.of("A", "[C]a [G]b [Am]c [F]d [Em]e"))
        (1..11).forEach { assertEquals(sections, sections.transposed(it).transposed(-it)) }
    }

    @Test
    fun `capo dijepit dan nol berarti tanpa capo`() {
        val a = Arrangement("1", "s", "n", emptyList(), capo = 3)
        assertEquals(5, a.withCapo(5).capo)
        assertEquals(12, a.withCapo(99).capo)
        assertEquals(null, a.withCapo(0).capo)
        assertEquals(null, a.withCapo(-4).capo)
    }

    @Test
    fun `chord yang belum punya diagram dilaporkan`() {
        val sections = listOf(SongSection.of("A", "[C]a [A#]b [C]c [F#]d [A#]e"))
        assertEquals(listOf("A#", "F#"), sections.chordsMissingFrom(setOf("C", "G")))
    }

    private val base = listOf(
        SongSection.of("A", "[C]satu [G]dua [Am]tiga [F]empat", "[C]lima [G]enam"),
        SongSection.of("B", "[Em]tujuh [D]delapan"),
    )

    @Test
    fun `pergeseran bersih dibaca dari perbandingan dengan aslinya`() {
        assertEquals(0, netShift(base, base))
        assertEquals(2, netShift(base, base.transposed(2)))
        assertEquals(-3, netShift(base, base.transposed(-3)))
        assertEquals(1, netShift(base, base.transposed(1)))
        // 7 semiton naik sama dengan 5 turun; dilaporkan sebagai -5
        assertEquals(-5, netShift(base, base.transposed(7)))
        assertEquals(0, netShift(base, base.transposed(12)))
    }

    @Test
    fun `beberapa chord yang diedit tangan tidak mengacaukan hasil`() {
        val moved = base.transposed(2).updateLine(0, 0) { it.withChordAt(0, "Fm").withChordAt(5, "E7") }
        assertEquals(2, netShift(base, moved))
    }

    @Test
    fun `chord tambahan tanpa pasangan di aslinya diabaikan`() {
        val moved = base.transposed(2).updateLine(1, 0) { it.withChordAt(3, "B") }
        assertEquals(2, netShift(base, moved))
    }

    @Test
    fun `tanpa chord yang bisa dibandingkan hasilnya null`() {
        assertEquals(null, netShift(base, emptyList()))
        assertEquals(null, netShift(base, listOf(SongSection.of("X", "tid[C]ak ada pasangan"))))
    }

    @Test
    fun `jarak antar nada dasar`() {
        assertEquals(2, Transpose.semitones("G", "A"))
        assertEquals(-2, Transpose.semitones("G", "F"))
        assertEquals(1, Transpose.semitones("Bb", "B"))
        assertEquals(3, Transpose.semitones("Am", "Cm"))
        assertEquals(null, Transpose.semitones("H", "C"))
    }
}
