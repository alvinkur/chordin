package com.example.chordin.data

// Data dummy. Ganti dengan data dari API atau database.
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
    )

    val songs = listOf(
        Song("komang", "Komang", "Raim Laode", listOf("C", "G", "Am", "F", "C", "G", "Em", "Am")),
        Song("tak-segampang-itu", "Tak Segampang Itu", "Anggi Marito", listOf("C", "G", "Am", "F", "Dm", "G")),
        // Desain menulis 7 chord, tetapi halaman detail hanya menampilkan 6
        Song(
            "sial", "Sial", "Mahalini", listOf("C", "G", "Am", "F", "Dm", "G"),
            premium = true, chordCount = 7, capo = 1,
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
