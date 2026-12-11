package com.example.chordin.feature.learn.tracking

import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.Dot
import com.example.chordin.data.model.Finger
import com.example.chordin.data.model.FretboardQuad
import com.example.chordin.data.model.Level
import com.example.chordin.data.model.NormPoint
import com.example.chordin.feature.learn.tracking.engine.TrackerConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeTrackerTest {
    private val cMajor = Chord(
        "C",
        Level.Basic,
        dots = listOf(
            Dot(string = 4, fret = 1, finger = Finger.Index),
            Dot(string = 2, fret = 2, finger = Finger.Middle),
            Dot(string = 1, fret = 3, finger = Finger.Ring),
        ),
    )

    // Nut kiri, fret 5 kanan, senar 6 bawah (sama dengan ChordEvaluatorTest).
    private val calibration = FretboardQuad(
        listOf(NormPoint(0.1f, 0.9f), NormPoint(0.1f, 0.1f), NormPoint(0.9f, 0.9f), NormPoint(0.9f, 0.1f)),
    )

    private val correctTips = mapOf(
        Finger.Index to HandPoint(0.18f, 0.26f),
        Finger.Middle to HandPoint(0.34f, 0.58f),
        Finger.Ring to HandPoint(0.5f, 0.74f),
    )

    @Test
    fun `perfect baru setelah frame benar berturut-turut sebanyak HOLD_FRAMES`() {
        val tracker = PracticeTracker(cMajor, calibration)
        val pose = pose(correctTips)

        val perfect = List(TrackerConfig.HOLD_FRAMES) { tracker.process(pose).perfect }

        assertTrue(perfect.dropLast(1).none { it })
        assertTrue(perfect.last())
    }

    @Test
    fun `tangan hilang mengulang hitungan dan menghapus evaluasi`() {
        val tracker = PracticeTracker(cMajor, calibration)
        val pose = pose(correctTips)
        repeat(TrackerConfig.HOLD_FRAMES - 1) { tracker.process(pose) }

        val lost = tracker.process(null)
        val after = tracker.process(pose)

        assertNull(lost.evaluation)
        assertFalse(lost.perfect)
        assertFalse(after.perfect)
    }

    @Test
    fun `jari di senar lain salah tapi tetap terdeteksi`() {
        val tracker = PracticeTracker(cMajor, calibration)
        // Jari tengah di senar 4 padahal target senar 3 (tetap di area fretboard).
        val pose = pose(correctTips + (Finger.Middle to HandPoint(0.34f, 0.34f)))

        val output = tracker.process(pose)
        val middle = output.evaluation!!.fingerResults.getValue(Finger.Middle)

        assertTrue(middle.pressed)
        assertFalse(middle.onTarget)
        assertEquals(setOf(Finger.Index, Finger.Ring), output.evaluation!!.correctFingers)
        assertFalse(output.perfect)
    }

    @Test
    fun `jari di luar fretboard dianggap belum terdeteksi`() {
        val tracker = PracticeTracker(cMajor, calibration)
        val pose = pose(correctTips + (Finger.Ring to HandPoint(0.5f, 0.02f)))

        val ring = tracker.process(pose).evaluation!!.fingerResults.getValue(Finger.Ring)

        assertFalse(ring.pressed)
        assertFalse(ring.correct)
    }

    @Test
    fun `kalibrasi degenerat jatuh ke penilaian bentuk jari`() {
        val flat = FretboardQuad(List(4) { NormPoint(0.5f, 0.5f) })
        val tracker = PracticeTracker(cMajor, flat)

        val output = tracker.process(pose(correctTips, pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring)))

        assertNotNull(output.evaluation)
        assertTrue(output.evaluation!!.matched)
    }

    @Test
    fun `tanpa kalibrasi perfect setelah jari menekuk ditahan`() {
        val tracker = PracticeTracker(cMajor, calibration = null)
        val pose = pose(correctTips, pressed = setOf(Finger.Index, Finger.Middle, Finger.Ring))

        val perfect = List(TrackerConfig.HOLD_FRAMES) { tracker.process(pose).perfect }

        assertFalse(perfect.first())
        assertTrue(perfect.last())
    }

    @Test
    fun `reset mengosongkan hitungan tahan`() {
        val tracker = PracticeTracker(cMajor, calibration)
        val pose = pose(correctTips)
        repeat(TrackerConfig.HOLD_FRAMES - 1) { tracker.process(pose) }

        tracker.reset()

        assertFalse(tracker.process(pose).perfect)
    }

    @Test
    fun `chord tanpa jari tidak pernah dinilai`() {
        val open = Chord("Open", Level.Basic, dots = emptyList())

        val output = PracticeTracker(open, calibration).process(pose(correctTips))

        assertNull(output.evaluation)
        assertFalse(output.perfect)
    }

    private fun pose(
        tips: Map<Finger, HandPoint>,
        pressed: Set<Finger> = Finger.entries.toSet(),
    ): HandPose {
        val points = MutableList(HandPose.LANDMARK_COUNT) { HandPoint(0.5f, 0.5f) }
        val joints = mapOf(
            Finger.Index to intArrayOf(5, 6, 7, 8),
            Finger.Middle to intArrayOf(9, 10, 11, 12),
            Finger.Ring to intArrayOf(13, 14, 15, 16),
            Finger.Pinky to intArrayOf(17, 18, 19, 20),
        )
        joints.forEach { (finger, j) ->
            val tip = tips[finger] ?: HandPoint(0.5f, 0.4f)
            val (pip, dip) = if (finger in pressed) {
                HandPoint(tip.x + 0.03f, tip.y + 0.05f) to HandPoint(tip.x + 0.06f, tip.y + 0.02f)
            } else {
                HandPoint(tip.x, tip.y + 0.075f) to HandPoint(tip.x, tip.y + 0.05f)
            }
            points[j[0]] = HandPoint(tip.x, tip.y + 0.1f)
            points[j[1]] = pip
            points[j[2]] = dip
            points[j[3]] = tip
        }
        return HandPose(points)
    }
}
