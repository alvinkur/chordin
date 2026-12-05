package com.example.chordin.data.model

import androidx.compose.ui.graphics.Color
import com.example.chordin.core.theme.AppColors
import java.io.Serializable

enum class Finger(val number: Int, val label: String, val color: Color) {
    Index(1, "Telunjuk", AppColors.FingerIndex),
    Middle(2, "Tengah", AppColors.FingerMiddle),
    Ring(3, "Manis", AppColors.FingerRing),
    Pinky(4, "Kelingking", AppColors.FingerPinky),
}

/** string: 0 = senar 6 (E rendah, kiri), 5 = senar 1 (e tinggi, kanan). */
data class Dot(val string: Int, val fret: Int, val finger: Finger) {
    val stringNumber: Int get() = 6 - string
}

/** Barre: telunjuk menekan beberapa senar sekaligus. */
data class Barre(val fret: Int, val fromString: Int, val toString: Int)

enum class Level(val label: String) { Basic("Basic"), Intermediate("Intermediate") }

data class Chord(
    val name: String,
    val level: Level,
    val dots: List<Dot>,
    val muted: List<Int> = emptyList(),
    val open: List<Int> = emptyList(),
    val barre: Barre? = null,
    val note: String? = null,
) {
    val isBarre: Boolean get() = barre != null

    val description: String
        get() {
            if (note != null) return note
            val fingers = dots.sortedBy { it.finger.number }.joinToString(", ") {
                "${it.finger.label.lowercase()} di senar ${it.stringNumber} fret ${it.fret}"
            }.replaceFirstChar { it.uppercase() }
            val silent = if (muted.isEmpty()) "" else
                " Senar ${muted.joinToString(" dan ") { (6 - it).toString() }} tidak dibunyikan."
            return "$fingers.$silent"
        }
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val chords: List<String>,
    val premium: Boolean = false,
    val chordCount: Int = chords.size,
    val capo: Int? = null,
    val tablature: String? = null,
    /** Lirik berchord. Kosong untuk lagu yang hanya punya urutan [chords]. */
    val sections: List<SongSection> = emptyList(),
    val key: String? = null,
    val tempo: Int? = null,
    /** Sumber dan status hak cipta, misalnya "Domain publik". Ditampilkan ke pengguna. */
    val credit: String? = null,
) {
    val hasSheet: Boolean get() = sections.isNotEmpty()
}

/** True kalau lagu ini premium dan pengguna belum berlangganan. */
fun Song.isLocked(userPremium: Boolean): Boolean = premium && !userPremium

enum class ChordStatus(val label: String) { Matched("pas"), Skipped("dilewati"), Barre("barre") }

/** Sesi latihan: satu chord (chordName) atau satu lagu (songId). */
data class Practice(
    val chordName: String? = null,
    val songId: String? = null,
    val startIndex: Int = 0,
    val results: List<ChordStatus> = emptyList(),
    val calibration: FretboardQuad? = null,
) : Serializable
