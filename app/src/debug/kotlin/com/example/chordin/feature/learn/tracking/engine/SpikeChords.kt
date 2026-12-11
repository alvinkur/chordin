package com.example.chordin.feature.learn.tracking.engine

import com.example.chordin.data.model.Finger

/**
 * Delapan chord open untuk validasi akurasi dan layar spike (debug saja).
 * Fingering ditulis senar 6 -> 1; peta senar -> nomor jari (1 = telunjuk ... 4 = kelingking).
 */
object SpikeChords {
    val all: List<ChordTarget> = listOf(
        chord("c", "C", "x32010", mapOf(5 to 3, 4 to 2, 2 to 1)),
        chord("g", "G", "320003", mapOf(6 to 2, 5 to 1, 1 to 3)),
        chord("d", "D", "xx0232", mapOf(3 to 1, 2 to 3, 1 to 2)),
        chord("a", "A", "x02220", mapOf(4 to 1, 3 to 2, 2 to 3)),
        chord("e", "E", "022100", mapOf(5 to 2, 4 to 3, 3 to 1)),
        chord("am", "Am", "x02210", mapOf(4 to 2, 3 to 3, 2 to 1)),
        chord("em", "Em", "022000", mapOf(5 to 2, 4 to 3)),
        chord("dm", "Dm", "xx0231", mapOf(3 to 2, 2 to 3, 1 to 1)),
    )

    private fun chord(slug: String, name: String, fingering: String, fingers: Map<Int, Int>): ChordTarget {
        require(fingering.length == 6) { "Fingering '$fingering' must have 6 characters" }
        val targets = fingering.mapIndexedNotNull { index, c ->
            if (!c.isDigit() || c == '0') return@mapIndexedNotNull null
            val string = 6 - index
            val finger = Finger.entries.first { it.number == fingers.getValue(string) }
            FingerTarget(finger, string, c.digitToInt())
        }.sortedBy { it.finger.number }
        return ChordTarget(slug, name, targets)
    }
}
