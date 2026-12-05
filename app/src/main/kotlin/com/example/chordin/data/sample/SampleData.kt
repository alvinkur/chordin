package com.example.chordin.data.sample

import com.example.chordin.data.model.Barre
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.Song

// Katalog bawaan: cadangan saat Firestore belum terjangkau, dan sumber untuk CatalogSeeder.
object SampleData {
    private fun dot(string: Int, fret: Int, finger: Finger) = Dot(string, fret, finger)

    val chords = listOf(
        Chord("C", Level.Basic, muted = listOf(0), open = listOf(3, 5),
            dots = listOf(dot(4, 1, Finger.Index), dot(2, 2, Finger.Middle), dot(1, 3, Finger.Ring))),
        Chord("D", Level.Basic, muted = listOf(0, 1), open = listOf(2),
            dots = listOf(dot(3, 2, Finger.Index), dot(5, 2, Finger.Middle), dot(4, 3, Finger.Ring))),
        Chord("E", Level.Basic, open = listOf(0, 4, 5),
            dots = listOf(dot(3, 1, Finger.Index), dot(1, 2, Finger.Middle), dot(2, 2, Finger.Ring))),
        Chord("G", Level.Intermediate, open = listOf(2, 3, 4),
            dots = listOf(dot(1, 2, Finger.Index), dot(0, 3, Finger.Middle), dot(5, 3, Finger.Ring))),
        Chord("A", Level.Basic, muted = listOf(0), open = listOf(1, 5),
            dots = listOf(dot(2, 2, Finger.Index), dot(3, 2, Finger.Middle), dot(4, 2, Finger.Ring))),
        Chord("Am", Level.Basic, muted = listOf(0), open = listOf(1, 5),
            dots = listOf(dot(4, 1, Finger.Index), dot(2, 2, Finger.Middle), dot(3, 2, Finger.Ring))),
        Chord("Dm", Level.Intermediate, muted = listOf(0, 1), open = listOf(2),
            dots = listOf(dot(5, 1, Finger.Index), dot(3, 2, Finger.Middle), dot(4, 3, Finger.Ring))),
        Chord("Em", Level.Basic, open = listOf(0, 3, 4, 5),
            dots = listOf(dot(1, 2, Finger.Middle), dot(2, 2, Finger.Ring))),
        Chord("F", Level.Intermediate, barre = Barre(1, 0, 5),
            dots = listOf(dot(3, 2, Finger.Middle), dot(1, 3, Finger.Ring), dot(2, 3, Finger.Pinky)),
            note = "Telunjuk menekan semua senar di fret 1, lalu tiga jari lain membentuk pola E mayor di atasnya."),
        Chord("Bm", Level.Intermediate, muted = listOf(0), barre = Barre(2, 1, 5),
            dots = listOf(dot(4, 3, Finger.Middle), dot(2, 4, Finger.Ring), dot(3, 4, Finger.Pinky)),
            note = "Telunjuk menekan senar 5 sampai 1 di fret 2, lalu tiga jari lain membentuk pola Am di atasnya."),

        // Dominan 7
        Chord("A7", Level.Basic, muted = listOf(0), open = listOf(1, 3, 5),
            dots = listOf(dot(2, 2, Finger.Index), dot(4, 2, Finger.Middle))),
        Chord("B7", Level.Intermediate, muted = listOf(0), open = listOf(4),
            dots = listOf(dot(2, 1, Finger.Index), dot(1, 2, Finger.Middle), dot(3, 2, Finger.Ring), dot(5, 2, Finger.Pinky))),
        Chord("C7", Level.Intermediate, muted = listOf(0), open = listOf(5),
            dots = listOf(dot(4, 1, Finger.Index), dot(2, 2, Finger.Middle), dot(1, 3, Finger.Ring), dot(3, 3, Finger.Pinky))),
        Chord("D7", Level.Basic, muted = listOf(0, 1), open = listOf(2),
            dots = listOf(dot(4, 1, Finger.Index), dot(3, 2, Finger.Middle), dot(5, 2, Finger.Ring))),
        Chord("E7", Level.Basic, open = listOf(0, 2, 4, 5),
            dots = listOf(dot(3, 1, Finger.Index), dot(1, 2, Finger.Middle))),
        Chord("G7", Level.Intermediate, open = listOf(2, 3, 4),
            dots = listOf(dot(5, 1, Finger.Index), dot(1, 2, Finger.Middle), dot(0, 3, Finger.Ring))),

        // Mayor 7
        Chord("Cmaj7", Level.Basic, muted = listOf(0), open = listOf(3, 4, 5),
            dots = listOf(dot(2, 2, Finger.Middle), dot(1, 3, Finger.Ring))),
        Chord("Dmaj7", Level.Intermediate, muted = listOf(0, 1), open = listOf(2),
            dots = listOf(dot(3, 2, Finger.Index), dot(4, 2, Finger.Middle), dot(5, 2, Finger.Ring))),
        Chord("Fmaj7", Level.Basic, muted = listOf(0, 1), open = listOf(5),
            dots = listOf(dot(4, 1, Finger.Index), dot(3, 2, Finger.Middle), dot(2, 3, Finger.Ring))),
        Chord("Gmaj7", Level.Intermediate, open = listOf(2, 3, 4),
            dots = listOf(dot(1, 2, Finger.Index), dot(0, 3, Finger.Middle), dot(5, 2, Finger.Ring))),
        Chord("Amaj7", Level.Basic, muted = listOf(0), open = listOf(1, 5),
            dots = listOf(dot(3, 1, Finger.Index), dot(2, 2, Finger.Middle), dot(4, 2, Finger.Ring))),

        // Minor 7
        Chord("Am7", Level.Basic, muted = listOf(0), open = listOf(1, 3, 5),
            dots = listOf(dot(4, 1, Finger.Index), dot(2, 2, Finger.Middle))),
        Chord("Em7", Level.Intermediate, open = listOf(0, 3, 5),
            dots = listOf(dot(1, 2, Finger.Middle), dot(2, 2, Finger.Ring), dot(4, 3, Finger.Pinky))),

        // Sus dan add
        Chord("Asus2", Level.Basic, muted = listOf(0), open = listOf(1, 4, 5),
            dots = listOf(dot(2, 2, Finger.Index), dot(3, 2, Finger.Middle))),
        Chord("Asus4", Level.Basic, muted = listOf(0), open = listOf(1, 5),
            dots = listOf(dot(2, 2, Finger.Index), dot(3, 2, Finger.Middle), dot(4, 3, Finger.Ring))),
        Chord("Dsus2", Level.Basic, muted = listOf(0, 1), open = listOf(2, 5),
            dots = listOf(dot(3, 2, Finger.Middle), dot(4, 3, Finger.Ring))),
        Chord("Dsus4", Level.Basic, muted = listOf(0, 1), open = listOf(2),
            dots = listOf(dot(3, 2, Finger.Index), dot(4, 3, Finger.Ring), dot(5, 3, Finger.Pinky))),
        Chord("Esus4", Level.Basic, open = listOf(0, 4, 5),
            dots = listOf(dot(1, 2, Finger.Index), dot(2, 2, Finger.Middle), dot(3, 2, Finger.Ring))),
        Chord("Cadd9", Level.Intermediate, muted = listOf(0), open = listOf(3, 5),
            dots = listOf(dot(2, 2, Finger.Middle), dot(1, 3, Finger.Ring), dot(4, 3, Finger.Pinky))),

        // Barre
        Chord("Fm", Level.Intermediate, barre = Barre(1, 0, 5),
            dots = listOf(dot(1, 3, Finger.Ring), dot(2, 3, Finger.Pinky)),
            note = "Telunjuk menekan semua senar di fret 1, lalu manis dan kelingking di fret 3 senar 5 dan 4."),
        Chord("F#m", Level.Intermediate, barre = Barre(2, 0, 5),
            dots = listOf(dot(1, 4, Finger.Ring), dot(2, 4, Finger.Pinky)),
            note = "Telunjuk menekan semua senar di fret 2, lalu manis dan kelingking di fret 4 senar 5 dan 4."),

        // Dari chords-db (MIT), lihat LicenseDialog
        Chord("D6", Level.Basic, muted = listOf(0, 1), open = listOf(2, 4), dots = listOf(dot(3, 2, Finger.Middle), dot(5, 2, Finger.Ring))),
        Chord("Dm6", Level.Basic, muted = listOf(0, 1), open = listOf(2, 4), dots = listOf(dot(3, 2, Finger.Middle), dot(5, 1, Finger.Index))),
        Chord("Ddim", Level.Basic, muted = listOf(0, 1, 4), open = listOf(2), dots = listOf(dot(3, 1, Finger.Index), dot(5, 1, Finger.Middle))),
        Chord("E6", Level.Intermediate, open = listOf(0, 5), dots = listOf(dot(1, 2, Finger.Middle), dot(2, 2, Finger.Ring), dot(3, 1, Finger.Index), dot(4, 2, Finger.Pinky))),
        Chord("Eadd9", Level.Intermediate, open = listOf(0, 4), dots = listOf(dot(1, 2, Finger.Middle), dot(2, 2, Finger.Ring), dot(3, 1, Finger.Index), dot(5, 2, Finger.Pinky))),
        Chord("Em6", Level.Basic, open = listOf(0, 3, 5), dots = listOf(dot(1, 2, Finger.Index), dot(2, 2, Finger.Middle), dot(4, 2, Finger.Ring))),
        Chord("Emaj7", Level.Basic, open = listOf(0, 4, 5), dots = listOf(dot(1, 2, Finger.Ring), dot(2, 1, Finger.Index), dot(3, 1, Finger.Middle))),
        Chord("G6", Level.Basic, open = listOf(2, 3, 4, 5), dots = listOf(dot(0, 3, Finger.Middle), dot(1, 2, Finger.Index))),
        Chord("Gadd9", Level.Basic, open = listOf(1, 2, 4), dots = listOf(dot(0, 3, Finger.Middle), dot(3, 2, Finger.Index), dot(5, 3, Finger.Ring))),
        Chord("Gsus2", Level.Basic, open = listOf(1, 2, 3), dots = listOf(dot(0, 3, Finger.Index), dot(4, 3, Finger.Middle), dot(5, 3, Finger.Ring))),
        Chord("Gsus4", Level.Intermediate, open = listOf(2, 3), dots = listOf(dot(0, 3, Finger.Middle), dot(1, 3, Finger.Ring), dot(4, 1, Finger.Index), dot(5, 3, Finger.Pinky))),
        Chord("Aadd9", Level.Basic, muted = listOf(0), open = listOf(1, 5), dots = listOf(dot(2, 2, Finger.Index), dot(3, 4, Finger.Ring), dot(4, 2, Finger.Middle))),
        Chord("Adim", Level.Basic, muted = listOf(0, 5), open = listOf(1), dots = listOf(dot(2, 1, Finger.Index), dot(3, 2, Finger.Ring), dot(4, 1, Finger.Middle))),
        Chord("Am6", Level.Intermediate, muted = listOf(0), open = listOf(1), dots = listOf(dot(2, 2, Finger.Middle), dot(3, 2, Finger.Ring), dot(4, 1, Finger.Index), dot(5, 2, Finger.Pinky))),
        Chord("B6", Level.Basic, muted = listOf(0, 5), open = listOf(4), dots = listOf(dot(1, 2, Finger.Ring), dot(2, 1, Finger.Index), dot(3, 1, Finger.Middle))),
    )

    val songs = listOf(
        Song("komang", "Komang", "Raim Laode", listOf("C", "G", "Am", "F", "C", "G", "Em", "Am")),
        Song("tak-segampang-itu", "Tak Segampang Itu", "Anggi Marito", listOf("C", "G", "Am", "F", "Dm", "G")),
        Song(
            "sial", "Sial", "Mahalini", listOf("C", "G", "Am", "F", "Dm", "G"),
            premium = true, capo = 1,
            tablature = """
                e|-----0-----0-------|-----1-----1-----|
                B|---1---1-----1-----|---3---3-----3---|
                G|-0-------0-------0-|-2-------2-------|
                D|-------------------|-----------------|
            """.trimIndent(),
        ),
        Song("mangu", "Mangu", "Fourtwnty", listOf("Em", "C", "G", "D", "Am")),
        Song("rumah-ke-rumah", "Rumah ke Rumah", "Hindia",
            listOf("C", "G", "Am", "Em", "F", "C", "Dm", "G", "C"), premium = true),
    )

    fun chord(name: String): Chord = chords.first { it.name == name }
    fun song(id: String): Song = songs.first { it.id == id }
}
