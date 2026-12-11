package com.example.chordin.feature.learn.tracking.engine

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.FretboardQuad

/** Indeks landmark MediaPipe untuk ujung jari. Ibu jari tidak dievaluasi. */
val Finger.tipLandmark: Int
    get() = when (this) {
        Finger.Index -> 8
        Finger.Middle -> 12
        Finger.Ring -> 16
        Finger.Pinky -> 20
    }

/** Posisi target satu jari: senar 1-6 dan fret 1-5. */
data class FingerTarget(val finger: Finger, val string: Int, val fret: Int)

/** Chord yang siap dievaluasi tracker; `fingers` urut menurut nomor jari. */
data class ChordTarget(val slug: String, val name: String, val fingers: List<FingerTarget>)

/** Empat sudut kalibrasi hasil layar kalibrasi, dalam koordinat ternormalisasi preview. */
fun FretboardQuad.toCalibration() = Calibration(
    nutString6 = corners[0].let { Point2(it.x, it.y) },
    nutString1 = corners[1].let { Point2(it.x, it.y) },
    fret5String6 = corners[2].let { Point2(it.x, it.y) },
    fret5String1 = corners[3].let { Point2(it.x, it.y) },
)

/** Ubah chord katalog ke target tracker; `Dot.stringNumber` sudah 1 = senar 1 ... 6 = senar 6. */
fun Chord.toTarget(): ChordTarget = ChordTarget(
    slug = name,
    name = name,
    fingers = dots.sortedBy { it.finger.number }.map { FingerTarget(it.finger, it.stringNumber, it.fret) },
)
