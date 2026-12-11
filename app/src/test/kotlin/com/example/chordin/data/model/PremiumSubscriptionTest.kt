package com.example.chordin.data.model

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumSubscriptionTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val day = 24L * 60 * 60 * 1000

    private fun at(year: Int, month: Int, dayOfMonth: Int): Long =
        Calendar.getInstance(utc).apply { clear(); set(year, month - 1, dayOfMonth, 12, 0) }.timeInMillis

    @Test
    fun `langganan baru berlaku sebanyak bulan paketnya`() {
        val bought = at(2026, 12, 11)

        val monthly = PremiumSubscription.start(PlusPlan.Monthly, bought)
        val yearly = PremiumSubscription.start(PlusPlan.Yearly, bought)

        assertEquals(bought, monthly.purchasedAt)
        assertEquals("11 Januari 2027", formatDateId(monthly.expiresAt, utc))
        assertEquals("11 Desember 2027", formatDateId(yearly.expiresAt, utc))
    }

    @Test
    fun `bulan dihitung kalender, bukan 30 hari`() {
        assertEquals("28 Februari 2027", formatDateId(addMonths(at(2027, 1, 31), 1, utc), utc))
    }

    @Test
    fun `sisa hari dibulatkan ke atas dan nol setelah berakhir`() {
        val now = at(2026, 12, 11)
        val sub = PremiumSubscription(PlusPlan.Monthly, now - 20 * day, now + 10 * day + 1)

        assertEquals(11, sub.daysLeft(now))
        assertEquals(1, sub.daysLeft(sub.expiresAt - 1))
        assertEquals(0, sub.daysLeft(sub.expiresAt))
        assertEquals(0, sub.daysLeft(sub.expiresAt + 5 * day))
    }

    @Test
    fun `status aktif, segera berakhir, dan berakhir`() {
        val now = at(2026, 12, 11)
        fun sub(daysAhead: Long) = PremiumSubscription(PlusPlan.Monthly, now - day, now + daysAhead * day)

        assertEquals(PremiumSubscription.Status.Active, sub(20).status(now))
        assertEquals(PremiumSubscription.Status.ExpiringSoon, sub(7).status(now))
        assertEquals(PremiumSubscription.Status.ExpiringSoon, sub(1).status(now))
        assertEquals(PremiumSubscription.Status.Expired, sub(0).status(now))
        assertEquals(PremiumSubscription.Status.Expired, sub(-3).status(now))
        assertTrue(sub(1).isActive(now))
        assertFalse(sub(0).isActive(now))
    }

    @Test
    fun `perpanjang saat aktif menambah di belakang tanggal berakhir dan tanggal beli tetap`() {
        val bought = at(2026, 11, 20)
        val now = at(2026, 12, 11)
        val sub = PremiumSubscription(PlusPlan.Monthly, bought, at(2026, 12, 20))

        val renewed = sub.renewed(PlusPlan.Monthly, now)

        assertEquals(bought, renewed.purchasedAt)
        assertEquals("20 Januari 2027", formatDateId(renewed.expiresAt, utc))
    }

    @Test
    fun `perpanjang dengan paket lain mengganti paket`() {
        val now = at(2026, 12, 11)
        val sub = PremiumSubscription(PlusPlan.Monthly, now - 5 * day, at(2026, 12, 20))

        val renewed = sub.renewed(PlusPlan.Yearly, now)

        assertEquals(PlusPlan.Yearly, renewed.plan)
        assertEquals("20 Desember 2027", formatDateId(renewed.expiresAt, utc))
    }

    @Test
    fun `perpanjang setelah berakhir mulai dari sekarang dan tanggal beli baru`() {
        val now = at(2026, 12, 11)
        val sub = PremiumSubscription(PlusPlan.Monthly, at(2026, 9, 1), at(2026, 10, 1))

        val renewed = sub.renewed(PlusPlan.Monthly, now)

        assertEquals(now, renewed.purchasedAt)
        assertEquals("11 Januari 2027", formatDateId(renewed.expiresAt, utc))
    }

    @Test
    fun `tanggal diformat bahasa indonesia tanpa bergantung locale`() {
        assertEquals("1 Januari 2027", formatDateId(at(2027, 1, 1), utc))
        assertEquals("17 Agustus 2026", formatDateId(at(2026, 8, 17), utc))
        assertEquals("31 Desember 2026", formatDateId(at(2026, 12, 31), utc))
    }
}
