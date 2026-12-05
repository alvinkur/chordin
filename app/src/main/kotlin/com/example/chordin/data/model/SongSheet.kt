package com.example.chordin.data.model

/** Chord yang dibunyikan di posisi [offset] (indeks karakter) pada lirik satu baris. */
data class ChordMark(val chord: String, val offset: Int)

/** Satu baris lembar chord: lirik, dengan chord-chord yang menempel di atas posisi tertentu. */
data class SongLine(val lyrics: String, val marks: List<ChordMark> = emptyList()) {
    /** Format ChordPro, misalnya `A[G]mazing [G7]grace`. Kebalikan dari [parse]. */
    fun toChordPro(): String = buildString {
        var cursor = 0
        marks.sortedBy { it.offset }.forEach { mark ->
            val at = mark.offset.coerceIn(cursor, lyrics.length)
            append(lyrics, cursor, at)
            append('[').append(mark.chord).append(']')
            cursor = at
        }
        append(lyrics, cursor, lyrics.length)
    }

    companion object {
        /**
         * Baca satu baris ChordPro. Tanda `[` tanpa penutup dianggap huruf biasa,
         * dan `[]` kosong diabaikan.
         */
        fun parse(text: String): SongLine {
            val lyrics = StringBuilder()
            val marks = mutableListOf<ChordMark>()
            var i = 0
            while (i < text.length) {
                val close = if (text[i] == '[') text.indexOf(']', i + 1) else -1
                if (close == -1) {
                    lyrics.append(text[i])
                    i++
                    continue
                }
                val chord = text.substring(i + 1, close).trim()
                if (chord.isNotEmpty()) marks += ChordMark(chord, lyrics.length)
                i = close + 1
            }
            return SongLine(lyrics.toString(), marks)
        }
    }
}

/** Bagian lagu (Verse, Chorus, ...) berisi beberapa baris. */
data class SongSection(val name: String, val lines: List<SongLine>) {
    companion object {
        /** Bangun dari baris-baris ChordPro. */
        fun of(name: String, vararg chordPro: String) = SongSection(name, chordPro.map(SongLine::parse))
    }
}

/** Urutan chord sepanjang lembar, dengan chord yang sama berturutan digabung jadi satu. */
fun List<SongSection>.chordSequence(): List<String> =
    flatMap { section -> section.lines.flatMap { line -> line.marks.map { it.chord } } }
        .fold(mutableListOf<String>()) { acc, chord ->
            if (acc.lastOrNull() != chord) acc += chord
            acc
        }

/**
 * Versi lagu hasil ulikan pengguna. Lagu bawaan ([songId]) tidak pernah diubah;
 * pengguna menyimpan salinan yang bisa diedit sesukanya.
 */
data class Arrangement(
    val id: String,
    val songId: String,
    val name: String,
    val sections: List<SongSection>,
    val capo: Int? = null,
    val updatedAt: Long = 0L,
)

/** Batas ulikan tersimpan per lagu untuk satu akun. */
const val MAX_ARRANGEMENTS_PER_SONG = 10

/** Mengedit dan menyimpan ulikan adalah fitur premium. Satu-satunya tempat aturan ini ditulis di app. */
fun canEditArrangements(userPremium: Boolean): Boolean = userPremium

/** Salinan lagu bawaan yang bisa diulik. Lagu aslinya tidak berubah. */
fun Song.toArrangement(id: String, name: String, now: Long) =
    Arrangement(id = id, songId = this.id, name = name, sections = sections, capo = capo, updatedAt = now)

/** Nama bawaan yang belum dipakai: "Versi saya", "Versi saya 2", dst. */
fun nextArrangementName(existing: List<Arrangement>): String {
    val used = existing.map { it.name }.toSet()
    if ("Versi saya" !in used) return "Versi saya"
    return generateSequence(2) { it + 1 }.map { "Versi saya $it" }.first { it !in used }
}

fun List<Arrangement>.forSong(songId: String): List<Arrangement> =
    filter { it.songId == songId }.sortedByDescending { it.updatedAt }

/** Pasang [chord] di [offset]; kalau di posisi itu sudah ada chord, diganti. Posisi dijepit ke dalam lirik. */
fun SongLine.withChordAt(offset: Int, chord: String): SongLine {
    val at = offset.coerceIn(0, lyrics.length)
    return copy(marks = (marks.filter { it.offset != at } + ChordMark(chord, at)).sortedBy { it.offset })
}

/** Buang chord di [offset]. Tidak berbuat apa-apa kalau di sana tidak ada chord. */
fun SongLine.withoutChordAt(offset: Int): SongLine = copy(marks = marks.filter { it.offset != offset })

/** Ubah satu baris pada bagian ke-[section], baris ke-[line]. Indeks di luar jangkauan diabaikan. */
fun List<SongSection>.updateLine(section: Int, line: Int, change: (SongLine) -> SongLine): List<SongSection> =
    mapIndexed { si, s ->
        if (si != section) s
        else s.copy(lines = s.lines.mapIndexed { li, l -> if (li == line) change(l) else l })
    }
