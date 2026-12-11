package com.example.chordin.feature.learn.tracking

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.FretboardQuad
import com.example.chordin.feature.learn.tracking.engine.Calibration
import com.example.chordin.feature.learn.tracking.engine.FingerStatus
import com.example.chordin.feature.learn.tracking.engine.FretboardMapper
import com.example.chordin.feature.learn.tracking.engine.HandFrame
import com.example.chordin.feature.learn.tracking.engine.HoldDetector
import com.example.chordin.feature.learn.tracking.engine.Point2
import com.example.chordin.feature.learn.tracking.engine.TrackerEngine
import com.example.chordin.feature.learn.tracking.engine.toTarget

/**
 * Penilaian chord per frame untuk satu sesi latihan.
 *
 * Dengan kalibrasi, pose dipetakan lewat homografi ke ruang fretboard lalu dihaluskan (EMA)
 * dan harus ditahan beberapa frame sebelum [Output.perfect] (pipeline [TrackerEngine]).
 * Tanpa kalibrasi (atau kalibrasi degenerat), penilaian memakai bentuk jari saja dan
 * ditahan dengan [HoldDetector] yang sama.
 *
 * Satu instance per (chord, kalibrasi); bukan thread-safe, panggil dari satu thread.
 */
class PracticeTracker(private val chord: Chord, calibration: FretboardQuad?) {

    data class Output(val evaluation: ChordEvaluation?, val perfect: Boolean)

    private val engine: TrackerEngine? = calibration
        ?.let { FretboardMapper.create(it.toCalibration()) }
        ?.let { TrackerEngine(it, chord.toTarget()) }
    private val hold = HoldDetector()

    /** [pose] harus sudah dicerminkan agar sama dengan preview; null berarti tangan tidak terlihat. */
    fun process(pose: HandPose?): Output {
        if (chord.dots.isEmpty()) return Output(null, perfect = false)
        if (engine == null) return processByShape(pose)

        val frame = pose?.let { p -> HandFrame(p.points.map { Point2(it.x, it.y) }) }
        val out = engine.process(frame)
        if (!out.handVisible) return Output(null, perfect = false)

        val results = out.evaluation.perFinger.entries.associate { (finger, status) ->
            finger to FingerResult(
                finger = finger,
                pressed = status != FingerStatus.MISSING,
                onTarget = status == FingerStatus.CORRECT,
            )
        }
        return Output(ChordEvaluation(results, matched = out.evaluation.allCorrect), out.perfect)
    }

    fun reset() {
        engine?.reset()
        hold.reset()
    }

    private fun processByShape(pose: HandPose?): Output {
        val evaluation = ChordEvaluator.evaluate(pose, chord, calibration = null)
        val perfect = hold.update(evaluation?.matched == true)
        return Output(evaluation, perfect)
    }
}

private fun FretboardQuad.toCalibration() = Calibration(
    nutString6 = corners[0].toPoint(),
    nutString1 = corners[1].toPoint(),
    fret5String6 = corners[2].toPoint(),
    fret5String1 = corners[3].toPoint(),
)

private fun com.example.chordin.data.model.NormPoint.toPoint() = Point2(x, y)
