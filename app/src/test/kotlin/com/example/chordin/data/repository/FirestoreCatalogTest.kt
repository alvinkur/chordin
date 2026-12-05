package com.example.chordin.data.repository

import com.example.chordin.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Test

class FirestoreCatalogTest {
    private fun chordDocs(vararg names: String) =
        names.mapIndexed { i, n -> n to CatalogMapper.chordToMap(SampleData.chord(n), i) }.toMap()

    private fun songDoc(chords: List<String>) = CatalogMapper.songToMap(
        SampleData.song("komang").copy(chords = chords), 0,
    )

    @Test
    fun `sebelum fetch memakai data bawaan`() {
        val catalog = FirestoreCatalog()
        assertEquals(SampleData.chords, catalog.chords)
        assertEquals(SampleData.songs, catalog.songs)
    }

    @Test
    fun `hasil fetch menggantikan data bawaan dan mengikuti field order`() {
        val catalog = FirestoreCatalog()
        val docs = mapOf(
            "G" to CatalogMapper.chordToMap(SampleData.chord("G"), 1),
            "C" to CatalogMapper.chordToMap(SampleData.chord("C"), 0),
        )
        catalog.apply(docs, mapOf("komang" to songDoc(listOf("C", "G"))))
        assertEquals(listOf("C", "G"), catalog.chords.map { it.name })
        assertEquals(listOf("komang"), catalog.songs.map { it.id })
    }

    @Test
    fun `hasil kosong atau rusak tidak menimpa data yang ada`() {
        val catalog = FirestoreCatalog()
        catalog.apply(emptyMap(), emptyMap())
        assertEquals(SampleData.chords, catalog.chords)
        catalog.apply(mapOf("C" to mapOf("level" to "Expert")), emptyMap())
        assertEquals(SampleData.chords, catalog.chords)
        assertEquals(SampleData.songs, catalog.songs)
    }

    @Test
    fun `dokumen rusak dilewati tapi yang sehat tetap dipakai`() {
        val catalog = FirestoreCatalog()
        val docs = chordDocs("C", "G") + ("X" to mapOf("level" to "Expert"))
        catalog.apply(docs, emptyMap())
        assertEquals(listOf("C", "G"), catalog.chords.map { it.name })
    }

    @Test
    fun `lagu dengan chord tak dikenal dibuang`() {
        val catalog = FirestoreCatalog()
        catalog.apply(
            chordDocs("C", "G"),
            mapOf("ok" to songDoc(listOf("C", "G")), "bad" to songDoc(listOf("C", "Zm"))),
        )
        assertEquals(listOf("ok"), catalog.songs.map { it.id })
    }

    @Test
    fun `chord yang tidak ada di remote jatuh ke data bawaan`() {
        val catalog = FirestoreCatalog()
        catalog.apply(chordDocs("C"), emptyMap())
        assertEquals("Am", catalog.chord("Am").name)
    }

    @Test
    fun `status berawal Loading, jadi Ready setelah fetch`() {
        val catalog = FirestoreCatalog()
        assertEquals(CatalogState.Loading, catalog.state)
        catalog.onFetched(chordDocs("C", "G"), emptyMap())
        assertEquals(CatalogState.Ready, catalog.state)
        assertEquals(listOf("C", "G"), catalog.chords.map { it.name })
    }

    @Test
    fun `fetch gagal menandai Failed tanpa membuang data yang ada`() {
        val catalog = FirestoreCatalog()
        catalog.onFetchFailed()
        assertEquals(CatalogState.Failed, catalog.state)
        assertEquals(SampleData.chords, catalog.chords)

        catalog.onFetched(chordDocs("C"), emptyMap())
        assertEquals(CatalogState.Ready, catalog.state)
        catalog.onFetchFailed()
        assertEquals(CatalogState.Failed, catalog.state)
        assertEquals(listOf("C"), catalog.chords.map { it.name })
    }
}
