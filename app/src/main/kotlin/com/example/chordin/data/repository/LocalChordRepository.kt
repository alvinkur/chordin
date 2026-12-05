package com.example.chordin.data.repository

import com.example.chordin.data.model.Chord
import com.example.chordin.data.sample.SampleData

/** Katalog chord statis bawaan aplikasi. */
object LocalChordRepository : ChordRepository {
    override val chords: List<Chord> get() = SampleData.chords

    override fun chord(name: String): Chord = SampleData.chord(name)
}
