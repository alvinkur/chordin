package com.example.chordin.feature.learn.tracking

import com.example.chordin.data.model.Finger
import kotlin.math.hypot

/** Satu landmark tangan ternormalisasi dari MediaPipe (x, y, z di 0..1). */
data class HandPoint(val x: Float, val y: Float, val z: Float = 0f)

/** 21 landmark tangan. Indeks mengikuti MediaPipe HandLandmarker. */
data class HandPose(
    val points: List<HandPoint>,
    val handedness: String? = null,
) {
    init {
        require(points.size == LANDMARK_COUNT) { "Butuh $LANDMARK_COUNT landmark" }
    }

    operator fun get(index: Int): HandPoint = points[index]

    /** Ujung jari yang dipakai untuk menekan senar. */
    fun tip(finger: Finger): HandPoint = get(TIP[finger]!!)

    /** Cermin horizontal, supaya cocok dengan preview kamera depan. */
    fun mirrored(): HandPose = HandPose(points.map { it.copy(x = 1f - it.x) }, handedness)

    /**
     * Rasio jarak MCP ke ujung jari dibanding panjang seluruh ruas jari.
     * Mendekati 1 saat jari lurus, mengecil saat jari menekuk.
     */
    fun curl(finger: Finger): Float {
        val joints = JOINTS.getValue(finger)
        val mcp = get(joints[0])
        val pip = get(joints[1])
        val dip = get(joints[2])
        val tip = get(joints[3])
        val chain = distance(mcp, pip) + distance(pip, dip) + distance(dip, tip)
        if (chain < 1e-4f) return 1f
        return distance(mcp, tip) / chain
    }

    fun isPressed(finger: Finger): Boolean = curl(finger) < PRESSED_CURL

    companion object {
        const val LANDMARK_COUNT = 21

        /** Di bawah nilai ini jari dianggap menekuk untuk menekan senar. */
        const val PRESSED_CURL = 0.82f

        private fun distance(a: HandPoint, b: HandPoint): Float = hypot(a.x - b.x, a.y - b.y)

        // MCP, PIP, DIP, TIP untuk tiap jari.
        private val JOINTS = mapOf(
            Finger.Index to intArrayOf(5, 6, 7, 8),
            Finger.Middle to intArrayOf(9, 10, 11, 12),
            Finger.Ring to intArrayOf(13, 14, 15, 16),
            Finger.Pinky to intArrayOf(17, 18, 19, 20),
        )

        private val TIP = JOINTS.mapValues { it.value.last() }
    }
}
