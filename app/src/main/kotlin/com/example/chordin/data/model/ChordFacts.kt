package com.example.chordin.data.model

/** Jari yang dipakai; barre dihitung satu jari (telunjuk). */
val Chord.fingerCount: Int get() = dots.size + if (barre != null) 1 else 0

/** Fret terendah sampai tertinggi yang ditekan. */
val Chord.fretRange: IntRange
    get() {
        val frets = dots.map { it.fret } + listOfNotNull(barre?.fret)
        return if (frets.isEmpty()) 0..0 else frets.min()..frets.max()
    }

/** Jumlah senar yang berbunyi (dari 6). */
val Chord.soundedStrings: Int get() = 6 - muted.size

/** Pencarian di Library: cocok bila nama memuat kata kunci, tanpa membedakan huruf besar. */
fun Chord.matches(query: String): Boolean = query.isBlank() || name.contains(query.trim(), ignoreCase = true)
