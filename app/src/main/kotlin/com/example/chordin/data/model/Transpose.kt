package com.example.chordin.data.model

/** Geser nada chord: C + 2 semiton = D, Am + 3 = Cm, G/B + 2 = A/C#. */
object Transpose {
    private val SHARPS = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val FLATS = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    // Termasuk ejaan langka (E#, Cb) supaya chord tulisan pengguna tetap terbaca.
    private val INDEX = buildMap {
        SHARPS.forEachIndexed { i, n -> put(n, i) }
        FLATS.forEachIndexed { i, n -> put(n, i) }
        put("E#", 5); put("B#", 0); put("Fb", 4); put("Cb", 11)
    }

    private val PATTERN = Regex("^([A-G][#b]?)([^/]*)(?:/([A-G][#b]?))?$")

    /** Nama chord yang bergeser [semitones]; nama yang tidak dikenali dikembalikan apa adanya. */
    fun chord(name: String, semitones: Int, preferFlats: Boolean = false): String {
        val match = PATTERN.matchEntire(name) ?: return name
        val (root, suffix, bass) = match.destructured
        val rootIndex = INDEX[root] ?: return name
        val names = if (preferFlats) FLATS else SHARPS
        fun shift(index: Int) = names[Math.floorMod(index + semitones, 12)]
        val shiftedBass = if (bass.isEmpty()) "" else "/" + shift(INDEX[bass] ?: return name)
        return shift(rootIndex) + suffix + shiftedBass
    }

    /** Jarak nada dasar [from] ke [to] dalam semiton, dalam rentang -5..6; null kalau salah satunya tidak dikenali. */
    fun semitones(from: String, to: String): Int? {
        val a = PATTERN.matchEntire(from)?.groupValues?.get(1)?.let { INDEX[it] } ?: return null
        val b = PATTERN.matchEntire(to)?.groupValues?.get(1)?.let { INDEX[it] } ?: return null
        return Math.floorMod(b - a + 5, 12) - 5
    }

    /** True kalau salah satu chord memakai bemol (Bb, Eb), supaya hasilnya ikut memakai bemol. */
    fun usesFlats(chords: Collection<String>): Boolean =
        chords.any { PATTERN.matchEntire(it)?.groupValues?.get(1)?.endsWith('b') == true }
}

/** Seluruh chord di lembar digeser [semitones]; lirik dan posisi chord tidak berubah. */
fun List<SongSection>.transposed(semitones: Int): List<SongSection> {
    if (Math.floorMod(semitones, 12) == 0) return this
    val flats = Transpose.usesFlats(flatMap { s -> s.lines.flatMap { l -> l.marks.map { it.chord } } })
    return map { section ->
        section.copy(
            lines = section.lines.map { line ->
                line.copy(marks = line.marks.map { it.copy(chord = Transpose.chord(it.chord, semitones, flats)) })
            },
        )
    }
}

fun Arrangement.transposed(semitones: Int): Arrangement = copy(sections = sections.transposed(semitones))

/** Capo dijepit ke 0..12; 0 berarti tanpa capo (disimpan null). */
fun Arrangement.withCapo(fret: Int): Arrangement = copy(capo = fret.coerceIn(0, 12).takeIf { it > 0 })

/** Chord di lembar yang belum punya diagram jari di katalog, urut kemunculan. */
fun List<SongSection>.chordsMissingFrom(known: Set<String>): List<String> =
    chordSequence().distinct().filter { it !in known }

/**
 * Perkiraan pergeseran nada [edited] dari [original], dalam semiton (-5..6).
 *
 * Tiap chord yang posisinya sama (bagian, baris, dan offset) memberi satu suara; selisih yang paling
 * sering muncul menang, jadi beberapa chord yang diedit tangan tidak mengacaukan hasilnya. Seri dimenangkan
 * selisih yang lebih kecil. Null kalau tidak ada chord yang bisa dibandingkan.
 */
fun netShift(original: List<SongSection>, edited: List<SongSection>): Int? {
    val votes = mutableMapOf<Int, Int>()
    edited.forEachIndexed { si, section ->
        section.lines.forEachIndexed { li, line ->
            val before = original.getOrNull(si)?.lines?.getOrNull(li) ?: return@forEachIndexed
            line.marks.forEach { mark ->
                val old = before.marks.firstOrNull { it.offset == mark.offset } ?: return@forEach
                Transpose.semitones(old.chord, mark.chord)?.let { votes.merge(it, 1, Int::plus) }
            }
        }
    }
    return votes.entries
        .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { Math.abs(it.key) })
        .firstOrNull()?.key
}
