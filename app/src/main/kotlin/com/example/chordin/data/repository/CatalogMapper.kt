package com.example.chordin.data.repository

import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.Song

/**
 * Konversi chord/lagu dari dan ke dokumen Firestore.
 *
 * Fungsi `...FromMap` mengembalikan null untuk dokumen yang rusak, supaya satu dokumen
 * salah format tidak menjatuhkan seluruh katalog.
 */
object CatalogMapper {
    private val STRINGS = 0..5
    private val FRETS = 1..5

    fun order(data: Map<String, Any?>): Int = (data["order"] as? Number)?.toInt() ?: Int.MAX_VALUE

    fun chordToMap(chord: Chord, order: Int): Map<String, Any?> = buildMap {
        put("order", order)
        put("level", chord.level.name)
        put("muted", chord.muted)
        put("open", chord.open)
        put(
            "dots",
            chord.dots.map { mapOf("string" to it.string, "fret" to it.fret, "finger" to it.finger.name) },
        )
        chord.barre?.let {
            put("barre", mapOf("fret" to it.fret, "from" to it.fromString, "to" to it.toString))
        }
        chord.note?.let { put("note", it) }
    }

    fun chordFromMap(name: String, data: Map<String, Any?>): Chord? = runCatching {
        require(name.isNotBlank())
        val dots = (data["dots"] as List<*>).map { raw ->
            val dot = raw as Map<*, *>
            Dot(
                string = dot.int("string"),
                fret = dot.int("fret"),
                finger = Finger.valueOf(dot["finger"] as String),
            ).also { require(it.string in STRINGS && it.fret in FRETS) }
        }
        val barre = (data["barre"] as? Map<*, *>)?.let {
            Barre(fret = it.int("fret"), fromString = it.int("from"), toString = it.int("to")).also { b ->
                require(b.fret in FRETS && b.fromString in STRINGS && b.toString in STRINGS)
                require(b.fromString < b.toString)
            }
        }
        Chord(
            name = name,
            level = Level.valueOf(data["level"] as String),
            dots = dots,
            muted = stringIndexes(data["muted"]),
            open = stringIndexes(data["open"]),
            barre = barre,
            note = data["note"] as? String,
        )
    }.getOrNull()

    fun songToMap(song: Song, order: Int): Map<String, Any?> = buildMap {
        put("order", order)
        put("title", song.title)
        put("artist", song.artist)
        put("chords", song.chords)
        put("premium", song.premium)
        song.capo?.let { put("capo", it) }
        song.tablature?.let { put("tablature", it) }
    }

    fun songFromMap(id: String, data: Map<String, Any?>): Song? = runCatching {
        require(id.isNotBlank())
        val chords = (data["chords"] as List<*>).map { it as String }
        require(chords.isNotEmpty())
        Song(
            id = id,
            title = (data["title"] as String).also { require(it.isNotBlank()) },
            artist = data["artist"] as String,
            chords = chords,
            premium = data["premium"] as? Boolean ?: false,
            capo = (data["capo"] as? Number)?.toInt(),
            tablature = data["tablature"] as? String,
        )
    }.getOrNull()

    private fun Map<*, *>.int(key: String): Int = (this[key] as Number).toInt()

    private fun stringIndexes(raw: Any?): List<Int> =
        (raw as? List<*> ?: emptyList<Any?>()).map { (it as Number).toInt().also { i -> require(i in STRINGS) } }
}
