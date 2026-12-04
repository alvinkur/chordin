package com.example.chordin.data.repository

import com.example.chordin.data.Chord
import com.example.chordin.data.SampleData

/** Katalog chord statis bawaan aplikasi. */
object LocalChordRepository : ChordRepository {
    override val chords: List<Chord> get() = SampleData.chords

    override fun chord(name: String): Chord = SampleData.chord(name)
}
