package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FretboardQuadTest {
    // Fretboard menghadap kamera: nut di kiri, fret 5 di kanan, senar 6 di bawah.
    private val quad = FretboardQuad(
        listOf(
            NormPoint(0.1f, 0.9f), // nut, senar 6
            NormPoint(0.1f, 0.1f), // nut, senar 1
            NormPoint(0.9f, 0.9f), // fret 5, senar 6
            NormPoint(0.9f, 0.1f), // fret 5, senar 1
        ),
    )

    @Test
    fun `sudut dipetakan ke nut dan senar yang benar`() {
        val nutString6 = quad.locate(0.1f, 0.9f)
        val nutString1 = quad.locate(0.1f, 0.1f)
        val fret5String6 = quad.locate(0.9f, 0.9f)
        val fret5String1 = quad.locate(0.9f, 0.1f)

        assertPosition(0f, 0f, nutString6)
        assertPosition(0f, 5f, nutString1)
        assertPosition(5f, 0f, fret5String6)
        assertPosition(5f, 5f, fret5String1)
    }

    @Test
    fun `titik tengah memetakan ke fret dan senar tengah`() {
        assertPosition(2.5f, 2.5f, quad.locate(0.5f, 0.5f))
    }

    @Test
    fun `panjang fret mengikuti sumbu x preview`() {
        // Fret 1 berarti bagian tengah antara nut dan fret 1 (0.5 di skala 0..5)
        assertPosition(0.5f, 4f, quad.locate(0.18f, 0.26f))
    }

    @Test
    fun `titik di luar fretboard mengembalikan null`() {
        assertNull(quad.locate(1.1f, 0.5f))
        assertNull(quad.locate(0.5f, -0.1f))
    }

    @Test
    fun `sudut yang menumpuk mengembalikan null`() {
        val degenerate = FretboardQuad(List(4) { NormPoint(0.5f, 0.5f) })

        assertNull(degenerate.locate(0.5f, 0.5f))
    }

    private fun assertPosition(fret: Float, string: Float, position: BoardPosition?) {
        assertTrue("posisi harus terbaca", position != null)
        assertEquals(fret, position!!.fret, 0.05f)
        assertEquals(string, position.stringIndex, 0.05f)
    }
}
