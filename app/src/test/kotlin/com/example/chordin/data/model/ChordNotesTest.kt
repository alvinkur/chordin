package com.example.chordin.data.model

import com.example.chordin.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Memeriksa bunyi tiap chord dari tuning standar, bukan sekadar konsistensi data. */
class ChordNotesTest {
    private val openMidi = listOf(40, 45, 50, 55, 59, 64) // E A D G B e
    private val rootPc = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)
    private val formulas = mapOf(
        "" to setOf(0, 4, 7), "m" to setOf(0, 3, 7),
        "7" to setOf(0, 4, 7, 10), "maj7" to setOf(0, 4, 7, 11), "m7" to setOf(0, 3, 7, 10),
        "sus2" to setOf(0, 2, 7), "sus4" to setOf(0, 5, 7), "add9" to setOf(0, 2, 4, 7),
        "6" to setOf(0, 4, 7, 9), "m6" to setOf(0, 3, 7, 9), "dim" to setOf(0, 3, 6),
    )

    @Test
    fun `nada tiap chord sesuai namanya dan bass adalah nada dasar`() {
        SampleData.chords.forEach { chord ->
            val match = Regex("([A-G])(#?)(.*)").matchEntire(chord.name)!!
            val root = (rootPc.getValue(match.groupValues[1][0]) + if (match.groupValues[2] == "#") 1 else 0) % 12
            val formula = formulas[match.groupValues[3]]
                ?: error("${chord.name}: jenis chord belum didaftarkan di tes")
            val pitches = (0..5).filter { it !in chord.muted }.map { string ->
                val fret = when {
                    string in chord.open -> 0
                    else -> chord.dots.firstOrNull { it.string == string }?.fret ?: chord.barre!!.fret
                }
                openMidi[string] + fret
            }
            val pitchClasses = pitches.map { (it - root + 120) % 12 }.toSet()
            assertTrue("${chord.name}: nada di luar akor ${pitchClasses - formula}", formula.containsAll(pitchClasses))
            // Nada kelima (7 semiton) boleh dihilangkan; nada penentu kualitas harus ada.
            assertTrue("${chord.name}: nada akor hilang ${formula - pitchClasses}", (formula - pitchClasses - 7).isEmpty())
            assertEquals("${chord.name}: bass bukan nada dasar", 0, (pitches.first() - root + 120) % 12)
        }
    }
}
