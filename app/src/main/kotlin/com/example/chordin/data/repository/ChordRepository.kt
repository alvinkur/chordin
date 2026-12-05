package com.example.chordin.data.repository

import com.example.chordin.data.model.Chord

/**
 * Sumber katalog chord.
 *
 * MVP memakai [LocalChordRepository]. Kalau nanti data pindah ke Firestore/API,
 * buat implementasi baru (mis. cache lokal + sinkronisasi) tanpa mengubah layar.
 */
interface ChordRepository {
    val chords: List<Chord>

    /** @throws NoSuchElementException kalau nama tidak ada di katalog. */
    fun chord(name: String): Chord
}
