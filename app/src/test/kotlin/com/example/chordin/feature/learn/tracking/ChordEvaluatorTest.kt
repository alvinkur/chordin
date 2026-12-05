package com.example.chordin.feature.learn.tracking

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.FretboardQuad
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.NormPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordEvaluatorTest {
    private val cMajor = Chord(
        "C",
        Level.Basic,
        dots = listOf(
            Dot(string = 4, fret = 1, finger = Finger.Index),
            Dot(string = 2, fret = 2, finger = Finger.Middle),
            Dot(string = 1, fret = 3, finger = Finger.Ring),
        ),
    )

    // Fretboard penuh frame preview: nut kiri, fret 5 kanan, senar 6 bawah.
    private val calibration = FretboardQuad(
        listOf(
            NormPoint(0.1f, 0.9f),
            NormPoint(0.1f, 0.1f),
            NormPoint(0.9f, 0.9f),
            NormPoint(0.9f, 0.1f),
        ),
    )

    @Test
    fun `jari menekuk tanpa kalibrasi dianggap benar`() {
        val pose = pose(
            pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring),
        )

        val evaluation = ChordEvaluator.evaluate(pose, cMajor, calibration = null)

        assertTrue(evaluation!!.matched)
        assertEquals(3, evaluation.correctCount)
    }

    @Test
    fun `jari lurus tidak dihitung`() {
        val pose = pose(
            pressed = setOf(Finger.Index, Finger.Ring),
            tips = mapOf(Finger.Middle to HandPoint(0.34f, 0.58f)),
        )

        val evaluation = ChordEvaluator.evaluate(pose, cMajor, calibration = null)

        assertFalse(evaluation!!.matched)
        assertEquals(setOf(Finger.Index, Finger.Ring), evaluation.correctFingers)
    }

    @Test
    fun `ujung jari di posisi target lolos dengan kalibrasi`() {
        val pose = pose(
            pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring),
            tips = mapOf(
                Finger.Index to HandPoint(0.18f, 0.26f),
                Finger.Middle to HandPoint(0.34f, 0.58f),
                Finger.Ring to HandPoint(0.5f, 0.74f),
            ),
        )

        val evaluation = ChordEvaluator.evaluate(pose, cMajor, calibration)

        assertTrue(evaluation!!.matched)
        assertEquals(3, evaluation.correctCount)
    }

    @Test
    fun `ujung jari di senar lain ditolak`() {
        val pose = pose(
            pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring),
            tips = mapOf(
                Finger.Index to HandPoint(0.18f, 0.26f),
                // Senar 4, padahal target senar 3
                Finger.Middle to HandPoint(0.34f, 0.26f),
                Finger.Ring to HandPoint(0.5f, 0.74f),
            ),
        )

        val evaluation = ChordEvaluator.evaluate(pose, cMajor, calibration)

        assertFalse(evaluation!!.matched)
        assertEquals(setOf(Finger.Index, Finger.Ring), evaluation.correctFingers)
    }

    @Test
    fun `tanpa pose tidak ada penilaian`() {
        assertNull(ChordEvaluator.evaluate(null, cMajor, calibration))
    }

    @Test
    fun `pose dicerminkan mengikuti preview kamera depan`() {
        val pose = pose(
            pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring),
            tips = mapOf(Finger.Index to HandPoint(0.2f, 0.3f)),
        )

        val mirrored = pose.mirrored()

        assertEquals(0.8f, mirrored.tip(Finger.Index).x, 0.0001f)
        assertEquals(pose.tip(Finger.Index).y, mirrored.tip(Finger.Index).y, 0.0001f)
    }

    private fun pose(
        pressed: Set<Finger>,
        tips: Map<Finger, HandPoint> = emptyMap(),
    ): HandPose {
        val points = MutableList(HandPose.LANDMARK_COUNT) { HandPoint(0.5f, 0.5f) }
        // Landmark wrist dan ibu jari tidak dipakai penilaian, isi secukupnya.
        points[0] = HandPoint(0.5f, 0.95f)
        points[1] = HandPoint(0.44f, 0.88f)
        points[2] = HandPoint(0.41f, 0.82f)
        points[3] = HandPoint(0.38f, 0.76f)
        points[4] = HandPoint(0.36f, 0.7f)

        JOINTS.forEach { (finger, joints) ->
            val tip = tips[finger] ?: HandPoint(0.5f, 0.4f)
            val (pip, dip) = if (finger in pressed) {
                HandPoint(tip.x + 0.03f, tip.y + 0.05f) to HandPoint(tip.x + 0.06f, tip.y + 0.02f)
            } else {
                HandPoint(tip.x, tip.y + 0.075f) to HandPoint(tip.x, tip.y + 0.05f)
            }
            points[joints[0]] = HandPoint(tip.x, tip.y + 0.1f)
            points[joints[1]] = pip
            points[joints[2]] = dip
            points[joints[3]] = tip
        }
        return HandPose(points)
    }

    private companion object {
        val JOINTS = mapOf(
            Finger.Index to intArrayOf(5, 6, 7, 8),
            Finger.Middle to intArrayOf(9, 10, 11, 12),
            Finger.Ring to intArrayOf(13, 14, 15, 16),
            Finger.Pinky to intArrayOf(17, 18, 19, 20),
        )
    }
}
