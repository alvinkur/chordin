package com.example.chordin.data.repository

import com.example.chordin.data.sample.SampleData
import com.google.firebase.firestore.FirebaseFirestore

/** Menulis katalog bawaan ([SampleData]) ke Firestore. Hanya untuk pengisian awal. */
object CatalogSeeder {
    fun seed(db: FirebaseFirestore, onDone: (Result<Unit>) -> Unit) {
        val batch = db.batch()
        SampleData.chords.forEachIndexed { index, chord ->
            batch.set(db.collection("chords").document(chord.name), CatalogMapper.chordToMap(chord, index))
        }
        SampleData.songs.forEachIndexed { index, song ->
            batch.set(db.collection("songs").document(song.id), CatalogMapper.songToMap(song, index))
        }
        batch.commit()
            .addOnSuccessListener { onDone(Result.success(Unit)) }
            .addOnFailureListener { onDone(Result.failure(it)) }
    }
}
