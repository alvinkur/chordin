package com.example.chordin.data.repository

import com.example.chordin.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogMapperTest {
    @Test
    fun `semua chord bawaan bisa bolak-balik lewat map`() {
        SampleData.chords.forEachIndexed { index, chord ->
            val map = CatalogMapper.chordToMap(chord, index)
            assertEquals(chord, CatalogMapper.chordFromMap(chord.name, map))
            assertEquals(index, CatalogMapper.order(map))
        }
    }

    @Test
    fun `semua lagu bawaan bisa bolak-balik lewat map`() {
        SampleData.songs.forEachIndexed { index, song ->
            assertEquals(song, CatalogMapper.songFromMap(song.id, CatalogMapper.songToMap(song, index)))
        }
    }

    @Test
    fun `angka dari firestore bertipe Long tetap terbaca`() {
        val map = CatalogMapper.chordToMap(SampleData.chord("Am"), 0).toMutableMap()
        map["order"] = 3L
        assertEquals(3, CatalogMapper.order(map))
    }

    @Test
    fun `chord rusak dikembalikan null`() {
        val good = CatalogMapper.chordToMap(SampleData.chord("C"), 0)
        assertNull(CatalogMapper.chordFromMap("C", good + ("level" to "Expert")))
        assertNull(CatalogMapper.chordFromMap("C", good - "dots"))
        assertNull(CatalogMapper.chordFromMap("", good))
        val badFinger = listOf(mapOf("string" to 1, "fret" to 2, "finger" to "Thumb"))
        assertNull(CatalogMapper.chordFromMap("C", good + ("dots" to badFinger)))
        val badFret = listOf(mapOf("string" to 1, "fret" to 9, "finger" to "Index"))
        assertNull(CatalogMapper.chordFromMap("C", good + ("dots" to badFret)))
        val badString = listOf(mapOf("string" to 6, "fret" to 1, "finger" to "Index"))
        assertNull(CatalogMapper.chordFromMap("C", good + ("dots" to badString)))
        assertNull(CatalogMapper.chordFromMap("C", good + ("muted" to listOf(7))))
    }

    @Test
    fun `barre terbalik ditolak`() {
        val good = CatalogMapper.chordToMap(SampleData.chord("F"), 0)
        val reversed = mapOf("fret" to 1, "from" to 5, "to" to 0)
        assertNull(CatalogMapper.chordFromMap("F", good + ("barre" to reversed)))
    }

    @Test
    fun `lagu tanpa chord atau judul ditolak`() {
        val good = CatalogMapper.songToMap(SampleData.song("komang"), 0)
        assertNull(CatalogMapper.songFromMap("komang", good + ("chords" to emptyList<String>())))
        assertNull(CatalogMapper.songFromMap("komang", good + ("title" to " ")))
        assertNull(CatalogMapper.songFromMap("komang", good - "artist"))
    }
}
