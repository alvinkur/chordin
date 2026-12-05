package com.example.chordin.data.repository

import com.example.chordin.data.model.Arrangement
import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.ChordMark
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.Song
import com.example.chordin.data.model.SongLine
import com.example.chordin.data.model.SongSection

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
        if (song.hasSheet) put("sections", sectionsToList(song.sections))
        song.key?.let { put("key", it) }
        song.tempo?.let { put("tempo", it) }
        song.credit?.let { put("credit", it) }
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
            sections = sectionsFromList(data["sections"]),
            key = data["key"] as? String,
            tempo = (data["tempo"] as? Number)?.toInt(),
            credit = data["credit"] as? String,
        )
    }.getOrNull()

    fun arrangementToMap(arrangement: Arrangement): Map<String, Any?> = buildMap {
        put("songId", arrangement.songId)
        put("name", arrangement.name)
        put("sections", sectionsToList(arrangement.sections))
        arrangement.capo?.let { put("capo", it) }
        put("updatedAt", arrangement.updatedAt)
    }

    fun arrangementFromMap(id: String, data: Map<String, Any?>): Arrangement? = runCatching {
        require(id.isNotBlank())
        val sections = sectionsFromList(data["sections"])
        require(sections.isNotEmpty())
        Arrangement(
            id = id,
            songId = (data["songId"] as String).also { require(it.isNotBlank()) },
            name = (data["name"] as String).also { require(it.isNotBlank()) },
            sections = sections,
            capo = (data["capo"] as? Number)?.toInt(),
            updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L,
        )
    }.getOrNull()

    private fun sectionsToList(sections: List<SongSection>): List<Map<String, Any?>> = sections.map { section ->
        mapOf(
            "name" to section.name,
            "lines" to section.lines.map { line ->
                mapOf(
                    "lyrics" to line.lyrics,
                    "marks" to line.marks.map { mapOf("chord" to it.chord, "at" to it.offset) },
                )
            },
        )
    }

    /** Lemparkan exception kalau ada bagian yang salah format; pemanggil membuang seluruh dokumen. */
    private fun sectionsFromList(raw: Any?): List<SongSection> =
        (raw as? List<*> ?: emptyList<Any?>()).map { rawSection ->
            val section = rawSection as Map<*, *>
            SongSection(
                name = section["name"] as String,
                lines = (section["lines"] as List<*>).map { rawLine ->
                    val line = rawLine as Map<*, *>
                    val lyrics = line["lyrics"] as String
                    SongLine(
                        lyrics = lyrics,
                        marks = (line["marks"] as? List<*> ?: emptyList<Any?>()).map { rawMark ->
                            val mark = rawMark as Map<*, *>
                            ChordMark(chord = mark["chord"] as String, offset = mark.int("at")).also {
                                require(it.chord.isNotBlank() && it.offset in 0..lyrics.length)
                            }
                        },
                    )
                },
            )
        }

    private fun Map<*, *>.int(key: String): Int = (this[key] as Number).toInt()

    private fun stringIndexes(raw: Any?): List<Int> =
        (raw as? List<*> ?: emptyList<Any?>()).map { (it as Number).toInt().also { i -> require(i in STRINGS) } }
}
