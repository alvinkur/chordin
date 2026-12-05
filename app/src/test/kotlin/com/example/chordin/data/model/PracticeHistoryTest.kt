package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PracticeHistoryTest {
    private val day = 86_400_000L
    private val utc: (Long) -> Int = { 0 }

    private fun chord(name: String, at: Long = 0) = RecentPractice(PracticeKind.Chord, name, timestamp = at)
    private fun song(id: String, progress: Int, total: Int = 8, at: Long = 0) =
        RecentPractice(PracticeKind.Song, id, progress, total, at)

    @Test
    fun `entri terbaru di depan dan entri lama yang sama diganti`() {
        val list = PracticeHistory.merge(listOf(chord("Am", 1), chord("C", 2)), chord("Am", 3))
        assertEquals(listOf("Am", "C"), list.map { it.key })
        assertEquals(3L, list.first().timestamp)
    }

    @Test
    fun `chord dan lagu dengan kunci sama tidak saling menimpa`() {
        val list = PracticeHistory.merge(listOf(chord("komang")), song("komang", 2))
        assertEquals(2, list.size)
    }

    @Test
    fun `riwayat dibatasi lima entri`() {
        var list = emptyList<RecentPractice>()
        listOf("C", "D", "E", "G", "A", "Am", "Em").forEach { list = PracticeHistory.merge(list, chord(it)) }
        assertEquals(PracticeHistory.MAX_ENTRIES, list.size)
        assertEquals("Em", list.first().key)
    }

    @Test
    fun `serialisasi bolak-balik termasuk nama dengan tanda pagar`() {
        val list = listOf(chord("F#m", 5), song("tak-segampang-itu", 3, 6, 9))
        assertEquals(list, PracticeHistory.parse(PracticeHistory.serialize(list)))
    }

    @Test
    fun `baris rusak dilewati dan data kosong menghasilkan daftar kosong`() {
        assertEquals(emptyList<RecentPractice>(), PracticeHistory.parse(null))
        assertEquals(emptyList<RecentPractice>(), PracticeHistory.parse(""))
        val raw = PracticeHistory.serialize(listOf(chord("C"))) + "\nrusak\nSong\tx\tabc\t1\t1\nXyz\tx\t0\t0\t1"
        assertEquals(listOf("C"), PracticeHistory.parse(raw).map { it.key })
    }

    @Test
    fun `lagu dilanjutkan dari chord berikutnya, yang selesai mulai dari awal`() {
        assertEquals(4, PracticeHistory.toPractice(song("komang", 4)).startIndex)
        assertEquals(0, PracticeHistory.toPractice(song("komang", 8)).startIndex)
        assertEquals(0, PracticeHistory.toPractice(song("komang", 0)).startIndex)
        assertEquals("komang", PracticeHistory.toPractice(song("komang", 4)).songId)
        assertEquals("Am", PracticeHistory.toPractice(chord("Am")).chordName)
    }

    @Test
    fun `label hari`() {
        assertEquals("Hari ini", PracticeHistory.dayLabel(10 * day, 10 * day + 5_000, utc))
        assertEquals("Kemarin", PracticeHistory.dayLabel(9 * day + 80_000_000, 10 * day + 1_000, utc))
        assertEquals("3 hari lalu", PracticeHistory.dayLabel(7 * day, 10 * day, utc))
    }

    @Test
    fun `teks kemajuan lagu`() {
        val now = 10 * day
        assertEquals("Sampai chord 5 dari 8", PracticeHistory.subtitle(song("k", 4, 8, now), now, utc))
        assertEquals("Selesai, hari ini", PracticeHistory.subtitle(song("k", 8, 8, now), now, utc))
        assertEquals("Kemarin", PracticeHistory.subtitle(chord("Am", 9 * day), now, utc))
        assertNull(PracticeHistory.parse("").firstOrNull())
    }
}
