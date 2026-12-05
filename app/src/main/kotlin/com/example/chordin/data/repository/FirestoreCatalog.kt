package com.example.chordin.data.repository

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Song
import com.example.chordin.data.sample.SampleData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Katalog chord dan lagu dari Firestore, dengan akses sinkron lewat cache memori.
 *
 * Mulai dengan data bawaan ([SampleData]) supaya aplikasi langsung bisa dipakai, termasuk
 * saat pertama kali dipasang dan offline. Setelah pengguna masuk, katalog diambil dari
 * Firestore (yang punya cache offline sendiri) dan menggantikan data bawaan. Dokumen yang
 * rusak dilewati; hasil kosong tidak pernah menimpa data yang sudah ada.
 */
class FirestoreCatalog(
    private val firestore: () -> FirebaseFirestore = { FirebaseFirestore.getInstance() },
    private val auth: () -> FirebaseAuth = { FirebaseAuth.getInstance() },
) : ChordRepository, SongRepository, CatalogSource {
    private var chordList by mutableStateOf(SampleData.chords)
    private var songList by mutableStateOf(SampleData.songs)
    private var seedPending = false

    override var state by mutableStateOf(CatalogState.Loading)
        private set

    override val chords: List<Chord> get() = chordList
    override val songs: List<Song> get() = songList

    override fun chord(name: String): Chord =
        chordList.firstOrNull { it.name == name } ?: SampleData.chord(name)

    override fun song(id: String): Song =
        songList.firstOrNull { it.id == id } ?: SampleData.song(id)

    private val authListener = FirebaseAuth.AuthStateListener { current ->
        if (current.currentUser == null) return@AuthStateListener
        if (seedPending) {
            seedPending = false
            CatalogSeeder.seed(firestore()) { result ->
                Log.i(TAG, "Seed katalog: ${result.fold({ "berhasil" }, { "gagal: $it" })}")
                refresh()
            }
        } else {
            refresh()
        }
    }

    /** Mulai memantau login; katalog diambil tiap pengguna masuk. */
    fun start(seedOnSignIn: Boolean = false) {
        seedPending = seedOnSignIn
        auth().addAuthStateListener(authListener)
    }

    fun stop() {
        auth().removeAuthStateListener(authListener)
    }

    override fun refresh() {
        state = CatalogState.Loading
        val db = firestore()
        db.collection("chords").get()
            .addOnSuccessListener { chordSnapshot ->
                db.collection("songs").get()
                    .addOnSuccessListener { songSnapshot ->
                        onFetched(
                            chordSnapshot.documents.associate { it.id to (it.data ?: emptyMap()) },
                            songSnapshot.documents.associate { it.id to (it.data ?: emptyMap()) },
                        )
                    }
                    .addOnFailureListener {
                        Log.w(TAG, "Gagal memuat lagu", it)
                        onFetchFailed()
                    }
            }
            .addOnFailureListener {
                Log.w(TAG, "Gagal memuat chord", it)
                onFetchFailed()
            }
    }

    internal fun onFetched(
        chordDocs: Map<String, Map<String, Any?>>,
        songDocs: Map<String, Map<String, Any?>>,
    ) {
        apply(chordDocs, songDocs)
        state = CatalogState.Ready
    }

    /** Data yang sudah ada (bawaan atau hasil fetch sebelumnya) tetap dipakai. */
    internal fun onFetchFailed() {
        state = CatalogState.Failed
    }

    /** Terapkan dokumen hasil fetch. Dipisah dari [refresh] supaya bisa dites tanpa Firebase. */
    internal fun apply(
        chordDocs: Map<String, Map<String, Any?>>,
        songDocs: Map<String, Map<String, Any?>>,
    ) {
        val parsedChords = chordDocs
            .mapNotNull { (name, data) ->
                CatalogMapper.chordFromMap(name, data)?.let { it to CatalogMapper.order(data) }
            }
            .sortedBy { it.second }
            .map { it.first }
        if (parsedChords.isNotEmpty()) chordList = parsedChords

        // Lagu yang memakai chord tak dikenal dibuang, supaya layar latihan tidak crash.
        val known = chordList.map { it.name }.toSet()
        val parsedSongs = songDocs
            .mapNotNull { (id, data) ->
                CatalogMapper.songFromMap(id, data)?.let { it to CatalogMapper.order(data) }
            }
            .sortedBy { it.second }
            .map { it.first }
            .filter { song -> song.chords.all { it in known } }
        if (parsedSongs.isNotEmpty()) songList = parsedSongs
    }

    private companion object {
        const val TAG = "FirestoreCatalog"
    }
}
