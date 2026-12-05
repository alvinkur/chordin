package com.example.chordin.data.repository

import com.example.chordin.data.model.Song

/**
 * Sumber daftar lagu.
 *
 * MVP memakai [LocalSongRepository]. Kalau nanti daftar lagu pindah ke Firestore,
 * implementasi baru cukup mengisi cache lokal yang sama.
 */
interface SongRepository {
    val songs: List<Song>

    /** @throws NoSuchElementException kalau id tidak ada di katalog. */
    fun song(id: String): Song
}
