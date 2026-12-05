package com.example.chordin.data.repository

import androidx.compose.runtime.staticCompositionLocalOf

/** Kumpulan repository yang dipakai layar. Titik tukar saat data pindah ke Firestore. */
data class Repositories(
    val chords: ChordRepository = LocalChordRepository,
    val songs: SongRepository = LocalSongRepository,
    val catalog: CatalogSource = LocalCatalog,
    val arrangements: ArrangementRepository = InMemoryArrangementRepository(),
)

val LocalRepositories = staticCompositionLocalOf { Repositories() }
