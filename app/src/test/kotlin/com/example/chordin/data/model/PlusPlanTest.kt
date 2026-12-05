package com.example.chordin.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlusPlanTest {
    @Test
    fun `rupiah diformat dengan titik ribuan`() {
        assertEquals("Rp 0", formatRupiah(0))
        assertEquals("Rp 500", formatRupiah(500))
        assertEquals("Rp 29.000", formatRupiah(29_000))
        assertEquals("Rp 249.000", formatRupiah(249_000))
        assertEquals("Rp 1.000.000", formatRupiah(1_000_000))
        assertEquals("-Rp 1.500", formatRupiah(-1_500))
    }

    @Test
    fun `paket bulanan tidak punya diskon`() {
        assertEquals(0, PlusPlan.Monthly.savingsPercent)
        assertEquals(29_000, PlusPlan.Monthly.pricePerMonth)
    }

    @Test
    fun `paket tahunan lebih murah per bulan dan hematnya dihitung`() {
        val yearly = PlusPlan.Yearly
        assertTrue(yearly.pricePerMonth < PlusPlan.Monthly.pricePerMonth)
        // 12 x 29.000 = 348.000; 249.000 hemat 99.000 = 28,4% -> 28
        assertEquals(28, yearly.savingsPercent)
        assertEquals(20_750, yearly.pricePerMonth)
    }
}
