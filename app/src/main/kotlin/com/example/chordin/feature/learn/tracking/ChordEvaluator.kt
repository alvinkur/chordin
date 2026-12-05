package com.example.chordin.feature.learn.tracking

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.FretboardQuad
import kotlin.math.abs

/** Hasil penilaian satu jari terhadap target chord. */
data class FingerResult(
    val finger: Finger,
    val pressed: Boolean,
    val onTarget: Boolean,
) {
    val correct: Boolean get() = pressed && onTarget
}

/** Hasil penilaian satu frame kamera. */
data class ChordEvaluation(
    val fingerResults: Map<Finger, FingerResult>,
    val matched: Boolean,
) {
    val correctFingers: Set<Finger>
        get() = fingerResults.values.filter { it.correct }.map { it.finger }.toSet()

    val correctCount: Int get() = fingerResults.values.count { it.correct }
    val targetCount: Int get() = fingerResults.size
}

/**
 * Menilai pose tangan terhadap chord target.
 *
 * Jari harus menekuk (pressed) dan, kalau ada hasil kalibrasi, ujung jarinya harus
 * berada dekat posisi senar/fret target. Tanpa kalibrasi, penilaian hanya memakai
 * bentuk jari supaya latihan tetap bisa jalan.
 */
object ChordEvaluator {
    private const val FRET_TOLERANCE = 1f
    private const val STRING_TOLERANCE = 1.25f

    fun evaluate(pose: HandPose?, chord: Chord, calibration: FretboardQuad?): ChordEvaluation? {
        if (pose == null || chord.dots.isEmpty()) return null

        val results = chord.dots.associate { dot ->
            val pressed = pose.isPressed(dot.finger)
            val onTarget = if (calibration == null) {
                true
            } else {
                val tip = pose.tip(dot.finger)
                val position = calibration.locate(tip.x, tip.y)
                position != null &&
                    abs(position.fret - (dot.fret - 0.5f)) <= FRET_TOLERANCE &&
                    abs(position.stringIndex - dot.string) <= STRING_TOLERANCE
            }
            dot.finger to FingerResult(dot.finger, pressed, onTarget)
        }

        return ChordEvaluation(results, results.values.all { it.correct })
    }
}
