package com.example.chordin.data.model

import java.io.Serializable
import kotlin.math.abs

/** Titik ternormalisasi 0..1, dipakai untuk sudut fretboard hasil kalibrasi. */
data class NormPoint(val x: Float, val y: Float) : Serializable

/**
 * Empat sudut fretboard di koordinat preview kamera.
 *
 * Urutan: 0 = nut/senar 6, 1 = nut/senar 1, 2 = fret 5/senar 6, 3 = fret 5/senar 1.
 */
data class FretboardQuad(val corners: List<NormPoint>) : Serializable {
    init {
        require(corners.size == 4) { "Fretboard butuh tepat 4 sudut" }
    }

    /**
     * Peta titik kamera (0..1) ke posisi fretboard. Mengembalikan null kalau di luar
     * area yang bisa dipetakan atau sudutnya terlalu sempit.
     */
    fun locate(x: Float, y: Float): BoardPosition? {
        val a = corners[0]
        val b = corners[1]
        val c = corners[2]
        val d = corners[3]
        val bx = b.x - a.x
        val by = b.y - a.y
        val cx = c.x - a.x
        val cy = c.y - a.y
        val dx = a.x - b.x - c.x + d.x
        val dy = a.y - b.y - c.y + d.y

        var u = 0.5f
        var v = 0.5f
        repeat(16) {
            val qx = a.x + bx * u + cx * v + dx * u * v
            val qy = a.y + by * u + cy * v + dy * u * v
            val ex = qx - x
            val ey = qy - y
            val j11 = bx + dx * v
            val j12 = cx + dx * u
            val j21 = by + dy * v
            val j22 = cy + dy * u
            val det = j11 * j22 - j12 * j21
            if (abs(det) < 1e-6f) return null
            u -= (j22 * ex - j12 * ey) / det
            v -= (-j21 * ex + j11 * ey) / det
        }

        val qx = a.x + bx * u + cx * v + dx * u * v
        val qy = a.y + by * u + cy * v + dy * u * v
        if (abs(qx - x) > 0.02f || abs(qy - y) > 0.02f) return null
        if (u !in -0.2f..1.2f || v !in -0.2f..1.2f) return null

        // u bergerak dari senar 6 (0) ke senar 1 (1); v dari nut (0) ke fret 5 (1).
        return BoardPosition(fret = v * 5f, stringIndex = u * 5f)
    }
}

/** Posisi pada fretboard: fret kontinu (0 = nut) dan indeks senar 0..5 (0 = senar 6). */
data class BoardPosition(val fret: Float, val stringIndex: Float)
